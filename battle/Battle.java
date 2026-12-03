package battle;

import abilities.Ability;
import abilities.DamageDealtModifier;
import abilities.DamageTakenModifier;
import abilities.buffs.Counter;
import abilities.buffs.DoubleStrike;
import abilities.buffs.Guard;
import abilities.buffs.Reflect;
import abilities.debuffs.LifeGift;
import abilities.debuffs.LowAccuracy;
import abilities.debuffs.Recoil;
import abilities.debuffs.Slow;
import entities.Monster;
import entities.MonsterFactory;
import entities.Player;
import exceptions.HarmlessEditException;
import exceptions.InvalidEditException;
import exceptions.InvalidMonsterException;
import items.weapons.Weapon;
import variants.Element;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Battle {
    /*
    Summary:
    One fight between the player and one encounter's monster (battle-rules §1).
    The player goes first. On their turn they attack OR make one edit (1 Code Block),
    then the monster takes its turn. A win or a loss is checked after every hit (BR-5).

    The player's equipped weapon is taken when the battle starts and kept for the whole
    fight, retries included (BR-12): no switching weapons mid-fight.

    The abilities that react to attacks, turns and edits live here (battle-rules §4):
    the damage multipliers, Guard, DoubleStrike, LowAccuracy, Reflect, LifeGift, Recoil,
    Slow and Counter. The ones about losing or gaining HP live in Monster.

    Edits: a harmless mistake is refused for free, the first wrong edit only warns,
    and the second one glitches the monster and ends the battle (BR-23 to BR-25).
    The encounter's special rule (EncounterRule) is checked here too: E1's attack lock
    and E4's ground shake.

    It never prints anything. It tells its BattleListeners what happened (Observer),
    and attacks still return their damage. Every chance roll uses the one Random
    passed in, so the same seed always plays out the same way (BR-6).
     */
    private static final double WEAKNESS_MULTIPLIER = 2.0;
    private static final double RESIST_MULTIPLIER = 0.5;
    private static final int MIN_DAMAGE = 1;
    private static final int HITS_PER_TURN = 1;
    private static final String SHAKE_REASON = "A wrong Code Block slipped in";

    private final Player player;
    private final Encounter encounter;
    private final Random random;
    private final Weapon weapon;          // locked for the whole fight (BR-12)
    private final int startingCodeBlocks; // given back on a retry (BR-30)
    private final List<BattleListener> listeners = new ArrayList<>();
    private Monster monster;
    private BattleResult result = BattleResult.ONGOING;
    private boolean playerTurn = true;
    private boolean restNextTurn = false; // Slow: the monster attacked, so it rests on its next turn
    private boolean warned = false;       // BR-24: the battle's one warning is used up
    private boolean shaken = false;       // E4's GROUND_SHAKE has happened

    public Battle(Player player, Encounter encounter, Random random) {
        if (player == null || encounter == null || random == null) {
            throw new IllegalArgumentException("A battle needs a player, an encounter and a Random");
        }
        this.player = player;
        this.encounter = encounter;
        this.random = random;
        this.weapon = player.getEquippedWeapon();
        this.monster = encounter.createMonster();
        this.startingCodeBlocks = player.getCodeBlocks();
        player.setHealthPoints(player.getMaxHealthPoints()); // BR-1: the player starts at full HP
    }

    public void addListener(BattleListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("Listener can't be null");
        }
        listeners.add(listener);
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
        return encounter.getRule() != EncounterRule.FLOATING
                || !monster.getVariant().getName().equals(encounter.getVariantName());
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
        int damage = calculatePlayerDamage();
        monster.takeDamage(damage, random);
        playerTurn = false;
        tellMessage("You hit for " + damage);
        tellMonsterChanged();
        checkEnd();
        if (!isOver()) {
            reactToPlayerHit(damage);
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
        tellMonsterChanged();
        checkEnd();
        if (isOver()) {
            return 0;
        }
        if (restsThisTurn()) {
            tellMessage("It's resting");
            return 0;
        }
        int hits = monster.has(DoubleStrike.class) ? DoubleStrike.HITS : HITS_PER_TURN;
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
        monster = encounter.createMonster();
        player.setHealthPoints(player.getMaxHealthPoints());
        int refund = startingCodeBlocks - player.getCodeBlocks();
        if (refund > 0) {
            player.addCodeBlocks(refund);
        }
        result = BattleResult.ONGOING;
        playerTurn = true;
        restNextTurn = false;
        warned = false;
        shaken = false;
        tellMonsterChanged();
        tellPlayerChanged();
    }

    // ---- Edits ----

    // BR-22: one flow for every kind of edit. The change validates and applies itself
    // through Monster, which also recalculates max HP (BR-27).
    private EditResult edit(Runnable change) {
        checkTurn(true);
        if (player.getCodeBlocks() == 0) {
            throw new IllegalStateException("No Code Blocks left"); // BR-4
        }
        if (encounter.getRule() == EncounterRule.GROUND_SHAKE && !shaken) {
            shaken = true; // E4: the first edit attempt is cancelled, and the warning is used up
            tellMessage("The ground shakes!");
            return wrongEdit(SHAKE_REASON);
        }
        try {
            change.run();
        } catch (HarmlessEditException e) {
            tellMessage(e.getMessage());
            return EditResult.REFUSED; // BR-23: free, still the player's turn
        } catch (InvalidEditException | InvalidMonsterException e) {
            return wrongEdit(e.getMessage());
        }
        player.spendCodeBlock();
        playerTurn = false;
        tellMonsterChanged();
        tellPlayerChanged();
        if (monster.has(Counter.class)) { // checked after the edit: removing Counter stops it
            tellMessage("It bites back!");
            monsterHit();
        }
        return EditResult.APPLIED;
    }

    // BR-24: the first wrong edit only warns (free, not applied).
    // BR-25: the second glitches the monster to 999 HP and ATK, and it strikes once for 999.
    private EditResult wrongEdit(String reason) {
        if (!warned) {
            warned = true;
            for (BattleListener listener : listeners) {
                listener.onWarning(reason);
            }
            return EditResult.WARNED;
        }
        tellMessage(reason);
        monster.glitch();
        tellMonsterChanged();
        player.setHealthPoints(player.getHealthPoints() - monster.getAttackPoints());
        tellPlayerChanged();
        endBattle(BattleResult.GLITCHED);
        return EditResult.GLITCHED;
    }

    // ---- Damage and reactions ----

    // BR-9: weakness or resistance, the DamageTakenModifier abilities, then Guard's roll.
    // Rounded once, at the end.
    private int calculatePlayerDamage() {
        double damage = player.getAttackPoints() + weapon.getPower();
        if (weapon.hasElement()) { // the Dagger has no element: never strong or weak
            Element attack = weapon.getElement();
            if (monster.getElement().isWeakTo(attack)) {
                damage *= WEAKNESS_MULTIPLIER;
                tellMessage("It's super effective!");
            } else if (monster.getElement().resists(attack)) {
                damage *= RESIST_MULTIPLIER;
                tellMessage("It's not very effective...");
            }
        }
        for (Ability ability : monster.getAbilities()) {
            if (ability instanceof DamageTakenModifier modifier) {
                damage *= modifier.getDamageTakenMultiplier();
            }
        }
        if (monster.has(Guard.class) && random.nextDouble() < Guard.CHANCE) {
            damage *= Guard.DAMAGE_MULTIPLIER;
            tellMessage("Its Guard blocked half the damage");
        }
        return roundDamage(damage);
    }

    // BR-10: the monster's ATK times the DamageDealtModifier abilities
    private int calculateMonsterDamage() {
        double damage = monster.getAttackPoints();
        for (Ability ability : monster.getAbilities()) {
            if (ability instanceof DamageDealtModifier modifier) {
                damage *= modifier.getDamageMultiplier();
            }
        }
        return roundDamage(damage);
    }

    // Reflect and LifeGift, after a hit that didn't kill the monster (BR-5).
    // They add up into one HP change, so their order never matters (like BR-7).
    private void reactToPlayerHit(int damage) {
        int change = 0;
        if (monster.has(LifeGift.class)) {
            change += percentOf(LifeGift.HEAL_PERCENT, damage);
        }
        if (monster.has(Reflect.class)) {
            change -= percentOf(Reflect.DAMAGE_PERCENT, damage);
        }
        if (change != 0) {
            player.setHealthPoints(player.getHealthPoints() + change); // clamped to 0..max HP
            tellPlayerChanged();
            checkEnd();
        }
    }

    // Slow: after attacking, the monster rests on its next turn.
    // Called once per monster turn, right before it attacks. Counter doesn't count.
    private boolean restsThisTurn() {
        if (!monster.has(Slow.class)) {
            restNextTurn = false;
            return false;
        }
        if (restNextTurn) {
            restNextTurn = false;
            return true;
        }
        restNextTurn = true; // it attacks now, so it rests next time
        return false;
    }

    // One monster hit: the miss roll, the damage, then Recoil (BR-8).
    // Used for the turn's attacks and for Counter.
    private int monsterHit() {
        if (monster.has(LowAccuracy.class) && random.nextDouble() < LowAccuracy.MISS_CHANCE) {
            tellMessage("It missed!"); // a miss deals nothing and triggers no Recoil
            return 0;
        }
        int damage = calculateMonsterDamage();
        player.setHealthPoints(player.getHealthPoints() - damage);
        tellMessage("It hits for " + damage);
        tellPlayerChanged();
        checkEnd();
        if (!isOver() && monster.has(Recoil.class)) {
            monster.takeDamage(percentOf(Recoil.DAMAGE_PERCENT, damage), random);
            tellMonsterChanged();
            checkEnd();
        }
        return damage;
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
        for (BattleListener listener : listeners) {
            listener.onBattleEnded(ending);
        }
    }

    // ---- Telling the listeners ----

    private void tellMonsterChanged() {
        for (BattleListener listener : listeners) {
            listener.onMonsterChanged(monster);
        }
    }

    private void tellPlayerChanged() {
        for (BattleListener listener : listeners) {
            listener.onPlayerChanged(player);
        }
    }

    private void tellMessage(String text) {
        for (BattleListener listener : listeners) {
            listener.onMessage(text);
        }
    }

    // ---- Small helpers ----

    private static int roundDamage(double damage) {
        return Math.max(MIN_DAMAGE, (int) Math.round(damage));
    }

    // A share of a hit, for Reflect, LifeGift and Recoil: rounded, minimum 1
    private static int percentOf(double percent, int damage) {
        return Math.max(MIN_DAMAGE, (int) Math.round(percent * damage));
    }
}
