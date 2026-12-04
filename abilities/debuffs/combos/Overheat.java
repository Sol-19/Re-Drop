package abilities.debuffs.combos;
import abilities.Debuff;
import abilities.effects.DamageDealtModifier;
import abilities.effects.TurnStartEffect;

public final class Overheat extends Debuff implements DamageDealtModifier, TurnStartEffect {
    private static final double DAMAGE_MULTIPLIER = 1.20;
    private static final double LOSS_PERCENT = 0.08;

    public Overheat() {
        super("Deals 20% more damage, but loses 8% of its max HP every turn");
    }

    @Override
    public double getDamageMultiplier() { return DAMAGE_MULTIPLIER; }

    @Override
    public double getTurnStartHpPercent() { return -LOSS_PERCENT; }
}
