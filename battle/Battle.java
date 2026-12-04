package battle;

import battle.combat.DamageCalculator;
import battle.edits.EditResult;
import battle.encounters.Encounter;
import battle.events.BattleResult;
import entities.GlitchDecorator;
import entities.Monster;
import entities.MonsterFactory;
import entities.Player;
import variants.Effectiveness;

public final class Battle extends Fight { // final: the constructor calls startAttempt() (see code-review R12)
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
    private Monster monster; // made again for each attempt

    public Battle(Player player, Encounter encounter) {
        super(player, encounter);
        startAttempt();
    }

    // The monster can change on a retry, so always ask the battle for it
    @Override
    public Monster getMonster() {
        return monster;
    }

    // False while E1's monster is still floating (EncounterRule.FLOATING). The menu hides Attack then.
    @Override
    public boolean canAttack() {
        return !getEncounter().isAttackLocked(monster);
    }

    // True when the monster is out of reach and there are no Code Blocks left to change it
    @Override
    public boolean isStuck() {
        return !canAttack() && getPlayer().getCodeBlocks() == 0;
    }

    // ---- The player's turn: attack ----

    // Hit the monster with the fight's weapon. Returns the damage of the hit.
    @Override
    public int playerAttack() {
        checkTurn(true);
        if (!canAttack()) {
            throw new IllegalStateException("It's floating out of reach!");
        }
        Effectiveness effectiveness = DamageCalculator.effectiveness(getWeapon(), monster);
        int damage = DamageCalculator.playerDamage(getPlayer(), getWeapon(), monster, effectiveness);
        monster.takeDamage(damage);
        setPlayerTurn(false);
        getEvents().message("You strike the " + monster.getSpecies() + " for " + damage + " damage!");
        tellEffectiveness(effectiveness);
        getEvents().monsterChanged(monster);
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

    // ---- The monster's turn ----

    // Start-of-turn effects (BR-7), then one hit (BR-8).
    // Returns the damage dealt to the player, or 0 if a start-of-turn loss defeated it first.
    @Override
    public int monsterTurn() {
        checkTurn(false);
        setPlayerTurn(true);
        monster.startTurn();
        getEvents().monsterChanged(monster);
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
        if (getResult() == BattleResult.VICTORY) {
            throw new IllegalStateException("The battle is already won");
        }
        startAttempt();
        int refund = getStartingCodeBlocks() - getPlayer().getCodeBlocks();
        if (refund > 0) {
            getPlayer().addCodeBlocks(refund);
        }
        setResult(BattleResult.ONGOING);
        setPlayerTurn(true);
        getEvents().monsterChanged(monster);
        getEvents().playerChanged(getPlayer());
    }

    // A fresh monster for each attempt (startAttempt() makes the edit rules to go with it)
    @Override
    protected void createEnemies() {
        monster = getEncounter().createMonster();
    }

    @Override
    protected boolean isEnemyDefeated() {
        return !monster.isAlive();
    }

    // ---- What an edit means for the fight ----

    // BR-22: one flow for every kind of edit. EditRules judges and applies it,
    // then the fight carries on from its answer.
    private EditResult edit(Runnable change) {
        checkTurn(true);
        EditResult outcome = getEditRules().attempt(change);
        switch (outcome) {
            case APPLIED -> afterEdit();
            case GLITCHED -> glitchMonster();
            case REFUSED, WARNED -> { } // free: still the player's turn
        }
        return outcome;
    }

    // Tells the listeners what the edit changed. Only a glitch ends the player's turn
    private void afterEdit() {
        getEvents().monsterChanged(monster);
        getEvents().playerChanged(getPlayer());
    }

    // BR-25: the monster becomes overpowered, so its hit on the next monsterTurn() loses the battle
    private void glitchMonster() {
        setGlitched(true);
        monster = new GlitchDecorator(monster);
        setPlayerTurn(false);
        afterEdit();
    }

    // ---- Hits ----

    // The monster's one hit on its turn (BR-8)
    private int monsterHit() {
        int damage = DamageCalculator.monsterDamage(monster);
        getPlayer().takeDamage(damage);
        getEvents().message("The " + monster.getSpecies() + " strikes you for " + damage + " damage!");
        getEvents().playerChanged(getPlayer());
        checkEnd();
        return damage;
    }
}
