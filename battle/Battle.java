package battle;

import abilities.Ability;
import abilities.DamageDealtModifier;
import abilities.DamageTakenModifier;
import abilities.buffs.DoubleStrike;
import abilities.buffs.Guard;
import abilities.buffs.Reflect;
import abilities.debuffs.LifeGift;
import abilities.debuffs.LowAccuracy;
import abilities.debuffs.Recoil;
import abilities.debuffs.Slow;
import entities.Monster;
import entities.Player;
import items.weapons.Weapon;
import variants.Element;
import java.util.Random;

public class Battle {
    /*
    Summary:
    One fight between the player and one monster (battle-rules §1).
    The player goes first. Each round is one player action, then the monster's turn,
    and the battle checks for a win or a loss after every hit (BR-5).

    The abilities that react to attacks and turns live here (battle-rules §4):
    the damage multipliers, Guard, DoubleStrike, LowAccuracy, Reflect, LifeGift, Recoil and Slow.
    The ones about losing or gaining HP live in Monster.takeDamage and Monster.startTurn.
    Counter comes with edits (roadmap B4).

    It never prints anything: for now it returns the damage, later it tells a
    BattleListener (roadmap B4). Every chance roll uses the one Random passed in,
    so the same seed always plays out the same way (BR-6).
     */
    private static final double WEAKNESS_MULTIPLIER = 2.0;
    private static final double RESIST_MULTIPLIER = 0.5;
    private static final int MIN_DAMAGE = 1;
    private static final int HITS_PER_TURN = 1;

    private final Player player;
    private final Monster monster;
    private final Random random;
    private BattleResult result = BattleResult.ONGOING;
    private boolean playerTurn = true;
    private boolean restNextTurn = false; // Slow: the monster attacked, so it rests on its next turn

    public Battle(Player player, Monster monster, Random random) {
        if (player == null || monster == null || random == null) {
            throw new IllegalArgumentException("A battle needs a player, a monster and a Random");
        }
        this.player = player;
        this.monster = monster;
        this.random = random;
        player.setHealthPoints(player.getMaxHealthPoints()); // BR-1: the player starts at full HP
    }

    // The player's turn: hit the monster with a weapon. Returns the damage of the hit.
    public int playerAttack(Weapon weapon) {
        if (weapon == null) {
            throw new IllegalArgumentException("Weapon can't be null");
        }
        checkTurn(true);
        int damage = calculatePlayerDamage(weapon);
        monster.takeDamage(damage, random);
        playerTurn = false;
        checkEnd();
        if (!isOver()) {
            reactToPlayerHit(damage);
        }
        return damage;
    }

    // The monster's turn: start-of-turn effects (BR-7), then its hits (BR-8).
    // Returns the total damage dealt to the player. 0 means it rested (Slow),
    // missed (LowAccuracy), or died to Decay first. B4's listener will tell these apart.
    public int monsterTurn() {
        checkTurn(false);
        playerTurn = true;
        monster.startTurn(random);
        checkEnd();
        if (isOver() || restsThisTurn()) {
            return 0;
        }
        int hits = monster.has(DoubleStrike.class) ? DoubleStrike.HITS : HITS_PER_TURN;
        int total = 0;
        for (int hit = 0; hit < hits && !isOver(); hit++) {
            total += monsterHit();
        }
        return total;
    }

    public boolean isOver() {
        return result != BattleResult.ONGOING;
    }

    public BattleResult getResult() {
        return result;
    }

    // BR-9: weakness or resistance, the DamageTakenModifier abilities, then Guard's roll.
    // Rounded once, at the end.
    private int calculatePlayerDamage(Weapon weapon) {
        double damage = player.getAttackPoints() + weapon.getPower();
        if (weapon.hasElement()) { // the Dagger has no element: never strong or weak
            Element attack = weapon.getElement();
            if (monster.getElement().isWeakTo(attack)) {
                damage *= WEAKNESS_MULTIPLIER;
            } else if (monster.getElement().resists(attack)) {
                damage *= RESIST_MULTIPLIER;
            }
        }
        for (Ability ability : monster.getAbilities()) {
            if (ability instanceof DamageTakenModifier modifier) {
                damage *= modifier.getDamageTakenMultiplier();
            }
        }
        if (monster.has(Guard.class) && random.nextDouble() < Guard.CHANCE) {
            damage *= Guard.DAMAGE_MULTIPLIER;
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
            checkEnd();
        }
    }

    // Slow: after attacking, the monster rests on its next turn.
    // Called once per monster turn, right before it attacks.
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
    // Used for the turn's attacks, and later for Counter (roadmap B4).
    private int monsterHit() {
        if (monster.has(LowAccuracy.class) && random.nextDouble() < LowAccuracy.MISS_CHANCE) {
            return 0; // a miss deals nothing and triggers no Recoil
        }
        int damage = calculateMonsterDamage();
        player.setHealthPoints(player.getHealthPoints() - damage);
        checkEnd();
        if (!isOver() && monster.has(Recoil.class)) {
            monster.takeDamage(percentOf(Recoil.DAMAGE_PERCENT, damage), random);
            checkEnd();
        }
        return damage;
    }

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
        if (!monster.isAlive()) {
            result = BattleResult.VICTORY;
        } else if (!player.isAlive()) {
            result = BattleResult.DEFEAT;
        }
    }

    private static int roundDamage(double damage) {
        return Math.max(MIN_DAMAGE, (int) Math.round(damage));
    }

    // A share of a hit, for Reflect, LifeGift and Recoil: rounded, minimum 1
    private static int percentOf(double percent, int damage) {
        return Math.max(MIN_DAMAGE, (int) Math.round(percent * damage));
    }
}
