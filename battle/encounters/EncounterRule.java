package battle.encounters;

public enum EncounterRule {
    /*
    Summary:
    A scripted fight's special rule (battle-rules §9).
    NONE:     a normal fight.
    FLOATING: Attack is locked while the monster is still its starting variant
              ("It's floating out of reach!"). Editing its variant unlocks it.
     */
    NONE,
    FLOATING
}
