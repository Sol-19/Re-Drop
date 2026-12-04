package abilities.buffs.combos;
import abilities.Buff;
import abilities.effects.DamageDealtModifier;
import abilities.effects.DamageTakenModifier;

public final class Stoneform extends Buff implements DamageTakenModifier, DamageDealtModifier {
    private static final double DAMAGE_TAKEN_MULTIPLIER = 0.60;
    private static final double DAMAGE_MULTIPLIER = 0.80;

    public Stoneform() {
        super("Takes 40% less damage, but deals 20% less damage");
    }

    @Override
    public double getDamageTakenMultiplier() { return DAMAGE_TAKEN_MULTIPLIER; }

    @Override
    public double getDamageMultiplier() { return DAMAGE_MULTIPLIER; }
}
