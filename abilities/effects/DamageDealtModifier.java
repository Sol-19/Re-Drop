package abilities.effects;

public interface DamageDealtModifier {
    /*
    Summary:
    For abilities that change how much damage the monster deals.
    The battle multiplies the damage by every one it finds (Empower 1.3, LowPower 0.7).
     */
    double getDamageMultiplier();
}
