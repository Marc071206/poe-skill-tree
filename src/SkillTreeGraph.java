import java.util.*;

/**
 * SkillTreeGraph
 * ---------------
 * An UNDIRECTED graph implementation, using an ADJACENCY LIST, that models
 * a Path of Exile style Passive Skill Tree.
 *
 * WHY ADJACENCY LIST (and not Adjacency Matrix)?
 * A real passive skill tree is very SPARSE - each node usually only
 * connects to 2-4 neighbouring nodes, even though the whole tree can
 * contain hundreds of nodes. An Adjacency Matrix needs O(V^2) space no
 * matter how sparse the graph is (a row/column for every possible pair
 * of vertices), which wastes a huge amount of memory storing "no edge"
 * entries. An Adjacency List only stores the edges that actually exist,
 * giving O(V + E) space - far more efficient here. It is also faster to
 * enumerate a node's neighbours, which is exactly what BFS needs to do
 * at every step of the traversal.
 *
 * This class implements two interfaces:
 *   - GraphADT      : the core create/read/update/delete graph contract
 *   - Traversable    : the ability to walk the structure from a start point
 * Each vertex is stored as an abstract SkillNode reference (see
 * SkillNode.java) - the actual object underneath is always one of the
 * concrete subclasses (StartNode, SmallNode, NotableNode, KeystoneNode),
 * built via SkillNode.create(...).
 */
public class SkillTreeGraph implements GraphADT, Traversable {

    // vertex name -> SkillNode object (the data stored at each node)
    private final LinkedHashMap<String, SkillNode> vertices;

    // vertex name -> list of adjacent vertex names (the Adjacency List)
    private final LinkedHashMap<String, List<String>> adjacencyList;

    public SkillTreeGraph() {
        vertices = new LinkedHashMap<>();
        adjacencyList = new LinkedHashMap<>();
    }

    // ===========================================================
    // (a)(i) ADD VERTEX
    // ===========================================================
    @Override
    public boolean addVertex(String name, String type, String description) {
        if (name == null || name.trim().isEmpty()) return false;
        name = name.trim();
        if (vertices.containsKey(name)) {
            return false; // vertex already exists
        }
        // SkillNode.create(...) is a FACTORY METHOD - it decides which
        // concrete subclass (StartNode/SmallNode/NotableNode/KeystoneNode)
        // to instantiate based on the given type label.
        vertices.put(name, SkillNode.create(type, name, description));
        adjacencyList.put(name, new ArrayList<>());
        return true;
    }

    // ===========================================================
    // (a)(ii) REMOVE VERTEX
    // ===========================================================
    @Override
    public boolean removeVertex(String name) {
        if (name == null || !vertices.containsKey(name)) {
            return false; // vertex does not exist
        }
        // remove this vertex from every other vertex's adjacency list
        for (List<String> neighbours : adjacencyList.values()) {
            neighbours.remove(name);
        }
        // remove the vertex's own adjacency list and its stored data
        adjacencyList.remove(name);
        vertices.remove(name);
        return true;
    }

    // ===========================================================
    // (a)(iii) ADD EDGE
    // (undirected: once a connection exists it can be traversed
    //  from either node, just like an allocated tree path in PoE)
    // ===========================================================
    @Override
    public boolean addEdge(String v1, String v2) {
        if (v1 == null || v2 == null) return false;
        if (!vertices.containsKey(v1) || !vertices.containsKey(v2)) {
            return false; // one or both vertices don't exist
        }
        if (v1.equals(v2)) {
            return false; // no self-loops
        }
        List<String> neighboursV1 = adjacencyList.get(v1);
        if (neighboursV1.contains(v2)) {
            return false; // edge already exists
        }
        neighboursV1.add(v2);
        adjacencyList.get(v2).add(v1);
        return true;
    }

    // ===========================================================
    // (a)(iv) REMOVE EDGE
    // ===========================================================
    @Override
    public boolean removeEdge(String v1, String v2) {
        if (v1 == null || v2 == null) return false;
        if (!vertices.containsKey(v1) || !vertices.containsKey(v2)) {
            return false;
        }
        boolean removed1 = adjacencyList.get(v1).remove(v2);
        boolean removed2 = adjacencyList.get(v2).remove(v1);
        return removed1 || removed2;
    }

