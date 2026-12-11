package battle.encounters;

import abilities.Ability;
import abilities.AbilityFactory;
import battle.Battle;
import entities.Monster;
import entities.MonsterFactory;
import entities.Player;
import exceptions.InvalidEditException;
import exceptions.InvalidMonsterException;

public final class MonsterEncounter extends Encounter { // final, because the constructor calls createMonster()
    /*
    Summary:
    A fight against one monster, kept as names. createMonster() builds a fresh monster every time,
    and the constructor builds one straight away so a typo fails at startup, not mid-fight.
     */
    private static final String MUSIC = "battle";

    private final String variantName;
    private final String[] abilityNames;

    public MonsterEncounter(String title, String variantName, String... abilityNames) {
        super(title, MUSIC);
        if (abilityNames == null) {
            throw new IllegalArgumentException("Bad encounter: the ability list can't be null");
        }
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
}
