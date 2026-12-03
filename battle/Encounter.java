package battle;

import abilities.Ability;
import abilities.AbilityFactory;
import entities.Monster;
import entities.MonsterFactory;
import exceptions.InvalidEditException;
import exceptions.InvalidMonsterException;

public final class Encounter { // final: the constructor calls createMonster() (see code-review R12)
    /*
    Summary:
    A scripted fight's monster: its variant and its starting abilities, kept as names
    (battle-rules §9). createMonster() builds a fresh monster with new ability objects
    every time, so a retry always starts from a clean slate (BR-30).

    The constructor builds one monster straight away, so a broken script
    (an unknown name, an ability the species can't have) fails when it's written,
    not in the middle of a fight. Roadmap B5 adds the weapons and special rules.
     */
    private final String variantName;
    private final String[] abilityNames;

    public Encounter(String variantName, String... abilityNames) {
        if (abilityNames == null) {
            throw new IllegalArgumentException("Bad encounter: the ability list is null");
        }
        this.variantName = variantName;
        this.abilityNames = abilityNames.clone();
        try {
            createMonster();
        } catch (InvalidEditException | InvalidMonsterException e) {
            throw new IllegalArgumentException("Bad encounter: " + e.getMessage());
        }
    }

    public Monster createMonster() {
        Ability[] abilities = new Ability[abilityNames.length];
        for (int i = 0; i < abilityNames.length; i++) {
            abilities[i] = AbilityFactory.create(abilityNames[i]);
        }
        return MonsterFactory.createMonster(variantName, abilities);
    }
}
