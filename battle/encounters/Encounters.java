package battle.encounters;

import java.util.List;

public final class Encounters {
    /*
    Summary:
    The scripted fights of Acts 1 and 2, in story order (battle-rules §9).
    Each one starts in an element the player's weapons can't beat yet,
    so editing the variant is what makes it beatable.
     */
    public static final Encounter E1 = new Encounter("E1: Air Slime", EncounterRule.FLOATING,
            "AirSlime", "Fortify");
    public static final Encounter E2 = new Encounter("E2: Gale Wolf", EncounterRule.NONE,
            "GaleWolf", "Berserk", "Fortify", "Glass");
    public static final Encounter E3 = new Encounter("E3: Ghoul", EncounterRule.NONE,
            "GraveGhoul", "Regeneration", "Ravenous");
    public static final Encounter E4 = new Encounter("E4: Golem", EncounterRule.GROUND_SHAKE,
            "StormGolem", "Stoneform", "Crystallize", "Hibernate", "Decay");

    public static final List<Encounter> ACTS_1_AND_2 = List.of(E1, E2, E3, E4);

    private Encounters() {
        // only holds data, never created
    }
}
