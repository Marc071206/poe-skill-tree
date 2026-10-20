import java.util.*;

/**
 * Main
 * -----
 * Console-based, menu-driven application demonstrating a Graph Data
 * Structure through the theme of a Path of Exile Passive Skill Tree.
 *
 * Main Menu
 *   1. Create Graph        (Add/Remove Vertex, Add/Remove Edge)
 *   2. Traverse the Tree   (BFS from a chosen start node)
 *   3. Display the Tree    (Text Table)
 *   4. Display the Tree    (Graph Diagram)
 *   5. Search for a Skill Node
 *   6. Load Sample Skill Tree (demo data, for quick testing)
 *   0. Exit
 */
public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static SkillTreeGraph tree = new SkillTreeGraph();

    public static void main(String[] args) {
        System.out.println("-".repeat(95));
        System.out.println("Welcome to the Path of Exile Passive Skill Tree Planner!");
        System.out.println("-".repeat(95));

        int choice;
        do {
            printMainMenu();
            choice = readInt("Selection: ");

            switch (choice) {
                case 1:
                    createGraphMenu();
                    break;
                case 2:
                    traverseMenu();
                    break;
                case 3:
                    tree.displayGraph();
                    break;
                case 4:
                    displayGraphDiagram();
                    break;
                case 5:
                    searchMenu();
                    break;
                case 6:
                    loadSampleTree();
                    break;
                case 0:
                    System.out.println("Exiting... Thanks for planning your build!");
                    break;
                default:
                    System.out.println("Invalid selection. Please try again.");
            }
            System.out.println();
        } while (choice != 0);

        sc.close();
    }

    // ===========================================================
    // MAIN MENU
    // ===========================================================
    private static void printMainMenu() {
        System.out.println("Main Menu (Press '0' to Exit)");
        System.out.println("-".repeat(95));
        System.out.println("       1. Create Graph (Add/Remove Vertex, Add/Remove Edge)");
        System.out.println("       2. Traverse the Skill Tree (BFS)");
        System.out.println("       3. Display the Skill Tree (Text Table)");
        System.out.println("       4. Display the Skill Tree (Graph Diagram)");
        System.out.println("       5. Search for a Skill Node");
        System.out.println("       6. Load Sample Skill Tree (demo data)");
        System.out.println("       0. Exit");
        System.out.println("-".repeat(95));
    }

    // ===========================================================
    // (a) CREATE GRAPH SUBMENU
    // ===========================================================
    private static void createGraphMenu() {
        int choice;
        do {
            System.out.println();
            System.out.println("Create Graph: Enter \"1\" to \"5\" for updating the tree.");
            System.out.println("-".repeat(95));
            System.out.println("       1. Add a Vertex (Skill Node)");
            System.out.println("       2. Remove a Vertex (Skill Node)");
            System.out.println("       3. Add an Edge (Connection)");
            System.out.println("       4. Remove an Edge (Connection)");
            System.out.println("       5. Return to the Main Menu");
            choice = readInt("Selection: ");

            switch (choice) {
                case 1:
                    addVertexUI();
                    break;
                case 2:
                    removeVertexUI();
                    break;
                case 3:
                    addEdgeUI();
                    break;
                case 4:
                    removeEdgeUI();
                    break;
                case 5:
                    // return to main menu
                    break;
                default:
                    System.out.println("Invalid selection. Please try again.");
            }
        } while (choice != 5);
    }

    private static void addVertexUI() {
        System.out.println();
        System.out.println("#(1) Add a Vertex");
        System.out.println("-".repeat(45));
        String name = readLine("Enter the name of the skill node: ");
        String type = readLine("Enter the type (START/SMALL/NOTABLE/KEYSTONE): ").toUpperCase();
        String desc = readLine("Enter a short description/effect: ");

        boolean success = tree.addVertex(name, type, desc);
        if (success) {
            System.out.println("Skill node \"" + name + "\" has been added.");
        } else {
            System.out.println("Failed to add. \"" + name + "\" already exists or the name is invalid.");
        }
    }

    private static void removeVertexUI() {
        System.out.println();
        System.out.println("#(2) Remove a Vertex");
        System.out.println("-".repeat(45));
        String name = readLine("Enter the name of the skill node to remove: ");

        boolean success = tree.removeVertex(name);
        if (success) {
            System.out.println("Skill node \"" + name + "\" and all its connections have been removed.");
        } else {
            System.out.println("Skill node \"" + name + "\" was not found in the tree.");
        }
    }

    private static void addEdgeUI() {
        System.out.println();
        System.out.println("#(3) Add an Edge");
        System.out.println("-".repeat(45));
        String v1 = readLine("Enter the 1st skill node: ");
        String v2 = readLine("Enter the 2nd skill node: ");

        boolean success = tree.addEdge(v1, v2);
        if (success) {
            System.out.println("There is now a connection between \"" + v1 + "\" and \"" + v2 + "\".");
        } else {
            System.out.println("Failed to connect. Check that both nodes exist and aren't already connected.");
        }
    }

    private static void removeEdgeUI() {
        System.out.println();
        System.out.println("#(4) Remove an Edge");
        System.out.println("-".repeat(45));
        String v1 = readLine("Enter the 1st skill node: ");
        String v2 = readLine("Enter the 2nd skill node: ");

        boolean success = tree.removeEdge(v1, v2);
        if (success) {
            System.out.println("The connection between \"" + v1 + "\" and \"" + v2 + "\" has been removed.");
        } else {
            System.out.println("No connection found between \"" + v1 + "\" and \"" + v2 + "\".");
        }
    }

    // ===========================================================
    // (b) TRAVERSAL - Breadth-First Search (BFS)
    // ===========================================================
    private static void traverseMenu() {
        if (tree.getVertexCount() == 0) {
            System.out.println("The tree is empty. Add some skill nodes first.");
            return;
        }

        String start = readLine("Enter the starting skill node: ");
        if (!tree.hasVertex(start)) {
            System.out.println("Skill node \"" + start + "\" was not found in the tree.");
            return;
        }

        List<String> result = tree.bfsTraversal(start);

        System.out.println();
        System.out.println("Breadth-First Search (BFS) starting from \"" + start + "\":");
        System.out.println(String.join(" -> ", result));
        System.out.println("Total reachable nodes: " + result.size() + " / " + tree.getVertexCount());
        if (result.size() == tree.getVertexCount()) {
            System.out.println("The graph is fully connected from this node.");
        }

        // Bonus: optionally find the shortest path to one specific target node
        String again = readLine("Find the shortest path from \"" + start + "\" to a specific node? (Y/N): ");
        if (again.equalsIgnoreCase("Y")) {
            String end = readLine("Enter the target skill node: ");
            if (!tree.hasVertex(end)) {
                System.out.println("Skill node \"" + end + "\" was not found in the tree.");
                return;
            }
            List<String> path = tree.bfsShortestPath(start, end);
            System.out.println();
            if (path.isEmpty()) {
                System.out.println("No path exists from \"" + start + "\" to \"" + end + "\" - they are in different connected components.");
            } else {
                System.out.println("Shortest path from \"" + start + "\" to \"" + end + "\":");
                System.out.println(String.join(" -> ", path));

                // Each node's point cost is resolved POLYMORPHICALLY via
                // SkillNode.getPointCost() - a StartNode contributes 0
                // (class Start nodes are free in the real game), every
                // other subclass contributes 1. This can differ from a
                // simple edge count whenever the route passes through
                // another class's free Start node along the way.
                int totalPoints = 0;
                for (String nodeName : path) {
                    SkillNode node = tree.getVertex(nodeName);
                    if (node != null) totalPoints += node.getPointCost();
                }
                System.out.println("Passive points required: " + totalPoints
                        + "  (" + (path.size() - 1) + " connections walked)");

                String showDiagram = readLine("View this path highlighted on the graph diagram? (Y/N): ");
                if (showDiagram.equalsIgnoreCase("Y")) {
                    GraphVisualizer.display(tree, path);
                }
            }
        }
    }

    // ===========================================================
    // (c) DISPLAY THE GRAPH - Visual Diagram
    // Draws the graph as an actual node-and-edge diagram, on top of
    // the text table already provided by tree.displayGraph(). Opens
    // an interactive window when a display is available; otherwise
    // saves a PNG snapshot so it still works in headless environments
    // (e.g. running over SSH, or via an auto-grading script).
    // ===========================================================
    private static void displayGraphDiagram() {
        if (tree.getVertexCount() == 0) {
            System.out.println("The tree is empty. Add some skill nodes first.");
            return;
        }
        System.out.println("Opening graph diagram (" + tree.getVertexCount() + " nodes, "
                + tree.countEdges() + " edges)...");
        GraphVisualizer.display(tree, null);
    }

    // ===========================================================
    // SEARCH (bonus feature - handy for demoing getVertex/getNeighbours)
    // ===========================================================
    private static void searchMenu() {
        String name = readLine("Enter the name of the skill node to search: ");
        SkillNode node = tree.getVertex(name);
        if (node == null) {
            System.out.println("Skill node \"" + name + "\" was not found.");
            return;
        }
        System.out.println();
        System.out.println("Found: " + node);
        List<String> neighbours = tree.getNeighbours(name);
        System.out.println("Directly connected to: " +
                (neighbours.isEmpty() ? "(none)" : String.join(", ", neighbours)));
    }

    // ===========================================================
    // SAMPLE DATA (bonus - lets a marker test the program instantly)
    // ===========================================================
    private static void loadSampleTree() {
        tree = new SkillTreeGraph();

        // { name, type, description }
        // A single, focused branch of the Marauder's (Strength) area of
        // the passive tree, shaped like a real cluster: one Start node
        // splitting into two paths, one of which splits again. This is
        // a TREE (no cycles) - 13 vertices, 12 edges, fully connected -
        // so the force-directed layout in GraphVisualizer renders it
        // cleanly with no crossing lines, much like a real, readable
        // section of the in-game passive tree rather than an
        // overwhelming full-map view.
        String[][] nodeData = {
                {"Marauder Start", "START", "Class starting point (Strength)"},

                // main strength path
                {"10% Strength", "SMALL", "10% increased Strength"},
                {"10% Life", "SMALL", "10% increased maximum Life"},
                {"12% Strength", "SMALL", "12% increased Strength"},
                {"Juggernaut", "NOTABLE", "5% increased Melee Damage, 5% increased Armour"},
                {"Resolute Technique", "KEYSTONE", "Never miss; can't deal Critical Strikes"},

                // branch off "10% Strength" towards armour/defence
                {"Iron Grip", "NOTABLE", "Increases Physical Damage with Strength"},
                {"Unwavering Stance", "KEYSTONE", "Can't Evade; can't be Stunned"},
                {"8% Melee Damage", "SMALL", "8% increased Melee Damage"},
                {"Blood Magic", "KEYSTONE", "Removes Mana; Skills cost Life instead"},

                // second branch straight off Marauder Start towards bows
                {"12% Dexterity", "SMALL", "12% increased Dexterity"},
                {"10% Accuracy", "SMALL", "10% increased Accuracy Rating"},
                {"Point Blank", "NOTABLE", "More Damage with Bows at close range"}
        };

        for (String[] n : nodeData) {
            tree.addVertex(n[0], n[1], n[2]);
        }

        // { vertex 1, vertex 2 } - 12 edges total
        String[][] edgeData = {
                {"Marauder Start", "10% Strength"},
                {"10% Strength", "10% Life"},
                {"10% Life", "12% Strength"},
                {"12% Strength", "Juggernaut"},
                {"Juggernaut", "Resolute Technique"},

                {"10% Strength", "Iron Grip"},
                {"Iron Grip", "Unwavering Stance"},
                {"Iron Grip", "8% Melee Damage"},
                {"8% Melee Damage", "Blood Magic"},

                {"Marauder Start", "12% Dexterity"},
                {"12% Dexterity", "10% Accuracy"},
                {"10% Accuracy", "Point Blank"}
        };

        for (String[] e : edgeData) {
            tree.addEdge(e[0], e[1]);
        }

        System.out.println("Sample skill tree loaded (" + tree.getVertexCount() + " nodes, "
                + tree.countEdges() + " connections).");
        System.out.println("Try: Display the tree (3), Display the diagram (4), or Traverse from \"Marauder Start\" (2).");
    }


    // ===========================================================
    // INPUT HELPERS
    // ===========================================================
    private static int readInt(String prompt) {
        System.out.print(prompt);
        while (!sc.hasNextInt()) {
            System.out.print("Please enter a valid number: ");
            sc.next();
        }
        int value = sc.nextInt();
        sc.nextLine(); // consume leftover newline
        return value;
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }
}
