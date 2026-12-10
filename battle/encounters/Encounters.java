package battle.encounters;

import java.util.List;

public final class Encounters {
    /*
    Summary:
    The scripted fights of Acts 1 and 2, in story order (battle-rules §9).
    Each one starts in an element the player's weapons can't beat yet,
    so editing the variant is what makes it beatable.
    E1 is the exception: the Dagger can always hit the slime, and editing its
    abilities (Fortify) is what makes the fight easier.
     */
    public static final MonsterEncounter E1 = new MonsterEncounter("E1: Air Slime", EncounterRule.NONE,
            "AirSlime", "Fortify");
    public static final MonsterEncounter E2 = new MonsterEncounter("E2: Gale Wolf", EncounterRule.NONE,
            "GaleWolf", "Berserk", "Fortify", "Glass");
    public static final MonsterEncounter E3 = new MonsterEncounter("E3: Ghoul", EncounterRule.NONE,
            "GraveGhoul", "Regeneration", "LowPower");
    public static final MonsterEncounter E4 = new MonsterEncounter("E4: Golem", EncounterRule.NONE,
            "StormGolem", "Stoneform", "Crystallize", "Hibernate", "Decay");

    /*
    E5: the Chimera, in Act 3. Three parts fought as one boss (see ChimeraBattle).
    Every weapon the player owns is strong against one part, weak against another
    and neutral against the third. The Wolf is Wind: nothing the player owns hits Wind hard,
    so it has to be edited.
     */
    public static final ChimeraEncounter E5 = new ChimeraEncounter("E5: Chimera",
            new MonsterEncounter("EmberGhoul", "Regeneration", "Ravenous"),
            new MonsterEncounter("GraniteGolem", "Stoneform", "Fortify"),
            new MonsterEncounter("GaleWolf", "Berserk"));

    public static final List<MonsterEncounter> ACTS_1_AND_2 = List.of(E1, E2, E3, E4);

    private Encounters() {
        // only holds data, never created
    }
}
