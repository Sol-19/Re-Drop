package abilities.debuffs;
import abilities.TurnStartEffect;

public class Decay extends Debuff implements TurnStartEffect {
    private static final double LOSS_PERCENT = 0.05;

    public Decay() {
        super("Loses HP every turn");
    }

    @Override
    public double getTurnStartHpPercent() { return -LOSS_PERCENT; }
}
