package battle;

import battle.combat.AbilityReactions;
import battle.combat.DamageCalculator;
import battle.edits.EditResult;
import battle.edits.EditRules;
import battle.encounters.Encounter;
import battle.events.BattleEvents;
import battle.events.BattleListener;
import battle.events.BattleResult;
import entities.Monster;
import entities.MonsterFactory;
import entities.Player;
import items.weapons.Weapon;
import variants.Effectiveness;
import java.util.Random;

public class Battle {
    /*
    Summary:
    One fight between the player and one encounter's monster (battle-rules §1).
    Its one job is the turn flow: whose turn it is, what happens in what order,
    and when the fight ends. The player goes first. On their turn they attack OR make
    one edit (1 Code Block), then the monster takes its turn. A win or a loss is checked
    after every hit (BR-5).

    The details are asked of the classes that own them, one folder per job:
    - combat/     DamageCalculator: how much damage a hit does (BR-9, BR-10)
                  AbilityReactions: what the monster's abilities do in a fight (battle-rules §4)
    - edits/      EditRules: whether an edit is applied, refused, warned or glitched (BR-20 to BR-25)
    - encounters/ Encounter: the scripted fight and its special rule (E1's attack lock)
    - events/     BattleEvents: telling the listeners what happened (Observer)

    Battle is the one class the rest of the game (the GUI, the console) should call.
    The helpers above are public only because they sit in sub-packages.

    The player's equipped weapon is taken when the battle starts and kept for the whole
    fight, retries included (BR-12): no switching weapons mid-fight.

    It never prints anything: the listeners hear what happened, and attacks still return
    their damage. Every chance roll uses the one Random passed in, so the same seed always
    plays out the same way (BR-6).
     */
    private final Player player;
    private final Encounter encounter;
    private final Random random;
    private final Weapon weapon;          // locked for the whole fight (BR-12)
    private final int startingCodeBlocks; // given back on a retry (BR-30)
    private final BattleEvents events = new BattleEvents();
    private Monster monster;              // these three are made again for each attempt
    private AbilityReactions reactions;
    private EditRules editRules;
    private BattleResult result = BattleResult.ONGOING;
    private boolean playerTurn = true;

    public Battle(Player player, Encounter encounter, Random random) {
        if (player == null || encounter == null || random == null) {
            throw new IllegalArgumentException("A battle needs a player, an encounter and a Random");
        }
        this.player = player;
        this.encounter = encounter;
        this.random = random;
        this.weapon = player.getEquippedWeapon();
        this.startingCodeBlocks = player.getCodeBlocks();
        startAttempt();
        player.setHealthPoints(player.getMaxHealthPoints()); // BR-1: the player starts at full HP
    }

    public void addListener(BattleListener listener) {
        events.add(listener);
    }

    // The weapon this fight uses: the one equipped when it started
    public Weapon getWeapon() {
        return weapon;
    }

    // The monster can change on a retry, so always ask the battle for it
    public Monster getMonster() {
        return monster;
    }

    // False while E1's monster is still floating (EncounterRule.FLOATING). The menu hides Attack then.
    public boolean canAttack() {
        return !encounter.isAttackLocked(monster);
    }

    public boolean isOver() {
        return result != BattleResult.ONGOING;
    }

    public BattleResult getResult() {
        return result;
    }

    // ---- The player's turn: attack ----

    // Hit the monster with the fight's weapon. Returns the damage of the hit.
    public int playerAttack() {
        checkTurn(true);
        if (!canAttack()) {
            throw new IllegalStateException("It's floating out of reach!");
        }
        Effectiveness effectiveness = DamageCalculator.effectiveness(weapon, monster);
        boolean guarded = reactions.guardBlocks();
        int damage = DamageCalculator.playerDamage(player, weapon, monster, effectiveness, guarded);
        tellEffectiveness(effectiveness);
        if (guarded) {
            events.message("Its Guard blocked half the damage");
        }
        monster.takeDamage(damage, random);
        playerTurn = false;
        events.message("You hit for " + damage);
        events.monsterChanged(monster);
        checkEnd();
        if (!isOver()) {
            afterPlayerHit(damage);
        }
        return damage;
    }

    // ---- The player's turn: edit (BR-20) ----

    public EditResult changeVariant(String name) {
        return edit(() -> monster.setVariant(MonsterFactory.variantByName(name)));
    }

