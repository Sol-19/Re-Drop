package battle.edits;

import battle.events.BattleEvents;
import entities.Player;
import exceptions.HarmlessEditException;
import exceptions.InvalidEditException;
import exceptions.InvalidMonsterException;

public final class EditRules {
    /*
    Summary:
    Judges one edit and applies it if it's allowed. A harmless mistake is refused for free,
    the first wrong edit only warns, the second one glitches, and anything else costs 1 Code Block.
    A new one is made for each attempt, so the warning comes back on a retry.
     */
    private final Player player;
    private final BattleEvents events;
    private boolean warned = false; // the battle's one warning is used up

    public EditRules(Player player, BattleEvents events) {
        this.player = player;
        this.events = events;
    }

    // Tries one edit. Throws IllegalStateException if there are no Code Blocks left.
    public EditResult attempt(Runnable edit) {
        if (player.getCodeBlocks() == 0) {
            throw new IllegalStateException("No Code Blocks left");
        }
        try {
            edit.run();
        } catch (HarmlessEditException e) {
            events.message(e.getMessage());
            return EditResult.REFUSED; // free, still the player's turn
        } catch (InvalidEditException | InvalidMonsterException e) {
            return wrongEdit(e.getMessage());
        }
        player.spendCodeBlock();
        return EditResult.APPLIED;
    }

    // The next wrong edit warns again instead of glitching
    public void resetWarning() {
        warned = false;
    }

    // The first wrong edit only warns; the second one glitches the monster
    private EditResult wrongEdit(String reason) {
        if (!warned) {
            warned = true;
            events.warning(reason);
            return EditResult.WARNED;
        }
        events.message(reason);
        return EditResult.GLITCHED;
    }
}
