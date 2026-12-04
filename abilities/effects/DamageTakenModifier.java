package abilities.effects;

public interface DamageTakenModifier {
    /*
    Summary:
    For abilities that change how much damage the monster takes from the player's attacks.
    The battle multiplies the damage by every one it finds (Fortify 0.7, Vulnerable 1.5).
    A combo ability (e.g. Berserk) implements two of these interfaces,
    and each loop picks up only its own part.
     */
    double getDamageTakenMultiplier();
}
