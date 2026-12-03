import battle.Battle;
import entities.MonsterFactory;
import entities.Player;
import items.weapons.Dagger;
import items.weapons.EarthHammer;
import items.weapons.Weapon;
import java.util.Random;

public class Check {
    /*
    Summary:
    A temporary console check for roadmap B1: a few fights with plain attacks.
    It becomes the console battle runner in roadmap B5.
     */
    private static final long SEED = 676767;

    public static void main(String[] args) {
        fight("BrineSlime", new Dagger());
        fight("TidalWolf", new EarthHammer());
        fight("GaleWolf", new EarthHammer());
        fight("GaleWolf", new Dagger());
    }

    private static void fight(String monsterName, Weapon weapon) {
        Player player = new Player();
        Battle battle = new Battle(player, MonsterFactory.createMonster(monsterName), new Random(SEED));
        System.out.println("=== " + weapon + " vs " + monsterName + " ===");
        while (!battle.isOver()) {
            System.out.println("You hit for " + battle.playerAttack(weapon));
            if (!battle.isOver()) {
                System.out.println("It hits for " + battle.monsterTurn());
            }
        }
        System.out.println(battle.getResult() + ", player HP " + player.getHealthPoints() + "\n");
    }
}
