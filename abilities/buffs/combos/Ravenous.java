package abilities.buffs.combos;
import abilities.Buff;
import abilities.effects.DamageTakenModifier;
import abilities.effects.TurnStartEffect;

public final class Ravenous extends Buff implements TurnStartEffect, DamageTakenModifier {
    private static final double HEAL_PERCENT = 0.10;
    private static final double DAMAGE_TAKEN_MULTIPLIER = 1.30;

    public Ravenous() {
        super("Recovers 10% of its max HP every turn, but takes 30% more damage");
    }

    @Override
    public double getTurnStartHpPercent() { return HEAL_PERCENT; }

    @Override
    public double getDamageTakenMultiplier() { return DAMAGE_TAKEN_MULTIPLIER; }
}
