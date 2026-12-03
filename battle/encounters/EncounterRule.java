package battle.encounters;

public enum EncounterRule {
    /*
    Summary:
    A scripted fight's special rule (battle-rules §9).
    NONE:         a normal fight.
    FLOATING:     Attack is locked while the monster is still its starting variant
                  (E1: "It's floating out of reach!"). Editing its variant unlocks it.
    GROUND_SHAKE: the player's first edit attempt is replaced by a wrong block that slips in
                  (E4). It uses up the battle's one warning (BR-24), and the edit is cancelled.
     */
    NONE,
    FLOATING,
    GROUND_SHAKE
}
