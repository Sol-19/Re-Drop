package console;

import battle.events.BattleListener;
import battle.events.BattleResult;

public class ConsoleListener implements BattleListener {
    /*
    Summary:
    Prints what happens in a battle to the terminal (the console's side of the Observer).
    HP and Code Blocks aren't printed here: ConsoleGame shows them before every turn.
     */
    @Override
    public void onMessage(String text) {
        System.out.println("  " + text);
    }

    @Override
    public void onWarning(String reason) {
        System.out.println("  Omnis: W-W-Warning! Are you sure about this e-edit? (" + reason + ")");
        System.out.println("  Omnis: Cancel edit! ...Careful, kid. The next wrong edit will glitch it.");
    }

    @Override
    public void onBattleEnded(BattleResult result) {
        switch (result) {
            case VICTORY -> System.out.println("  Victory!");
            case DEFEAT -> System.out.println("  You were defeated...");
            case GLITCHED -> System.out.println("  The monster GLITCHED and became overpowered. Defeat.");
            default -> { }
        }
    }
}
