package abilities.buffs;
import abilities.TurnStartEffect;

public class Regeneration extends Buff implements TurnStartEffect {
    private static final double HEAL_PERCENT = 0.10;

    public Regeneration() {
        super("Recovers HP every turn");
    }

    @Override
    public double getTurnStartHpPercent() { return HEAL_PERCENT; }
}
