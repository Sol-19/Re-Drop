package battle.events;

import entities.ChimeraPart;
import entities.Monster;
import entities.Player;

public interface BattleListener {
    /*
    Summary:
    The Observer side of a battle: Battle calls these when something happens,
    so the console runner and the GUI can show it without Battle knowing about them.
    Every method does nothing by default, so a listener only overrides what it needs.
     */
    default void onMonsterChanged(Monster monster) {}     // HP, variant or abilities changed

    default void onPartChanged(ChimeraPart part, Monster monster) {}  // Chimera fight only: one of its three parts changed (HP, variant or abilities)

    default void onPlayerChanged(Player player) {}        // HP or Code Blocks changed

    default void onMessage(String text) {}                // "You hit for 30", "It's super effective!", "Slot 2 is empty"

    default void onWarning(String reason) {}              // the first wrong edit (BR-24): "A Slime's soul can't hold the power of Berserk."

    default void onBattleEnded(BattleResult result) {}    // fires once per fight
}
