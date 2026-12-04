package abilities.buffs.plain;
import abilities.Buff;
import abilities.effects.TurnStartEffect;

public final class Regeneration extends Buff implements TurnStartEffect {
    private static final double HEAL_PERCENT = 0.10;

    public Regeneration() {
        super("Recovers 10% of its max HP every turn");
    }

    @Override
    public double getTurnStartHpPercent() { return HEAL_PERCENT; }
}
