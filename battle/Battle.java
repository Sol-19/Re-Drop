package battle;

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

    It never prints anything: for now it returns the damage, later it tells a
    BattleListener (roadmap B4). Every chance roll uses the one Random passed in,
    so the same seed always plays out the same way (BR-6).
     */
    private static final double WEAKNESS_MULTIPLIER = 2.0;
    private static final double RESIST_MULTIPLIER = 0.5;
    private static final int MIN_DAMAGE = 1;

    private final Player player;
    private final Monster monster;
    private final Random random;
    private BattleResult result = BattleResult.ONGOING;
    private boolean playerTurn = true;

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
        return damage;
    }

    // The monster's turn: start-of-turn effects (BR-7), then one hit.
    // Returns the damage dealt to the player, or 0 if Decay killed the monster first.
    public int monsterTurn() {
        checkTurn(false);
        playerTurn = true;
        monster.startTurn(random);
        checkEnd();
        if (isOver()) {
            return 0;
        }
        int damage = Math.max(MIN_DAMAGE, monster.getAttackPoints());
        player.setHealthPoints(player.getHealthPoints() - damage);
        checkEnd();
        return damage;
    }

    public boolean isOver() {
        return result != BattleResult.ONGOING;
    }

    public BattleResult getResult() {
        return result;
    }

    // BR-9, with elements only for now. B2 adds the ability multipliers here.
    // The Dagger has no element, so it's never strong or weak against anything.
    private int calculatePlayerDamage(Weapon weapon) {
        double damage = player.getAttackPoints() + weapon.getPower();
        if (weapon.hasElement()) {
            Element attack = weapon.getElement();
            if (monster.getElement().isWeakTo(attack)) {
                damage *= WEAKNESS_MULTIPLIER;
            } else if (monster.getElement().resists(attack)) {
                damage *= RESIST_MULTIPLIER;
            }
        }
        return Math.max(MIN_DAMAGE, (int) Math.round(damage)); // round once, at the end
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
}
