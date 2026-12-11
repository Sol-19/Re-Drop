package tests.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import entities.Player;
import items.weapons.Dagger;
import items.weapons.WindGauntlet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PlayerTest {
    private final Player player = Player.getInstance();

    @BeforeEach
    void reset() {
        player.setHealthPoints(player.getMaxHealthPoints());
        while (player.getCodeBlocks() > 0) {
            player.spendCodeBlock();
        }
        player.equip(new Dagger());
    }

    @Test
    void startsWith100HpAnd10Attack() {
        assertEquals(100, player.getMaxHealthPoints());
        assertEquals(10, player.getAttackPoints());
    }

    @Test
    void spendingACodeBlockUsesOneUp() {
        player.addCodeBlocks(2);
        player.spendCodeBlock();
        assertEquals(1, player.getCodeBlocks());
    }

    @Test
    void spendingWithNoCodeBlocksThrows() {
        assertThrows(IllegalStateException.class, player::spendCodeBlock);
    }

    @Test
    void cannotEquipAWeaponSheDoesNotOwn() {
        assertThrows(IllegalArgumentException.class, () -> player.equip(new WindGauntlet()));
    }

    @Test
    void cannotGetTheSameWeaponTwice() {
        assertThrows(IllegalArgumentException.class, () -> player.addWeapon(new Dagger()));
    }
}
