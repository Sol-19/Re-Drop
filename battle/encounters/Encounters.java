package battle.encounters;

import java.util.List;

public final class Encounters {
    /*
    Summary:
    Every scripted fight, in story order. Most monsters start in an element the
    player's weapons can't beat yet, so editing the variant is what makes them beatable.
     */
    public static final MonsterEncounter AIR_SLIME = new MonsterEncounter("Air Slime", "AirSlime", "Fortify");
    public static final MonsterEncounter GALE_WOLF = new MonsterEncounter("Gale Wolf", "GaleWolf", "Berserk", "Fortify", "Glass");
    public static final MonsterEncounter GRAVE_GHOUL = new MonsterEncounter("Ghoul", "GraveGhoul", "Regeneration", "LowPower");
    public static final MonsterEncounter STORM_GOLEM = new MonsterEncounter("Golem", "StormGolem", "Stoneform", "Crystallize", "Hibernate", "Decay");

    // Every weapon is strong against one part, weak against another and neutral against the third
    public static final ChimeraEncounter CHIMERA = new ChimeraEncounter("Chimera",
            new MonsterEncounter("Chimera's Head", "EmberGhoul", "Regeneration", "Ravenous"),
            new MonsterEncounter("Chimera's Upper body", "GraniteGolem", "Stoneform", "Fortify"),
            new MonsterEncounter("Chimera's Lower body", "GaleWolf", "Berserk"));

    public static final List<MonsterEncounter> ACTS_1_AND_2 = List.of(AIR_SLIME, GALE_WOLF, GRAVE_GHOUL, STORM_GOLEM);

    private Encounters() {
        // only holds data, never created
    }
}
