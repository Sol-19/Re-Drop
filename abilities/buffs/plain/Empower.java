package abilities.buffs.plain;
import abilities.Buff;
import abilities.effects.DamageDealtModifier;

public final class Empower extends Buff implements DamageDealtModifier {
    private static final double DAMAGE_MULTIPLIER = 1.30;

    public Empower() {
        super("Deals 30% more damage");
    }

    @Override
    public double getDamageMultiplier() { return DAMAGE_MULTIPLIER; }
}
