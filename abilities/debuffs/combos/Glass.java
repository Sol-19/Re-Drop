package abilities.debuffs.combos;
import abilities.Debuff;
import abilities.effects.DamageDealtModifier;
import abilities.effects.DamageTakenModifier;

public final class Glass extends Debuff implements DamageTakenModifier, DamageDealtModifier {
    private static final double DAMAGE_TAKEN_MULTIPLIER = 1.50;
    private static final double DAMAGE_MULTIPLIER = 1.20;

    public Glass() {
        super("Takes 50% more damage, but deals 20% more damage");
    }

    @Override
    public double getDamageTakenMultiplier() { return DAMAGE_TAKEN_MULTIPLIER; }

    @Override
    public double getDamageMultiplier() { return DAMAGE_MULTIPLIER; }
}
