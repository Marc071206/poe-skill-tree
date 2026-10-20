/**
 * GraphADT (INTERFACE)
 * ----------------------
 * Defines the contract for a basic Graph Abstract Data Type: the core
 * operations any graph implementation must support, independent of how
 * vertices/edges are actually stored internally (Adjacency List,
 * Adjacency Matrix, etc.). SkillTreeGraph implements this interface
 * using an Adjacency List (see SkillTreeGraph.java for the
 * justification).
 *
 * Coding to this interface means other code could depend on "some
 * GraphADT" rather than "specifically a SkillTreeGraph" - a different
 * implementation (e.g. an Adjacency-Matrix-backed graph) could be
 * substituted later without changing any code that only relies on
 * this contract.
 */
public interface GraphADT {

    boolean addVertex(String name, String type, String description);

    boolean removeVertex(String name);

    boolean addEdge(String v1, String v2);

    boolean removeEdge(String v1, String v2);

    void displayGraph();
}
