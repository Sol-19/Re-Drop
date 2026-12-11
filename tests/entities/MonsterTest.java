package tests.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import abilities.buffs.plain.Fortify;
import abilities.buffs.plain.Regeneration;
import abilities.debuffs.plain.Decay;
import entities.Monster;
import entities.MonsterFactory;
import exceptions.HarmlessEditException;
import exceptions.InvalidEditException;
import exceptions.InvalidMonsterException;
import org.junit.jupiter.api.Test;
import variants.Element;

class MonsterTest {
    @Test
    void createsAMonsterFromItsVariantName() {
        Monster slime = MonsterFactory.createMonster("AirSlime");
        assertEquals(60, slime.getHealthPoints());
        assertEquals(15, slime.getAttackPoints());
        assertEquals(Element.WIND, slime.getElement());
    }

    @Test
    void unknownVariantNameThrows() {
        assertThrows(InvalidMonsterException.class, () -> MonsterFactory.createMonster("airslime"));
    }

    @Test
    void addsAnAllowedAbility() {
        Monster slime = MonsterFactory.createMonster("AirSlime");
        slime.addAbility(1, "Fortify");
        assertEquals("Fortify", slime.getAbility(1).getName());
    }

    @Test
    void abilityTheSpeciesCannotHaveThrows() {
        Monster slime = MonsterFactory.createMonster("AirSlime");
        assertThrows(InvalidEditException.class, () -> slime.addAbility(1, "Berserk"));
    }

    @Test
    void duplicateAbilityThrows() {
        Monster slime = MonsterFactory.createMonster("AirSlime", new Fortify());
        assertThrows(HarmlessEditException.class, () -> slime.addAbility(2, "Fortify"));
    }

    @Test
    void changingVariantKeepsTheHpPercentage() {
        Monster slime = MonsterFactory.createMonster("AirSlime");
        slime.setHealthPoints(30);
        slime.setVariant(MonsterFactory.variantByName("MudSlime"));
        assertEquals(60, slime.getHealthPoints());
        assertEquals(120, slime.getMaxHealthPoints());
    }

    @Test
    void changingIntoAnotherSpeciesThrows() {
        Monster slime = MonsterFactory.createMonster("AirSlime");
        assertThrows(InvalidMonsterException.class,
                () -> slime.setVariant(MonsterFactory.variantByName("GaleWolf")));
    }

    @Test
    void regenerationHealsAtTheStartOfItsTurn() {
        Monster slime = MonsterFactory.createMonster("MudSlime", new Regeneration());
        slime.setHealthPoints(50);
        slime.startTurn();
        assertEquals(62, slime.getHealthPoints());
    }

    @Test
    void decayHurtsAtTheStartOfItsTurn() {
        Monster slime = MonsterFactory.createMonster("MudSlime", new Decay());
        slime.setHealthPoints(50);
        slime.startTurn();
        assertEquals(44, slime.getHealthPoints());
    }
}
