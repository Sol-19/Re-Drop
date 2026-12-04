package abilities.buffs.combos;
import abilities.Buff;
import abilities.effects.DamageTakenModifier;
import abilities.effects.TurnStartEffect;

public final class Crystallize extends Buff implements DamageTakenModifier, TurnStartEffect {
    private static final double DAMAGE_TAKEN_MULTIPLIER = 0.70;
    private static final double LOSS_PERCENT = 0.05;

    public Crystallize() {
        super("Takes 30% less damage, but loses 5% of its max HP every turn");
    }

    @Override
    public double getDamageTakenMultiplier() { return DAMAGE_TAKEN_MULTIPLIER; }

    @Override
    public double getTurnStartHpPercent() { return -LOSS_PERCENT; }
}
