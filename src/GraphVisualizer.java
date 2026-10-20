import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.List;

/**
 * GraphVisualizer
 * ----------------
 * Draws the current state of a SkillTreeGraph as an actual node-and-edge
 * DIAGRAM (circles for vertices, lines for edges, labels underneath) -
 * a genuine visual representation of the graph structure, on top of the
 * text table already produced by SkillTreeGraph.displayGraph().
 *
 * LAYOUT: a simple force-directed ("spring embedder") algorithm places
 * the nodes automatically, so ANY graph the user builds through the
 * Create Graph menu - not just the built-in sample tree - gets a
 * readable, non-overlapping layout:
 *   - every pair of nodes REPELS each other (like charged particles)
 *   - every edge PULLS its two endpoints together (like a spring)
 * Running this for a fixed number of iterations settles the nodes into
 * a roughly evenly-spaced arrangement without needing hand-picked
 * coordinates.
 */
public class GraphVisualizer extends JPanel {

    private static final int NODE_RADIUS = 18;

    // Canvas size is computed per-graph (not a fixed constant) so a small
    // graph like the 13-node sample tree isn't stretched across an
    // oversized canvas, and a much bigger user-built graph still gets
    // enough room to stay readable.
    private final int width;
    private final int height;

    private final SkillTreeGraph graph;
    private final List<String> highlightPath; // optional, e.g. a shortest path
    private final Map<String, double[]> positions = new LinkedHashMap<>(); // name -> {x, y}

    public GraphVisualizer(SkillTreeGraph graph, List<String> highlightPath) {
        this.graph = graph;
        this.highlightPath = highlightPath;

        int n = Math.max(graph.getVertexCount(), 1);
        double areaPerNode = 42000;                  // px^2 of canvas per node, tuned by eye
        double aspect = 1.45;                         // canvas width / height ratio
        double area = Math.max(480000, n * areaPerNode); // floor so tiny graphs aren't cramped
        this.height = (int) Math.sqrt(area / aspect);
        this.width = (int) (this.height * aspect);

        setPreferredSize(new Dimension(width, height));
        setBackground(Color.WHITE);
        computeLayout();
    }

    // ===========================================================
    // FORCE-DIRECTED LAYOUT (Fruchterman-Reingold style)
    // ===========================================================
    private void computeLayout() {
        List<String> names = new ArrayList<>(graph.getAllVertexNames());
        int n = names.size();
        if (n == 0) return;

        Random rand = new Random(42); // fixed seed -> reproducible layout between runs

        for (String name : names) {
            double x = 100 + rand.nextDouble() * (width - 200);
            double y = 100 + rand.nextDouble() * (height - 200);
            positions.put(name, new double[]{x, y});
        }

        double area = (double) width * height;
        double k = Math.sqrt(area / Math.max(n, 1)) * 1.4; // ideal distance between nodes (1.4x for breathing room)
        int iterations = 500;

        for (int iter = 0; iter < iterations; iter++) {
            Map<String, double[]> disp = new HashMap<>();
            for (String name : names) disp.put(name, new double[]{0, 0});

            // repulsive force between every pair of nodes
            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    String a = names.get(i), b = names.get(j);
                    double[] pa = positions.get(a), pb = positions.get(b);
                    double dx = pa[0] - pb[0], dy = pa[1] - pb[1];
                    double dist = Math.max(Math.sqrt(dx * dx + dy * dy), 0.01);
                    double force = (k * k) / dist;
                    double ux = dx / dist, uy = dy / dist;
                    disp.get(a)[0] += ux * force;
                    disp.get(a)[1] += uy * force;
                    disp.get(b)[0] -= ux * force;
                    disp.get(b)[1] -= uy * force;
                }
            }

            // attractive force along every edge (each edge processed once)
            for (String a : names) {
                for (String b : graph.getNeighbours(a)) {
                    if (a.compareTo(b) >= 0) continue;
                    double[] pa = positions.get(a), pb = positions.get(b);
                    double dx = pa[0] - pb[0], dy = pa[1] - pb[1];
                    double dist = Math.max(Math.sqrt(dx * dx + dy * dy), 0.01);
                    double force = (dist * dist) / k;
                    double ux = dx / dist, uy = dy / dist;
                    disp.get(a)[0] -= ux * force;
                    disp.get(a)[1] -= uy * force;
                    disp.get(b)[0] += ux * force;
                    disp.get(b)[1] += uy * force;
                }
            }

