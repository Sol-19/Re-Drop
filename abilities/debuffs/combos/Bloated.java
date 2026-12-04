package abilities.debuffs.combos;
import abilities.Debuff;
import abilities.effects.DamageTakenModifier;
import abilities.effects.TurnStartEffect;

public final class Bloated extends Debuff implements TurnStartEffect, DamageTakenModifier {
    private static final double HEAL_PERCENT = 0.05;
    private static final double DAMAGE_TAKEN_MULTIPLIER = 1.50;

    public Bloated() {
        super("Recovers 5% of its max HP every turn, but takes 50% more damage");
    }

    @Override
    public double getTurnStartHpPercent() { return HEAL_PERCENT; }

    @Override
    public double getDamageTakenMultiplier() { return DAMAGE_TAKEN_MULTIPLIER; }
}
