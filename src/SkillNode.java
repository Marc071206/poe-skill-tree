/**
 * SkillNode (ABSTRACT CLASS)
 * ----------------------------
 * Base class for every Passive Skill Node (VERTEX) in the Path of Exile
 * Passive Skill Tree Graph. Common data (name, description) and shared
 * behaviour (equals/hashCode/toString) live here; each CONCRETE subclass
 * - StartNode, SmallNode, NotableNode, KeystoneNode - supplies its own
 * type label and passive-point cost via the abstract methods below.
 *
 * WHY ABSTRACT (rather than one class with a "type" String field)?
 * Modelling "type" as a subclass instead of a plain field means the
 * TYPE-SPECIFIC BEHAVIOUR (its display label, how many passive points
 * it costs) lives inside the class it belongs to, instead of being
 * scattered across if/else or switch statements elsewhere in the
 * program. Code that only holds a SkillNode reference (SkillTreeGraph,
 * GraphVisualizer, Main) can call getType() or getPointCost() and
 * automatically get the right answer for whichever concrete subclass
 * the object actually is - this is POLYMORPHISM: the same method call
 * behaves differently depending on the real (runtime) type of the
 * object, decided via dynamic dispatch rather than a manual type check.
 */
public abstract class SkillNode {

    protected String name;
    protected String description;

    protected SkillNode(String name, String description) {
        this.name = name;
        this.description = (description == null) ? "" : description;
    }

    // ===========================================================
    // ABSTRACT METHODS - every concrete subclass MUST implement these
    // ===========================================================

    /** @return the node's type label, e.g. "START", "SMALL", "NOTABLE", "KEYSTONE" */
    public abstract String getType();

    /** @return how many passive skill points allocating this node costs */
    public abstract int getPointCost();

    // ===========================================================
    // FACTORY METHOD - builds the correct concrete subclass from a
    // type label, so callers (e.g. SkillTreeGraph.addVertex) never
    // need to know the individual subclass names themselves.
    // ===========================================================
    public static SkillNode create(String type, String name, String description) {
        String normalized = (type == null || type.isBlank()) ? "SMALL" : type.trim().toUpperCase();
        switch (normalized) {
            case "START":
                return new StartNode(name, description);
            case "NOTABLE":
                return new NotableNode(name, description);
            case "KEYSTONE":
                return new KeystoneNode(name, description);
            case "SMALL":
            default:
                return new SmallNode(name, description);
        }
    }

    // ===========================================================
    // SHARED (concrete) BEHAVIOUR - identical for every subclass,
    // so it is written once here rather than repeated in each one.
    // ===========================================================

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        // getType() is resolved POLYMORPHICALLY at runtime to whichever
        // concrete subclass this particular object actually is.
        return String.format("%-28s [%-8s] - %s", name, getType(), description);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof SkillNode)) return false;
        SkillNode other = (SkillNode) obj;
        return name.equalsIgnoreCase(other.name);
    }

    @Override
    public int hashCode() {
        return name.toLowerCase().hashCode();
    }
}
