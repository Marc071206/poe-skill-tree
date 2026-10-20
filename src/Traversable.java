import java.util.List;

/**
 * Traversable (INTERFACE)
 * -------------------------
 * Defines the contract for any structure that can be walked starting
 * from a given point, returning the order in which elements were
 * visited.
 *
 * Kept as a SEPARATE interface from GraphADT (rather than folded into
 * it) so that traversal capability could, in principle, be mixed into
 * other kinds of structures - not just graphs - without forcing them
 * to also implement the full graph CRUD contract. SkillTreeGraph
 * implements BOTH GraphADT and Traversable, which is only possible in
 * Java because interfaces (unlike abstract classes) support multiple
 * inheritance of type.
 */
public interface Traversable {

    List<String> traverse(String start);
}
