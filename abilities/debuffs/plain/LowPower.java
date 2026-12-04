package abilities.debuffs.plain;
import abilities.Debuff;
import abilities.effects.DamageDealtModifier;

public final class LowPower extends Debuff implements DamageDealtModifier {
    private static final double DAMAGE_MULTIPLIER = 0.70;

    public LowPower() {
        super("Deals 30% less damage");
    }

    @Override
    public double getDamageMultiplier() { return DAMAGE_MULTIPLIER; }
}
