package battle;

import battle.combat.DamageCalculator;
import battle.edits.EditResult;
import battle.edits.EditRules;
import battle.encounters.Encounter;
import battle.events.BattleEvents;
import battle.events.BattleListener;
import battle.events.BattleResult;
import entities.GlitchDecorator;
import entities.Monster;
import entities.MonsterFactory;
import entities.Player;
import items.weapons.Weapon;
import variants.Effectiveness;

public class Battle implements Fight {
    /*
    Summary:
    One fight between the player and one encounter's monster (battle-rules §1).
    Its one job is the turn flow: whose turn it is, what happens in what order,
    and when the fight ends. The player goes first. On their turn they can make
    edits (1 Code Block each), then they attack and the monster takes its turn. A win or a loss is checked
    after every hit (BR-5).

    The details are asked of the classes that own them, one folder per job:
    - combat/     DamageCalculator: how much damage a hit does (BR-9, BR-10)
    - edits/      EditRules: whether an edit is applied, refused, warned or glitched (BR-20 to BR-25)
    - encounters/ Encounter: the scripted fight and its special rule (E1's attack lock)
    - events/     BattleEvents: telling the listeners what happened (Observer)

    Battle is the one class the rest of the game (the GUI, the console) should call.
    The helpers above are public only because they sit in sub-packages.

    How to drive a fight: on the player's turn, call playerAttack() or one of the edits.
    If that ends the player's turn (an attack, or an edit that answers GLITCHED) and the fight
    isn't over, call monsterTurn(). isPlayerTurn() says whose turn it is, e.g. to turn
    the buttons on or off, or to wait for an animation before the monster acts.

    The player's equipped weapon is taken when the battle starts and kept for the whole
    fight, retries included (BR-12): no switching weapons mid-fight.

    It never prints anything: the listeners hear what happened, and attacks still return
    their damage. Nothing is random (BR-6): the same choices always play out the same way.

    Abilities never appear here by name. The monster's abilities only change numbers,
    which DamageCalculator and Monster.startTurn read through the three interfaces.
     */
    private final Player player;
    private final Encounter encounter;
    private final Weapon weapon;          // locked for the whole fight (BR-12)
    private final int startingCodeBlocks; // given back on a retry (BR-30)
    private final BattleEvents events = new BattleEvents();
    private Monster monster;              // these two are made again for each attempt
    private EditRules editRules;
    private BattleResult result = BattleResult.ONGOING;
    private boolean playerTurn = true;
    private boolean glitched = false;     // a wrong edit made the monster overpowered (BR-25)

    public Battle(Player player, Encounter encounter) {
        if (player == null || encounter == null) {
            throw new IllegalArgumentException("A battle needs a player and an encounter");
        }
        this.player = player;
        this.encounter = encounter;
        this.weapon = player.getEquippedWeapon();
        this.startingCodeBlocks = player.getCodeBlocks();
        startAttempt();
        player.setHealthPoints(player.getMaxHealthPoints()); // BR-1: the player starts at full HP
    }

    @Override
    public void addListener(BattleListener listener) {
        events.add(listener);
    }

    // The weapon this fight uses: the one equipped when it started
    @Override
    public Weapon getWeapon() {
        return weapon;
    }

    // The monster can change on a retry, so always ask the battle for it
    @Override
    public Monster getMonster() {
        return monster;
    }

    // False while E1's monster is still floating (EncounterRule.FLOATING). The menu hides Attack then.
    @Override
    public boolean canAttack() {
        return !encounter.isAttackLocked(monster);
    }

    // True when the monster is out of reach and there are no Code Blocks left to change it
    @Override
    public boolean isStuck() {
        return !canAttack() && player.getCodeBlocks() == 0;
    }

    // True on the player's turn: attacking or editing is allowed (if the fight isn't over)
    @Override
    public boolean isPlayerTurn() {
        return playerTurn;
    }

    @Override
    public boolean isOver() {
        return result != BattleResult.ONGOING;
    }

    @Override
    public BattleResult getResult() {
        return result;
    }

    // ---- The player's turn: attack ----

    // Hit the monster with the fight's weapon. Returns the damage of the hit.
    @Override
    public int playerAttack() {
        checkTurn(true);
        if (!canAttack()) {
            throw new IllegalStateException("It's floating out of reach!");
        }
        Effectiveness effectiveness = DamageCalculator.effectiveness(weapon, monster);
        int damage = DamageCalculator.playerDamage(player, weapon, monster, effectiveness);
        monster.takeDamage(damage);
        playerTurn = false;
        events.message("You strike the " + monster.getSpecies() + " for " + damage + " damage!");
        tellEffectiveness(effectiveness);
        events.monsterChanged(monster);
        checkEnd();
        return damage;
    }

