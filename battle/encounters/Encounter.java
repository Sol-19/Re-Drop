package battle.encounters;

import abilities.Ability;
import abilities.AbilityFactory;
import entities.Chimera;
import entities.Monster;
import entities.MonsterFactory;
import exceptions.InvalidEditException;
import exceptions.InvalidMonsterException;

public final class Encounter { // final: the constructor calls createMonster() (see code-review R12)
    /*
    Summary:
    A scripted fight: its title, its special rule, and its monster's variant and starting
    abilities, kept as names (battle-rules §9). createMonster() builds a fresh monster with
    new ability objects every time, so a retry always starts from a clean slate (BR-30).

    The constructor builds one monster straight away, so a broken script
    (an unknown name, an ability the species can't have) fails when it's written,
    not in the middle of a fight. The story's fights are in Encounters.
     */
    private final String title;
    private final EncounterRule rule;
    private final String variantName;
    private final String[] abilityNames;
    private final Encounter[] chimeraParts; // head, upper body, lower body; null for a normal fight

    // A plain fight with no special rule, titled by its variant
    public Encounter(String variantName, String... abilityNames) {
        this(variantName, EncounterRule.NONE, variantName, abilityNames);
    }

    public Encounter(String title, EncounterRule rule, String variantName, String... abilityNames) {
        if (title == null || rule == null || abilityNames == null) {
            throw new IllegalArgumentException("Bad encounter: the title, rule and ability list can't be null");
        }
        this.title = title;
        this.rule = rule;
        this.variantName = variantName;
        this.abilityNames = abilityNames.clone();
        this.chimeraParts = null;
        try {
            createMonster();
        } catch (InvalidEditException | InvalidMonsterException e) {
            throw new IllegalArgumentException("Bad encounter: " + e.getMessage());
        }
    }

    // The Chimera: three part encounters (head, upper body, lower body) fought as one boss.
    // Use createChimera() for it, not createMonster().
    public static Encounter chimera(String title, Encounter head, Encounter upperBody, Encounter lowerBody) {
        return new Encounter(title, head, upperBody, lowerBody);
    }

    private Encounter(String title, Encounter head, Encounter upperBody, Encounter lowerBody) {
        if (title == null || head == null || upperBody == null || lowerBody == null) {
            throw new IllegalArgumentException("Bad encounter: the Chimera needs a title and three parts");
        }
        this.title = title;
        this.rule = EncounterRule.NONE;
        this.variantName = null;
        this.abilityNames = new String[0];
        this.chimeraParts = new Encounter[] {head, upperBody, lowerBody};
    }

    public boolean isChimera() {
        return chimeraParts != null;
    }

    // A fresh Chimera with new parts every time, so a retry starts from a clean slate
    public Chimera createChimera() {
        if (!isChimera()) {
            throw new IllegalStateException(title + " is not a Chimera fight");
        }
        return new Chimera(chimeraParts[0].createMonster(), chimeraParts[1].createMonster(),
                chimeraParts[2].createMonster());
    }

    public Monster createMonster() {
        if (isChimera()) {
            throw new IllegalStateException(title + " is a Chimera fight, use createChimera() instead");
        }
        Ability[] abilities = new Ability[abilityNames.length];
        for (int i = 0; i < abilityNames.length; i++) {
            abilities[i] = AbilityFactory.create(abilityNames[i]);
        }
        return MonsterFactory.createMonster(variantName, abilities);
    }

    public String getTitle() {
        return title;
    }

    public EncounterRule getRule() {
        return rule;
    }

    // The variant the monster starts as (E1's lock lasts while it still is this one)
    public String getVariantName() {
        return variantName;
    }

    // E1's lock (EncounterRule.FLOATING): Attack is locked while the monster
    // is still its starting variant. Editing its variant unlocks it.
    public boolean isAttackLocked(Monster monster) {
        return rule == EncounterRule.FLOATING && monster.getVariant().getName().equals(variantName);
    }
}
