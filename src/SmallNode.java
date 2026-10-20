/**
 * SmallNode
 * ----------
 * CONCRETE subclass of the abstract SkillNode. Represents an ordinary
 * small passive (e.g. "10% increased Strength"). Costs 1 passive point
 * to allocate - the standard cost for any non-Start node.
 */
public class SmallNode extends SkillNode {

    public SmallNode(String name, String description) {
        super(name, description);
    }

    @Override
    public String getType() {
        return "SMALL";
    }

    @Override
    public int getPointCost() {
        return 1;
    }
}
