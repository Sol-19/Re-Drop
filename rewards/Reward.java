package rewards;

import entities.Player;
import items.weapons.Weapon;

/*
Summary:
What a chest gives for a win: an optional weapon and some Code Blocks.
The scene that has the chest decides both (the last chest gives only Code Blocks).
A weapon the player already owns is skipped, so giving a reward never crashes.
Code Blocks are the resource spent on edits (Player.spendCodeBlock).
 */

public record Reward(Weapon weapon, int codeBlocks) {
    public Reward {
        if (codeBlocks < 0) {
            throw new IllegalArgumentException("Code Blocks can't be negative");
        }
    }

    // Gives the reward to the player. Returns a short line to show, e.g. "Earth Hammer + 3 Code Blocks".
    public String giveTo(Player player) {
        StringBuilder text = new StringBuilder();
        if (weapon != null && !owns(player)) {
            player.addWeapon(weapon);
            text.append(weapon);
        }
        if (codeBlocks > 0) {
            player.addCodeBlocks(codeBlocks);
            if (text.length() > 0) {
                text.append(" + ");
            }
            text.append(codeBlocks).append(" Code Block").append(codeBlocks == 1 ? "" : "s");
        }
        return text.toString();
    }

    private boolean owns(Player player) {
        for (Weapon owned : player.getWeapons()) {
            if (owned.getClass() == weapon.getClass()) {
                return true;
            }
        }
        return false;
    }
}