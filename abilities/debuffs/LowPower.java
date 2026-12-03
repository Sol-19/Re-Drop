package abilities.debuffs;
import abilities.DamageDealtModifier;

public class LowPower extends Debuff implements DamageDealtModifier {
    private static final double MULTIPLIER = 0.7;

    public LowPower() {
        super("Deals less damage");
    }

    @Override
    public double getDamageMultiplier() { return MULTIPLIER; }
}
