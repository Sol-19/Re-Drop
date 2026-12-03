package abilities.debuffs;

public class ReducedHealth extends Debuff {
    // Max HP is multiplied by this while the monster has ReducedHealth (Monster.recalculateMaxHp)
    public static final double MAX_HP_MULTIPLIER = 0.7;

    public ReducedHealth() {
        super("Has lower max HP");
    }
}
