package tests.battle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import battle.ChimeraBattle;
import battle.encounters.Encounters;
import battle.events.BattleResult;
import entities.ChimeraPart;
import entities.Player;
import items.weapons.Dagger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ChimeraBattleTest {
    private final Player player = Player.getInstance();
    private ChimeraBattle battle;

    @BeforeEach
    void reset() {
        player.setHealthPoints(player.getMaxHealthPoints());
        player.equip(new Dagger());
        battle = new ChimeraBattle(player, Encounters.CHIMERA);
    }

    @Test
    void startsOnTheHead() {
        assertEquals(ChimeraPart.HEAD, battle.getSelectedPart());
    }

    @Test
    void partsTakeTurnsAttacking() {
        assertEquals(ChimeraPart.HEAD, battle.getNextAttacker());
        battle.playerAttack();
        battle.monsterTurn();
        assertEquals(ChimeraPart.UPPER_BODY, battle.getNextAttacker());
    }

    @Test
    void winsOnlyWhenEveryPartIsDestroyed() {
        battle.getMonster().setHealthPoints(1);
        battle.playerAttack();
        assertFalse(battle.isOver());
        battle.monsterTurn();

        battle.getMonster().setHealthPoints(1);
        battle.playerAttack();
        assertFalse(battle.isOver());
        battle.monsterTurn();

        battle.getMonster().setHealthPoints(1);
        battle.playerAttack();
        assertEquals(BattleResult.VICTORY, battle.getResult());
    }
}