    // ---- The player's turn: edit (BR-20) ----

    @Override
    public EditResult changeVariant(String name) {
        return edit(() -> monster.setVariant(MonsterFactory.variantByName(name)));
    }

    @Override
    public EditResult addAbility(int slot, String name) {
        return edit(() -> monster.addAbility(slot, name));
    }

    @Override
    public EditResult changeAbility(int slot, String name) {
        return edit(() -> monster.changeAbility(slot, name));
    }

    @Override
    public EditResult removeAbility(int slot) {
        return edit(() -> monster.removeAbility(slot));
    }

    // For when the player backs out of a wrong edit: the next one warns again instead of glitching
    @Override
    public void resetWarning() {
        editRules.resetWarning();
    }

    // ---- The monster's turn ----

    // Start-of-turn effects (BR-7), then one hit (BR-8).
    // Returns the damage dealt to the player, or 0 if a start-of-turn loss defeated it first.
    @Override
    public int monsterTurn() {
        checkTurn(false);
        playerTurn = true;
        monster.startTurn();
        events.monsterChanged(monster);
        checkEnd();
        if (isOver()) {
            return 0;
        }
        return monsterHit();
    }

    // ---- Retry (BR-30, BR-32) ----

    // Starts the same encounter again, at any time (also from the pause menu):
    // a fresh monster, full HP, the Code Blocks from the battle's start, and a new warning.
    // The weapon stays: after a loss you know the enemy, so no counter-picking (BR-12).
    // A won fight can't be retried: that would give back the Code Blocks spent winning it.
    @Override
    public void retry() {
        if (result == BattleResult.VICTORY) {
            throw new IllegalStateException("The battle is already won");
        }
        startAttempt();
        player.setHealthPoints(player.getMaxHealthPoints());
        int refund = startingCodeBlocks - player.getCodeBlocks();
        if (refund > 0) {
            player.addCodeBlocks(refund);
        }
        result = BattleResult.ONGOING;
        playerTurn = true;
        events.monsterChanged(monster);
        events.playerChanged(player);
    }

    // A fresh monster, with fresh edit rules (the warning, the shake) to go with it.
    // Used at the start and on every retry.
    private void startAttempt() {
        monster = encounter.createMonster();
        editRules = new EditRules(player, encounter.getRule(), events);
        glitched = false;
    }

    // ---- What an edit means for the fight ----

    // BR-22: one flow for every kind of edit. EditRules judges and applies it,
    // then the fight carries on from its answer.
    private EditResult edit(Runnable change) {
        checkTurn(true);
        EditResult outcome = editRules.attempt(change);
        switch (outcome) {
            case APPLIED -> afterEdit();
            case GLITCHED -> glitchMonster();
            case REFUSED, WARNED -> { } // free: still the player's turn
        }
        return outcome;
    }

    // Tells the listeners what the edit changed. Only a glitch ends the player's turn
    private void afterEdit() {
        events.monsterChanged(monster);
        events.playerChanged(player);
    }

    // BR-25: the monster becomes overpowered, so its hit on the next monsterTurn() loses the battle
    private void glitchMonster() {
        glitched = true;
        monster = new GlitchDecorator(monster);
        playerTurn = false;
        afterEdit();
    }

    // ---- Hits ----

    // The monster's one hit on its turn (BR-8)
    private int monsterHit() {
        int damage = DamageCalculator.monsterDamage(monster);
        player.takeDamage(damage);
        events.message("The " + monster.getSpecies() + " strikes you for " + damage + " damage!");
        events.playerChanged(player);
        checkEnd();
        return damage;
    }

    private void tellEffectiveness(Effectiveness effectiveness) {
        switch (effectiveness) {
            case SUPER_EFFECTIVE -> events.message("The elements are on your side!");
            case NOT_VERY_EFFECTIVE -> events.message("Its element resists your weapon...");
            case NEUTRAL -> { } // nothing to say
        }
    }

    // ---- Turns and the end ----

    // BR-2: the player and the monster take turns, and nothing happens after the end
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
        if (!monster.isAlive()) {
            endBattle(BattleResult.VICTORY);
        } else if (!player.isAlive()) {
            endBattle(glitched ? BattleResult.GLITCHED : BattleResult.DEFEAT);
        }
    }

    private void endBattle(BattleResult ending) {
        result = ending;
        events.battleEnded(ending);
    }
}
