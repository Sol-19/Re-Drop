package battle.encounters;

import abilities.Ability;
import abilities.AbilityFactory;
import battle.Battle;
import entities.Monster;
import entities.MonsterFactory;
import entities.Player;
import exceptions.InvalidEditException;
import exceptions.InvalidMonsterException;

public final class MonsterEncounter extends Encounter { // final: the constructor calls createMonster() (see code-review R12)
    /*
    Summary:
    A fight against one monster: its special rule, and the monster's variant and starting
    abilities, kept as names. createMonster() builds a fresh monster with new ability
    objects every time, so a retry always starts from a clean slate (BR-30).

    The constructor builds one monster straight away, so a broken script
    (an unknown name, an ability the species can't have) fails when it's written,
    not in the middle of a fight.
     */
    private static final String MUSIC = "battle";

    private final EncounterRule rule;
    private final String variantName;
    private final String[] abilityNames;

    // A plain fight with no special rule, titled by its variant
    public MonsterEncounter(String variantName, String... abilityNames) {
        this(variantName, EncounterRule.NONE, variantName, abilityNames);
    }

    public MonsterEncounter(String title, EncounterRule rule, String variantName, String... abilityNames) {
        super(title, MUSIC);
        if (rule == null || abilityNames == null) {
            throw new IllegalArgumentException("Bad encounter: the rule and ability list can't be null");
        }
        this.rule = rule;
        this.variantName = variantName;
        this.abilityNames = abilityNames.clone();
        try {
            createMonster();
        } catch (InvalidEditException | InvalidMonsterException e) {
            throw new IllegalArgumentException("Bad encounter: " + e.getMessage());
        }
    }

    @Override
    public Battle startFight(Player player) {
        return new Battle(player, this);
    }

    public Monster createMonster() {
        Ability[] abilities = new Ability[abilityNames.length];
        for (int i = 0; i < abilityNames.length; i++) {
            abilities[i] = AbilityFactory.create(abilityNames[i]);
        }
        return MonsterFactory.createMonster(variantName, abilities);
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
