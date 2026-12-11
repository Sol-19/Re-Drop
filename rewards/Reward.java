package rewards;

import entities.Player;
import items.weapons.Weapon;

/*
Summary:
What a chest gives: an optional weapon and some Code Blocks.
A weapon the player already owns is skipped.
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
        if (weapon != null && !player.owns(weapon)) {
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
}