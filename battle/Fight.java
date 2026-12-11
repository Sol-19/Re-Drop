package battle;

import battle.combat.DamageCalculator;
import battle.edits.EditResult;
import battle.edits.EditRules;
import battle.events.BattleEvents;
import battle.events.BattleListener;
import battle.events.BattleResult;
import entities.Monster;
import entities.MonsterFactory;
import entities.Player;
import items.weapons.Weapon;
import java.util.function.Consumer;
import variants.Effectiveness;

public abstract class Fight {
    /*
    Summary:
    The turn flow shared by Battle and ChimeraBattle: whose turn it is, the order of each step,
    and when the fight ends. The steps are final here (Template Method), and the subclasses only
    fill in the protected abstract methods. The weapon is locked for each attempt.
     */
    private final Player player;
    private Weapon weapon;                // locked until the next attempt
    private final int startingCodeBlocks; // given back on a retry
    private final BattleEvents events = new BattleEvents();
    private EditRules editRules;          // made again for each attempt
    private BattleResult result = BattleResult.ONGOING;
    private boolean playerTurn = true;
    private boolean glitched = false;     // a wrong edit made the enemy overpowered

    // The subclass calls startAttempt() at the end of its own constructor
    protected Fight(Player player) {
        if (player == null) {
            throw new IllegalArgumentException("A battle needs a player");
        }
        this.player = player;
        this.startingCodeBlocks = player.getCodeBlocks();
    }

    public void addListener(BattleListener listener) {
        events.add(listener);
    }

    // The weapon this attempt uses: the one equipped when it started
    public Weapon getWeapon() {
        return weapon;
    }

    // True on the player's turn: attacking or editing is allowed (if the fight isn't over)
    public boolean isPlayerTurn() {
        return playerTurn;
    }

    public boolean isOver() {
        return result != BattleResult.ONGOING;
    }

    public BattleResult getResult() {
        return result;
    }

    // The enemy the attack and the edits go to. It can change on a retry (and in a
    // ChimeraBattle when the player selects a part), so always ask the fight for it.
    public abstract Monster getMonster();

    // The enemy that hits on the enemy's next turn (in a ChimeraBattle, the next part in the rotation)
    public abstract Monster getAttacker();

    // True when the player can pick which enemy the attack and the edits go to (the Chimera's parts)
    public abstract boolean canSelectTarget();

    // Moves the attack and the edits to the next living enemy. Does nothing when there's only one
    public abstract void selectNextTarget();

    // What the fight's enemy is called, like "Slime" or "Chimera"
    public abstract String getEnemyName();

    // ---- The player's turn: attack ----

    // Hits getMonster() with the fight's weapon and returns the damage
    public final int playerAttack() {
        checkTurn(true);
        Monster target = getMonster();
        Effectiveness effectiveness = DamageCalculator.effectiveness(weapon, target);
        int damage = DamageCalculator.playerDamage(player, weapon, target, effectiveness);
        target.takeDamage(damage);
        playerTurn = false;
        events.message("You strike the " + targetName() + " for " + damage + " damage!");
        tellEffectiveness(effectiveness);
        enemyChanged();
        checkEnd();
        return damage;
    }

    // ---- The player's turn: edit getMonster() ----

    public final EditResult changeVariant(String name) {
        return edit(monster -> monster.setVariant(MonsterFactory.variantByName(name)));
    }

    public final EditResult addAbility(int slot, String name) {
        return edit(monster -> monster.addAbility(slot, name));
    }

    public final EditResult changeAbility(int slot, String name) {
        return edit(monster -> monster.changeAbility(slot, name));
    }

    public final EditResult removeAbility(int slot) {
        return edit(monster -> monster.removeAbility(slot));
    }

    // For when the player backs out of a wrong edit: the next one warns again instead of glitching
    public void resetWarning() {
        editRules.resetWarning();
    }

    // ---- The enemy's turn ----

    // Start-of-turn effects, then one hit. Returns the damage, or 0 if the enemy died first
    public final int monsterTurn() {
        checkTurn(false);
        playerTurn = true;
        startOfTurnEffects();
        checkEnd();
        if (isOver()) {
            return 0;
        }
        return enemyHit();
    }

    // ---- Retry ----

