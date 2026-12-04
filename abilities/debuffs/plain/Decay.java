package abilities.debuffs.plain;
import abilities.Debuff;
import abilities.effects.TurnStartEffect;

public final class Decay extends Debuff implements TurnStartEffect {
    private static final double LOSS_PERCENT = 0.05;

    public Decay() {
        super("Loses 5% of its max HP every turn");
    }

    @Override
    public double getTurnStartHpPercent() { return -LOSS_PERCENT; }
}
