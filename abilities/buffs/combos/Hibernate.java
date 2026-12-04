package abilities.buffs.combos;
import abilities.Buff;
import abilities.effects.DamageDealtModifier;
import abilities.effects.TurnStartEffect;

public final class Hibernate extends Buff implements TurnStartEffect, DamageDealtModifier {
    private static final double HEAL_PERCENT = 0.08;
    private static final double DAMAGE_MULTIPLIER = 0.80;

    public Hibernate() {
        super("Recovers 8% of its max HP every turn, but deals 20% less damage");
    }

    @Override
    public double getTurnStartHpPercent() { return HEAL_PERCENT; }

    @Override
    public double getDamageMultiplier() { return DAMAGE_MULTIPLIER; }
}