    public EditResult addAbility(int slot, String name) {
        return edit(() -> monster.addAbility(slot, name));
    }

    public EditResult changeAbility(int slot, String name) {
        return edit(() -> monster.changeAbility(slot, name));
    }

    public EditResult removeAbility(int slot) {
        return edit(() -> monster.removeAbility(slot));
    }

    // ---- The monster's turn ----

    // Start-of-turn effects (BR-7), then its hits (BR-8).
    // Returns the total damage dealt to the player. 0 means it rested (Slow),
    // missed (LowAccuracy), or died to Decay first; the listeners hear which.
    public int monsterTurn() {
        checkTurn(false);
        playerTurn = true;
        monster.startTurn(random);
        events.monsterChanged(monster);
        checkEnd();
        if (isOver()) {
            return 0;
        }
        if (reactions.restsThisTurn()) {
            events.message("It's resting");
            return 0;
        }
        int hits = reactions.hitsThisTurn();
        int total = 0;
        for (int hit = 0; hit < hits && !isOver(); hit++) {
            total += monsterHit();
        }
        return total;
    }

    // ---- Retry (BR-30, BR-32) ----

    // Starts the same encounter again, at any time (also from the pause menu):
    // a fresh monster, full HP, the Code Blocks from the battle's start, and a new warning.
    // The weapon stays: after a loss you know the enemy, so no counter-picking (BR-12).
    public void retry() {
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

    // A fresh monster, with fresh reactions (Slow's memory) and edit rules
    // (the warning, the shake) to go with it. Used at the start and on every retry.
    private void startAttempt() {
        monster = encounter.createMonster();
        reactions = new AbilityReactions(monster, random);
        editRules = new EditRules(player, encounter.getRule(), events);
    }

    // ---- What an edit means for the fight ----

    // BR-22: one flow for every kind of edit. EditRules judges and applies it,
    // then the fight carries on from its answer.
    private EditResult edit(Runnable change) {
        checkTurn(true);
        EditResult outcome = editRules.attempt(change);
        switch (outcome) {
            case APPLIED -> afterEdit();
            case GLITCHED -> glitchedStrike();
            case REFUSED, WARNED -> { } // free: still the player's turn
        }
        return outcome;
    }

    // An applied edit uses the player's turn, and Counter bites back right away
    private void afterEdit() {
        playerTurn = false;
        events.monsterChanged(monster);
        events.playerChanged(player);
        if (reactions.countersEdit()) {
            events.message("It bites back!");
            monsterHit();
        }
    }

    // BR-25: the monster glitches to 999 HP and ATK, strikes once for 999, and the battle is lost
    private void glitchedStrike() {
        monster.glitch();
        events.monsterChanged(monster);
        player.setHealthPoints(player.getHealthPoints() - monster.getAttackPoints());
        events.playerChanged(player);
        endBattle(BattleResult.GLITCHED);
    }

    // ---- Hits ----

    // Reflect and LifeGift, after a player hit that didn't kill the monster (BR-5)
    private void afterPlayerHit(int damage) {
        int change = reactions.playerHpChangeAfterHit(damage);
        if (change != 0) {
            player.setHealthPoints(player.getHealthPoints() + change); // clamped to 0..max HP
            events.playerChanged(player);
            checkEnd();
        }
    }

    // One monster hit: the miss roll, the damage, then Recoil (BR-8).
    // Used for the turn's attacks and for Counter.
    private int monsterHit() {
        if (reactions.missesHit()) {
            events.message("It missed!"); // a miss deals nothing and triggers no Recoil
            return 0;
        }
        int damage = DamageCalculator.monsterDamage(monster);
        player.setHealthPoints(player.getHealthPoints() - damage);
        events.message("It hits for " + damage);
        events.playerChanged(player);
        checkEnd();
        int recoil = reactions.recoilDamage(damage); // 0 without Recoil
        if (recoil > 0 && !isOver()) {
            monster.takeDamage(recoil, random);
            events.monsterChanged(monster);
            checkEnd();
        }
        return damage;
    }

    private void tellEffectiveness(Effectiveness effectiveness) {
        switch (effectiveness) {
            case SUPER_EFFECTIVE -> events.message("It's super effective!");
            case NOT_VERY_EFFECTIVE -> events.message("It's not very effective...");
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
            endBattle(BattleResult.DEFEAT);
        }
    }

    private void endBattle(BattleResult ending) {
        result = ending;
        events.battleEnded(ending);
    }
}
