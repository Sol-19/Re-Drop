package abilities.effects;

public interface TurnStartEffect {
    /*
    Summary:
    For abilities that change the monster's HP at the start of its turn.
    Returns a part of max HP: positive heals (Regeneration +0.10), negative hurts (Decay -0.05).
    Monster.startTurn() adds them all up into one change.
     */
    double getTurnStartHpPercent();
}
