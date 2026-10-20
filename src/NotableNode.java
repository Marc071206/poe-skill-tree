/**
 * NotableNode
 * ------------
 * CONCRETE subclass of the abstract SkillNode. Represents a Notable
 * passive - a stronger, named node granting multiple minor bonuses
 * (e.g. "Iron Grip"). Costs 1 passive point, same as a Small node.
 */
public class NotableNode extends SkillNode {

    public NotableNode(String name, String description) {
        super(name, description);
    }

    @Override
    public String getType() {
        return "NOTABLE";
    }

    @Override
    public int getPointCost() {
        return 1;
    }
}
