package abilities.buffs;
import abilities.DamageDealtModifier;

public class Empower extends Buff implements DamageDealtModifier {
    private static final double MULTIPLIER = 1.3;

    public Empower() {
        super("Increases its damage");
    }

    @Override
    public double getDamageMultiplier() { return MULTIPLIER; }
}
