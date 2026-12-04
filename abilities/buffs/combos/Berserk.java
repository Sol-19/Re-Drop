package abilities.buffs.combos;
import abilities.Buff;
import abilities.effects.DamageDealtModifier;
import abilities.effects.DamageTakenModifier;

public final class Berserk extends Buff implements DamageDealtModifier, DamageTakenModifier {
    private static final double DAMAGE_MULTIPLIER = 1.40;
    private static final double DAMAGE_TAKEN_MULTIPLIER = 1.25;

    public Berserk() {
        super("Deals 40% more damage, but takes 25% more damage");
    }

    @Override
    public double getDamageMultiplier() { return DAMAGE_MULTIPLIER; }

    @Override
    public double getDamageTakenMultiplier() { return DAMAGE_TAKEN_MULTIPLIER; }
}
