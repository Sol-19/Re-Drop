package abilities.buffs.combos;
import abilities.Buff;
import abilities.effects.DamageDealtModifier;
import abilities.effects.TurnStartEffect;

public final class Frenzy extends Buff implements DamageDealtModifier, TurnStartEffect {
    private static final double DAMAGE_MULTIPLIER = 1.30;
    private static final double LOSS_PERCENT = 0.04;

    public Frenzy() {
        super("Deals 30% more damage, but loses 4% of its max HP every turn");
    }

    @Override
    public double getDamageMultiplier() { return DAMAGE_MULTIPLIER; }

    @Override
    public double getTurnStartHpPercent() { return -LOSS_PERCENT; }
}
