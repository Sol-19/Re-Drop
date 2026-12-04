package battle.edits;

import battle.encounters.EncounterRule;
import battle.events.BattleEvents;
import entities.Player;
import exceptions.HarmlessEditException;
import exceptions.InvalidEditException;
import exceptions.InvalidMonsterException;

public final class EditRules {
    /*
    Summary:
    Judges one edit attempt and applies it if it's allowed (BR-20 to BR-25):
    - no Code Blocks left:      not allowed at all (BR-4)
    - E4's GROUND_SHAKE:        the first attempt is cancelled and counts as a wrong edit
    - a harmless mistake:       refused for free (a wrong slot, a duplicate, BR-23)
    - a wrong edit:             the first one only warns (BR-24), the second one glitches (BR-25)
    - otherwise:                applied, for 1 Code Block (BR-20)

    It answers with an EditResult. Battle then does what that means for the fight:
    still the player's turn after APPLIED, an overpowered monster's turn after GLITCHED.
    The edit itself validates and applies itself through Monster (BR-22).

    One is made for each attempt at a fight, so the warning and the shake
    come back on a retry (BR-30).

    Only Battle uses this class. It's public only because Battle sits in the parent package
    (Java has no "parent package only" access). Everything outside battle/ goes through Battle.
     */
    private static final String SHAKE_REASON = "The tremor twisted your spell!";

    private final Player player;
    private final EncounterRule rule;
    private final BattleEvents events;
    private boolean warned = false; // BR-24: the battle's one warning is used up
    private boolean shaken = false; // E4's GROUND_SHAKE has happened

    public EditRules(Player player, EncounterRule rule, BattleEvents events) {
        this.player = player;
        this.rule = rule;
        this.events = events;
    }

    // Tries one edit. Throws IllegalStateException if there are no Code Blocks left.
    public EditResult attempt(Runnable edit) {
        if (player.getCodeBlocks() == 0) {
            throw new IllegalStateException("No Code Blocks left"); // BR-4
        }
        if (rule == EncounterRule.GROUND_SHAKE && !shaken) {
            shaken = true; // E4: the first edit attempt is cancelled, and the warning is used up
            events.message("The ground shakes!");
            return wrongEdit(SHAKE_REASON);
        }
        try {
            edit.run();
        } catch (HarmlessEditException e) {
            events.message(e.getMessage());
            return EditResult.REFUSED; // BR-23: free, still the player's turn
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

    // BR-24: the first wrong edit only warns (free, not applied).
    // BR-25: the second one glitches the monster; Battle carries that out.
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