            // gentle, continuous repulsion away from the legend box
            // (top-left corner), applied every iteration so nodes drift
            // clear of it smoothly - NOT as a post-hoc teleport, which
            // could otherwise land a node exactly on top of a different
            // node that was already sitting nearby.
            double legendX = 90, legendY = 90, legendRadius = 200;
            for (String name : names) {
                double[] p = positions.get(name);
                double dx = p[0] - legendX, dy = p[1] - legendY;
                double dist = Math.max(Math.sqrt(dx * dx + dy * dy), 0.01);
                if (dist < legendRadius) {
                    double force = (k * k) / dist;
                    double ux = dx / dist, uy = dy / dist;
                    disp.get(name)[0] += ux * force;
                    disp.get(name)[1] += uy * force;
                }
            }

            // apply displacement, capped by a cooling "temperature" and canvas bounds
            double temperature = Math.max(width, height) * (1.0 - (double) iter / iterations) * 0.05;
            for (String name : names) {
                double[] d = disp.get(name);
                double dist = Math.max(Math.sqrt(d[0] * d[0] + d[1] * d[1]), 0.01);
                double limited = Math.min(dist, temperature);
                double[] p = positions.get(name);
                p[0] += (d[0] / dist) * limited;
                p[1] += (d[1] / dist) * limited;
                p[0] = Math.min(width - 140, Math.max(100, p[0]));
                p[1] = Math.min(height - 100, Math.max(100, p[1]));
            }
        }

        // Final safety pass: nudge apart any two nodes that still ended
        // up closer than a minimum readable distance. Without this, two
        // same-coloured nodes (e.g. two NOTABLE passives) could render
        // exactly on top of one another and silently hide one another.
        double minSeparation = NODE_RADIUS * 2.6;
        for (int pass = 0; pass < 6; pass++) {
            boolean movedAny = false;
            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    double[] pa = positions.get(names.get(i));
                    double[] pb = positions.get(names.get(j));
                    double dx = pa[0] - pb[0], dy = pa[1] - pb[1];
                    double dist = Math.sqrt(dx * dx + dy * dy);
                    if (dist < minSeparation) {
                        movedAny = true;
                        double push = (minSeparation - Math.max(dist, 0.01)) / 2.0;
                        double ux = (dist < 0.01) ? 1 : dx / dist;
                        double uy = (dist < 0.01) ? 0 : dy / dist;
                        pa[0] += ux * push;
                        pa[1] += uy * push;
                        pb[0] -= ux * push;
                        pb[1] -= uy * push;
                        pa[0] = Math.min(width - 140, Math.max(100, pa[0]));
                        pa[1] = Math.min(height - 100, Math.max(100, pa[1]));
                        pb[0] = Math.min(width - 140, Math.max(100, pb[0]));
                        pb[1] = Math.min(height - 100, Math.max(100, pb[1]));
                    }
                }
            }
            if (!movedAny) break;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        render((Graphics2D) g);
    }

    // Shared drawing logic, used both for on-screen painting (JFrame) and
    // for off-screen export (PNG snapshot), so the two always match.
    public void render(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, width, height);

        Set<String> pathEdges = new HashSet<>();
        if (highlightPath != null) {
            for (int i = 0; i < highlightPath.size() - 1; i++) {
                pathEdges.add(highlightPath.get(i) + "|" + highlightPath.get(i + 1));
                pathEdges.add(highlightPath.get(i + 1) + "|" + highlightPath.get(i));
            }
        }

        // edges first, so nodes render on top of them
        Set<String> drawn = new HashSet<>();
        for (String a : graph.getAllVertexNames()) {
            for (String b : graph.getNeighbours(a)) {
                String key = a.compareTo(b) < 0 ? a + "|" + b : b + "|" + a;
                if (drawn.contains(key)) continue;
                drawn.add(key);

                double[] pa = positions.get(a), pb = positions.get(b);
                if (pa == null || pb == null) continue;

                boolean onPath = pathEdges.contains(a + "|" + b);
                g2.setColor(onPath ? new Color(220, 50, 50) : new Color(180, 180, 180));
                g2.setStroke(new BasicStroke(onPath ? 3f : 1.5f));
                g2.drawLine((int) pa[0], (int) pa[1], (int) pb[0], (int) pb[1]);
            }
        }

        // then nodes
        for (String name : graph.getAllVertexNames()) {
            double[] p = positions.get(name);
            if (p == null) continue;
            SkillNode node = graph.getVertex(name);
            String type = (node != null) ? node.getType() : "SMALL";

            boolean onPath = highlightPath != null && highlightPath.contains(name);
            int r = NODE_RADIUS + ("START".equals(type) ? 6 : 0);

            g2.setColor(colorForType(type));
            g2.fillOval((int) (p[0] - r), (int) (p[1] - r), r * 2, r * 2);
            g2.setColor(onPath ? new Color(220, 50, 50) : Color.DARK_GRAY);
            g2.setStroke(new BasicStroke(onPath ? 3f : 1.5f));
            g2.drawOval((int) (p[0] - r), (int) (p[1] - r), r * 2, r * 2);

            g2.setColor(Color.BLACK);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
            FontMetrics fm = g2.getFontMetrics();
            int textWidth = fm.stringWidth(name);
            int textX = (int) (p[0] - textWidth / 2.0);
            int textY = (int) (p[1] + r + 13);

            // small translucent white backing so labels stay legible over edges/other labels
            g2.setColor(new Color(255, 255, 255, 210));
            g2.fillRect(textX - 2, textY - fm.getAscent(), textWidth + 4, fm.getHeight());
            g2.setColor(Color.BLACK);
            g2.drawString(name, textX, textY);
        }

        drawLegend(g2);
    }

    private void drawLegend(Graphics2D g2) {
        int boxWidth = 160;
        int boxHeight = (highlightPath != null && !highlightPath.isEmpty()) ? 165 : 140;
        g2.setColor(new Color(255, 255, 255, 235));
        g2.fillRoundRect(10, 10, boxWidth, boxHeight, 10, 10);
        g2.setColor(new Color(120, 120, 120));
        g2.drawRoundRect(10, 10, boxWidth, boxHeight, 10, 10);

        int x = 20, y = 30;
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2.setColor(Color.BLACK);
        g2.drawString("Legend:", x, y);
        y += 22;

        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        String[] types = {"START", "SMALL", "NOTABLE", "KEYSTONE"};
        for (String type : types) {
            g2.setColor(colorForType(type));
            g2.fillOval(x, y - 11, 14, 14);
            g2.setColor(Color.DARK_GRAY);
            g2.drawOval(x, y - 11, 14, 14);
            g2.setColor(Color.BLACK);
            g2.drawString(type, x + 20, y);
            y += 18;
        }

        if (highlightPath != null && !highlightPath.isEmpty()) {
            g2.setColor(new Color(220, 50, 50));
            g2.setStroke(new BasicStroke(3f));
            g2.drawLine(x, y, x + 14, y);
            g2.setColor(Color.BLACK);
            g2.drawString("Shortest path", x + 20, y + 4);
        }
    }

    private Color colorForType(String type) {
        switch (type) {
            case "START":    return new Color(255, 205, 60);   // gold
            case "NOTABLE":  return new Color(100, 170, 255);  // blue
            case "KEYSTONE": return new Color(220, 100, 220);  // purple
            default:         return new Color(150, 215, 150);  // green (SMALL)
        }
    }

    // ===========================================================
    // PUBLIC ENTRY POINTS
    // ===========================================================

    /**
     * Shows the graph in an interactive Swing window when a display is
     * available. If run headless (no display attached - e.g. over SSH,
     * inside some IDE run configurations, or an auto-grading script),
     * falls back to saving a PNG snapshot instead of crashing.
     */
    public static void display(SkillTreeGraph graph, List<String> highlightPath) {
        if (GraphicsEnvironment.isHeadless()) {
            String file = saveSnapshot(graph, highlightPath, "skill_tree.png");
            System.out.println("No display detected - saved a visual snapshot instead: " + file);
            return;
        }

        GraphVisualizer panel = new GraphVisualizer(graph, highlightPath);
        JFrame frame = new JFrame("Path of Exile Skill Tree - Graph View");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        JScrollPane scrollPane = new JScrollPane(panel);
        frame.add(scrollPane);
        frame.setSize(Math.min(panel.width + 40, 1000), Math.min(panel.height + 60, 750));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    /** Renders the graph off-screen and saves it as a PNG file. Returns the file path used. */
    public static String saveSnapshot(SkillTreeGraph graph, List<String> highlightPath, String filename) {
        GraphVisualizer panel = new GraphVisualizer(graph, highlightPath);
        BufferedImage image = new BufferedImage(panel.width, panel.height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = image.createGraphics();
        panel.render(g2);
        g2.dispose();
        try {
            ImageIO.write(image, "png", new File(filename));
        } catch (IOException e) {
            System.out.println("Failed to save snapshot: " + e.getMessage());
        }
        return filename;
    }
}
