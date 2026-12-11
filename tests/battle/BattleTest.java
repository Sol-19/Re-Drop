package tests.battle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import battle.Battle;
import battle.edits.EditResult;
import battle.encounters.MonsterEncounter;
import battle.events.BattleResult;
import entities.Player;
import items.weapons.Dagger;
import items.weapons.EarthHammer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BattleTest {
    private final Player player = Player.getInstance();
    private final MonsterEncounter slime = new MonsterEncounter("Slime", "AirSlime");

    @BeforeEach
    void reset() {
        player.setHealthPoints(player.getMaxHealthPoints());
        while (player.getCodeBlocks() > 0) {
            player.spendCodeBlock();
        }
        player.equip(new Dagger());
    }

    @Test
    void validEditCostsOneCodeBlock() {
        player.addCodeBlocks(1);
        Battle battle = new Battle(player, slime);
        assertEquals(EditResult.APPLIED, battle.addAbility(1, "Fortify"));
        assertEquals(0, player.getCodeBlocks());
        assertTrue(battle.isPlayerTurn());
    }

    @Test
    void firstWrongEditOnlyWarns() {
        player.addCodeBlocks(1);
        Battle battle = new Battle(player, slime);
        assertEquals(EditResult.WARNED, battle.addAbility(1, "Berserk"));
        assertEquals(1, player.getCodeBlocks());
    }

    @Test
    void secondWrongEditGlitchesTheMonster() {
        player.addCodeBlocks(1);
        Battle battle = new Battle(player, slime);
        battle.addAbility(1, "Berserk");
        assertEquals(EditResult.GLITCHED, battle.addAbility(1, "Berserk"));
        assertTrue(battle.getMonster().isGlitched());
        battle.monsterTurn();
        assertEquals(BattleResult.GLITCHED, battle.getResult());
    }

    @Test
    void retryStartsTheFightOver() {
        player.addCodeBlocks(2);
        Battle battle = new Battle(player, slime);
        battle.addAbility(1, "Fortify");
        battle.playerAttack();
        battle.monsterTurn();
        battle.retry();
        assertEquals(2, player.getCodeBlocks());
        assertEquals(player.getMaxHealthPoints(), player.getHealthPoints());
        assertEquals(60, battle.getMonster().getHealthPoints());
        assertTrue(battle.getMonster().getAbilities().isEmpty());
    }

    @Test
    void retryUsesTheNewlyEquippedWeapon() {
        Battle battle = new Battle(player, slime);
        if (!player.owns(new EarthHammer())) {
            player.addWeapon(new EarthHammer());
        }
        player.equip(new EarthHammer());
        battle.retry();
        assertEquals("EarthHammer", battle.getWeapon().getName());
    }

    @Test
    void attackingOnTheMonstersTurnThrows() {
        Battle battle = new Battle(player, slime);
        battle.playerAttack();
        assertThrows(IllegalStateException.class, battle::playerAttack);
    }

    @Test
    void defeatingTheMonsterWins() {
        Battle battle = new Battle(player, slime);
        battle.getMonster().setHealthPoints(1);
        battle.playerAttack();
        assertEquals(BattleResult.VICTORY, battle.getResult());
    }
}
