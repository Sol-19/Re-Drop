package tests.battle.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import abilities.buffs.plain.Fortify;
import abilities.debuffs.plain.LowPower;
import battle.combat.DamageCalculator;
import entities.Monster;
import entities.MonsterFactory;
import entities.Player;
import items.weapons.Dagger;
import items.weapons.EarthHammer;
import items.weapons.WindGauntlet;
import items.weapons.Weapon;
import org.junit.jupiter.api.Test;

class DamageCalculatorTest {
    private final Player player = Player.getInstance();

    private int hit(Weapon weapon, Monster monster) {
        return DamageCalculator.playerDamage(player, weapon, monster,
                DamageCalculator.effectiveness(weapon, monster));
    }

    @Test
    void weaknessDoublesTheDamage() {
        assertEquals(30, hit(new EarthHammer(), MonsterFactory.createMonster("BrineSlime")));
    }

    @Test
    void neutralElementDoesNormalDamage() {
        assertEquals(15, hit(new EarthHammer(), MonsterFactory.createMonster("MagmaSlime")));
    }

    @Test
    void resistanceHalvesTheDamage() {
        assertEquals(9, hit(new WindGauntlet(), MonsterFactory.createMonster("MagmaSlime")));
    }

    @Test
    void fortifyLowersTheDamageTaken() {
        assertEquals(7, hit(new Dagger(), MonsterFactory.createMonster("AirSlime", new Fortify())));
    }

    @Test
    void lowPowerLowersTheMonstersHit() {
        assertEquals(6, DamageCalculator.monsterDamage(MonsterFactory.createMonster("MudSlime", new LowPower())));
    }

    @Test
    void damageIsNeverBelowOne() {
        assertEquals(1, DamageCalculator.monsterDamage(MonsterFactory.createMonster("AirSlime"), 0.01));
    }
}
