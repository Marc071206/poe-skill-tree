/**
 * KeystoneNode
 * -------------
 * CONCRETE subclass of the abstract SkillNode. Represents a Keystone
 * passive - a powerful node that fundamentally changes how a mechanic
 * works, usually with a significant trade-off (e.g. "Resolute
 * Technique"). Costs 1 passive point to allocate, same as any other
 * non-Start node.
 */
public class KeystoneNode extends SkillNode {

    public KeystoneNode(String name, String description) {
        super(name, description);
    }

    @Override
    public String getType() {
        return "KEYSTONE";
    }

    @Override
    public int getPointCost() {
        return 1;
    }
}
