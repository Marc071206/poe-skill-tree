/**
 * StartNode
 * ----------
 * CONCRETE subclass of the abstract SkillNode. Represents a class's
 * starting point on the passive tree (e.g. "Marauder Start").
 *
 * Point cost is 0: in the real game, every character automatically has
 * their class's Start node active - no passive points need to be spent
 * to unlock it.
 */
public class StartNode extends SkillNode {

    public StartNode(String name, String description) {
        super(name, description);
    }

    @Override
    public String getType() {
        return "START";
    }

    @Override
    public int getPointCost() {
        return 0;
    }
}