    // ===========================================================
    // (b) TRAVERSAL - Breadth-First Search (BFS)
    // Explores the tree level-by-level, useful for finding the
    // SHORTEST allocation path (fewest points) from your class's
    // start node to a target passive.
    // ===========================================================
    public List<String> bfsTraversal(String start) {
        List<String> visitOrder = new ArrayList<>();
        if (!vertices.containsKey(start)) return visitOrder;

        Set<String> visited = new HashSet<>();
        Queue<String> queue = new LinkedList<>();

        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            String current = queue.poll();
            visitOrder.add(current);

            for (String neighbour : adjacencyList.get(current)) {
                if (!visited.contains(neighbour)) {
                    visited.add(neighbour);
                    queue.add(neighbour);
                }
            }
        }
        return visitOrder;
    }

    // ===========================================================
    // Traversable interface implementation - simply delegates to the
    // concrete BFS algorithm above. Kept as a thin wrapper so the
    // class satisfies the Traversable CONTRACT (traverse) while still
    // exposing the more specific bfsTraversal name used elsewhere in
    // this program.
    // ===========================================================
    @Override
    public List<String> traverse(String start) {
        return bfsTraversal(start);
    }

    // ===========================================================
    // BONUS - BFS SHORTEST PATH between two specific nodes
    // Runs the same level-by-level BFS as bfsTraversal, but also
    // records each newly-visited vertex's parent, so once 'end' is
    // reached the actual shortest (fewest-edges) path from start to
    // end can be reconstructed by walking the parent pointers back.
    // ===========================================================
    public List<String> bfsShortestPath(String start, String end) {
        List<String> path = new ArrayList<>();
        if (!vertices.containsKey(start) || !vertices.containsKey(end)) {
            return path; // one or both nodes don't exist
        }
        if (start.equals(end)) {
            path.add(start);
            return path;
        }

        Map<String, String> parent = new HashMap<>();
        Set<String> visited = new HashSet<>();
        Queue<String> queue = new LinkedList<>();

        queue.add(start);
        visited.add(start);

        boolean found = false;
        while (!queue.isEmpty() && !found) {
            String current = queue.poll();
            for (String neighbour : adjacencyList.get(current)) {
                if (!visited.contains(neighbour)) {
                    visited.add(neighbour);
                    parent.put(neighbour, current);
                    if (neighbour.equals(end)) {
                        found = true;
                        break;
                    }
                    queue.add(neighbour);
                }
            }
        }

        if (!found) {
            return path; // end is unreachable from start - empty list
        }

        // walk the parent pointers backwards from end to start, then reverse
        LinkedList<String> reversed = new LinkedList<>();
        String step = end;
        while (step != null) {
            reversed.addFirst(step);
            step = parent.get(step);
        }
        path.addAll(reversed);
        return path;
    }

    // ===========================================================
    // (c) DISPLAY THE GRAPH
    // ===========================================================
    @Override
    public void displayGraph() {
        if (vertices.isEmpty()) {
            System.out.println("The skill tree is empty. Add some vertices first.");
            return;
        }

        String line = "=".repeat(95);
        System.out.println(line);
        System.out.printf("%-26s %-10s %-33s %s%n", "NODE NAME", "TYPE", "DESCRIPTION", "CONNECTED TO");
        System.out.println("-".repeat(95));

        for (String name : vertices.keySet()) {
            SkillNode node = vertices.get(name);
            List<String> neighbours = adjacencyList.get(name);
            String connections = neighbours.isEmpty() ? "(none)" : String.join(", ", neighbours);
            System.out.printf("%-26s %-10s %-33s %s%n",
                    node.getName(), node.getType(), truncate(node.getDescription(), 33), connections);
        }

        System.out.println(line);
        System.out.println("Total Nodes (Vertices): " + vertices.size());
        System.out.println("Total Connections (Edges): " + countEdges());
    }

    // ===========================================================
    // Helper / utility methods
    // ===========================================================
    public boolean hasVertex(String name) {
        return name != null && vertices.containsKey(name);
    }

    public SkillNode getVertex(String name) {
        return vertices.get(name);
    }

    public List<String> getNeighbours(String name) {
        return adjacencyList.getOrDefault(name, new ArrayList<>());
    }

    public int getVertexCount() {
        return vertices.size();
    }

    public int countEdges() {
        int total = 0;
        for (List<String> neighbours : adjacencyList.values()) {
            total += neighbours.size();
        }
        return total / 2; // each undirected edge is counted from both ends
    }

    public Set<String> getAllVertexNames() {
        return vertices.keySet();
    }

    private String truncate(String text, int maxLen) {
        if (text == null) return "";
        return text.length() <= maxLen ? text : text.substring(0, maxLen - 3) + "...";
    }
}
