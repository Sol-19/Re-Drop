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
    A fight between the player and an encounter (battle-rules §1): a normal Battle, or the
    Chimera's ChimeraBattle. Its one job is the turn flow: whose turn it is, what happens in
    what order, and when the fight ends. The player goes first. On their turn they can make
    edits (1 Code Block each, BR-3), then they attack and the enemy takes its turn.
    A win or a loss is checked after every hit (BR-5).

    Fight holds everything the two fights share, and it fixes the order of every step:
    playerAttack(), the edits, monsterTurn() and retry() are final here (Template Method).
    A subclass only fills in what's different through the protected abstract methods:
    which enemies there are, how they start their turn and hit, and how they're named and shown.

    The details are asked of the classes that own them, one folder per job:
    - combat/     DamageCalculator: how much damage a hit does (BR-9, BR-10)
    - edits/      EditRules: whether an edit is applied, refused, warned or glitched (BR-20 to BR-25)
    - encounters/ Encounter: the scripted fight and its special rule (E1's attack lock)
    - events/     BattleEvents: telling the listeners what happened (Observer)

    A Fight is what the rest of the game (the GUI, the console) should call.
    The helpers above are public only because they sit in sub-packages.

    How to drive a fight: on the player's turn, call playerAttack() or one of the edits.
    If that ends the player's turn (an attack, or an edit that answers GLITCHED) and the fight
    isn't over, call monsterTurn(). isPlayerTurn() says whose turn it is, e.g. to turn
    the buttons on or off, or to wait for an animation before the monster acts.
    The attack and the edits go to getMonster(): in a ChimeraBattle, the part the player selected.

    The player's equipped weapon is taken when the fight starts and kept for the whole
    fight, retries included (BR-12): no switching weapons mid-fight.

    It never prints anything: the listeners hear what happened, and attacks still return
    their damage. Nothing is random (BR-6): the same choices always play out the same way.

    Abilities never appear here by name. The enemy's abilities only change numbers,
    which DamageCalculator and Monster.startTurn read through the three interfaces.
     */
    private final Player player;
    private final Weapon weapon;          // locked for the whole fight (BR-12)
    private final int startingCodeBlocks; // given back on a retry (BR-30)
    private final BattleEvents events = new BattleEvents();
    private EditRules editRules;          // made again for each attempt
    private BattleResult result = BattleResult.ONGOING;
    private boolean playerTurn = true;
    private boolean glitched = false;     // a wrong edit made the enemy overpowered (BR-25)

    // The subclass calls startAttempt() at the end of its own constructor
    protected Fight(Player player) {
        if (player == null) {
            throw new IllegalArgumentException("A battle needs a player");
        }
        this.player = player;
        this.weapon = player.getEquippedWeapon();
        this.startingCodeBlocks = player.getCodeBlocks();
    }

    public void addListener(BattleListener listener) {
        events.add(listener);
    }

    // The weapon this fight uses: the one equipped when it started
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

    // False when the attack is locked (E1's floating slime). The menu hides Attack then.
    public abstract boolean canAttack();

    // True when the player can't attack and has no Code Blocks left to change that
    public abstract boolean isStuck();

    // True when the player can pick which enemy the attack and the edits go to (the Chimera's parts)
    public abstract boolean canSelectTarget();

    // Moves the attack and the edits to the next living enemy. Does nothing when there's only one
    public abstract void selectNextTarget();

    // What the fight's enemy is called, like "Slime" or "Chimera"
    public abstract String getEnemyName();

    // ---- The player's turn: attack ----

    // Hit getMonster() with the fight's weapon (BR-9). Returns the damage of the hit.
    public final int playerAttack() {
        checkTurn(true);
        if (!canAttack()) {
            throw new IllegalStateException("It's floating out of reach!"); // E1's lock, the only time canAttack() is false
        }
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

    // ---- The player's turn: edit getMonster() (BR-20) ----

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

    // Start-of-turn effects (BR-7), then one hit (BR-8).
    // Returns the damage dealt to the player, or 0 if a start-of-turn loss defeated the enemy first.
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

    // ---- Retry (BR-30, BR-32) ----

    // Starts the same encounter again, at any time (also from the pause menu):
    // fresh enemies, full HP, the Code Blocks from the battle's start, and a new warning.
    // The weapon stays: after a loss you know the enemy, so no counter-picking (BR-12).
    // A won fight can't be retried: that would give back the Code Blocks spent winning it.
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

    // A fresh attempt: new enemies, new edit rules (the warning) and a full-HP player (BR-1, BR-31).
    // Used at the start and on every retry. Battle and ChimeraBattle are final and call it last in their
    // constructors, so their own fields are ready when createEnemies() runs (code-review R12).
    protected final void startAttempt() {
        createEnemies();
        editRules = new EditRules(player, events);
        glitched = false;
        player.setHealthPoints(player.getMaxHealthPoints());
    }

    // One hit on the player, then the end check (BR-5). Returns the damage.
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

    // BR-7: the start-of-turn effects of every living enemy
    protected abstract void startOfTurnEffects();

    // BR-8: the enemy's one hit. Returns hitPlayer(...)
    protected abstract int enemyHit();

    // How the messages name getMonster(), after "the": "Slime", "Chimera's Head (Ghoul)"
    protected abstract String targetName();

    // Tells the listeners that the enemy the player just hit or edited changed
    protected abstract void enemyChanged();

    // Tells the listeners about every enemy (after a retry made them fresh)
    protected abstract void allEnemiesChanged();

    // BR-25: makes the enemy the player was editing overpowered (a GlitchDecorator)
    protected abstract void glitchEnemy();

    // ---- What an edit means for the fight ----

    // BR-22: one flow for every kind of edit. EditRules judges and applies it to getMonster()
    // (the selected part in a ChimeraBattle), then the fight carries on from its answer.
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

    // BR-25: the enemy becomes overpowered, so its hit on the next monsterTurn() loses the battle
    private void glitch() {
        glitched = true;
        glitchEnemy();
        playerTurn = false;
        afterEdit();
    }

    // ---- Turns and the end ----

    // BR-2: the player and the enemy take turns, and nothing happens after the end
    private void checkTurn(boolean forPlayer) {
        if (isOver()) {
            throw new IllegalStateException("The battle is over");
        }
        if (playerTurn != forPlayer) {
            throw new IllegalStateException(forPlayer ? "It's the monster's turn" : "It's the player's turn");
        }
    }

    // BR-5: checked after every hit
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
        events.battleEnded(ending);
    }
}