    // Starts the fight again with fresh enemies, full HP, the starting Code Blocks
    // and the weapon equipped now. A won fight can't be retried.
    public final void retry() {
        if (result == BattleResult.VICTORY) {
            throw new IllegalStateException("The battle is already won");
        }
        startAttempt();
        int refund = startingCodeBlocks - player.getCodeBlocks();
        if (refund > 0) {
            player.addCodeBlocks(refund);
        }
        result = BattleResult.ONGOING;
        playerTurn = true;
        allEnemiesChanged();
        events.playerChanged(player);
    }

    // ---- For Battle and ChimeraBattle: what they can use ----

    protected Player getPlayer() {
        return player;
    }

    protected BattleEvents getEvents() {
        return events;
    }

    // The equipped weapon, new enemies, new edit rules and a full-HP player, at the start and on every retry.
    // Subclasses call it last in their constructors, so their fields are ready for createEnemies().
    protected final void startAttempt() {
        weapon = player.getEquippedWeapon();
        createEnemies();
        editRules = new EditRules(player, events);
        glitched = false;
        healPlayer();
    }

    // One hit on the player, then the end check. Returns the damage
    protected final int hitPlayer(String attackerName, int damage) {
        player.takeDamage(damage);
        events.message("The " + attackerName + " strikes you for " + damage + " damage!");
        events.playerChanged(player);
        checkEnd();
        return damage;
    }

    // ---- For Battle and ChimeraBattle: what they fill in ----

    // Builds this attempt's enemies from the encounter
    protected abstract void createEnemies();

    // True when every enemy is at 0 HP
    protected abstract boolean isEnemyDefeated();

    // The start-of-turn effects of every living enemy
    protected abstract void startOfTurnEffects();

    // The enemy's one hit. Returns hitPlayer(...)
    protected abstract int enemyHit();

    // How the messages name getMonster(), after "the": "Slime", "Chimera's Head (Ghoul)"
    protected abstract String targetName();

    // Tells the listeners that the enemy the player just hit or edited changed
    protected abstract void enemyChanged();

    // Tells the listeners about every enemy (after a retry made them fresh)
    protected abstract void allEnemiesChanged();

    // Makes the edited enemy overpowered (a GlitchDecorator)
    protected abstract void glitchEnemy();

    // ---- What an edit means for the fight ----

    // Every kind of edit goes through here: EditRules judges it, then the fight acts on the answer
    private EditResult edit(Consumer<Monster> change) {
        checkTurn(true);
        Monster target = getMonster();
        EditResult outcome = editRules.attempt(() -> change.accept(target));
        switch (outcome) {
            case APPLIED -> afterEdit();
            case GLITCHED -> glitch();
            case REFUSED, WARNED -> { } // free: still the player's turn
        }
        return outcome;
    }

    // Tells the listeners what the edit changed. Only a glitch ends the player's turn
    private void afterEdit() {
        enemyChanged();
        events.playerChanged(player);
    }

    // The enemy becomes overpowered, so its next hit loses the battle
    private void glitch() {
        glitched = true;
        glitchEnemy();
        playerTurn = false;
        afterEdit();
    }

    // ---- Turns and the end ----

    // Stops moves out of turn or after the fight is over
    private void checkTurn(boolean forPlayer) {
        if (isOver()) {
            throw new IllegalStateException("The battle is over");
        }
        if (playerTurn != forPlayer) {
            throw new IllegalStateException(forPlayer ? "It's the monster's turn" : "It's the player's turn");
        }
    }

    // Checked after every hit
    private void checkEnd() {
        if (isOver()) {
            return;
        }
        if (isEnemyDefeated()) {
            endBattle(BattleResult.VICTORY);
        } else if (!player.isAlive()) {
            endBattle(glitched ? BattleResult.GLITCHED : BattleResult.DEFEAT);
        }
    }

    private void tellEffectiveness(Effectiveness effectiveness) {
        switch (effectiveness) {
            case SUPER_EFFECTIVE -> events.message("The elements are on your side!");
            case NOT_VERY_EFFECTIVE -> events.message("Its element resists your weapon...");
            case NEUTRAL -> { } // nothing to say
        }
    }

    private void endBattle(BattleResult ending) {
        result = ending;
        if (ending == BattleResult.VICTORY) {
            healPlayer();
            events.playerChanged(player);
        }
        events.battleEnded(ending);
    }

    private void healPlayer() {
        player.setHealthPoints(player.getMaxHealthPoints());
    }
}
