import battle.Battle;
import battle.BattleListener;
import battle.BattleResult;
import battle.Encounter;
import entities.Player;
import items.weapons.Dagger;
import items.weapons.EarthHammer;
import items.weapons.Weapon;
import java.util.Random;

public class Check {
    /*
    Summary:
    A temporary console check for roadmap B1 to B4: a few fights, printed through a
    BattleListener. It becomes the console battle runner in roadmap B5.
     */
    private static final Random RANDOM = new Random(676767); // one shared Random for every fight (BR-6)

    public static void main(String[] args) {
        attackOnly(new Encounter("BrineSlime"), new Dagger());
        attackOnly(new Encounter("TidalWolf"), new EarthHammer());
        attackOnly(new Encounter("GaleWolf"), new EarthHammer());
        scriptedWolf();
    }

    // Plain attacks with one weapon until the fight ends
    private static void attackOnly(Encounter encounter, Weapon weapon) {
        Player player = new Player();
        Battle battle = start(player, encounter, weapon + " only");
        attackUntilOver(battle, weapon);
    }

    // E2 the scripted way: turn the Gale Wolf into a Tidal Wolf, then use the Hammer.
    // A wrong edit in between shows the free warning (BR-24).
    private static void scriptedWolf() {
        Player player = new Player();
        player.addCodeBlocks(3);
        Battle battle = start(player, new Encounter("GaleWolf", "Guard", "Empower", "Counter"), "E2 scripted");
        System.out.println("> changeVariant(\"TidalWolf\")");
        System.out.println("  = " + battle.changeVariant("TidalWolf"));
        battle.monsterTurn();
        System.out.println("> changeAbility(1, \"Flyable\")");
        System.out.println("  = " + battle.changeAbility(1, "Flyable"));
        attackUntilOver(battle, new EarthHammer());
    }

    private static void attackUntilOver(Battle battle, Weapon weapon) {
        while (!battle.isOver()) {
            battle.playerAttack(weapon);
            if (!battle.isOver()) {
                battle.monsterTurn();
            }
        }
    }

    private static Battle start(Player player, Encounter encounter, String title) {
        Battle battle = new Battle(player, encounter, RANDOM);
        System.out.println("=== " + title + " vs " + battle.getMonster().getVariant().getName() + " ===");
        battle.addListener(new BattleListener() {
            @Override
            public void onMessage(String text) {
                System.out.println(text);
            }

            @Override
            public void onWarning(String reason) {
                System.out.println("Omnis: W-W-Warning! " + reason);
            }

            @Override
            public void onBattleEnded(BattleResult result) {
                System.out.println(result + ", player HP " + player.getHealthPoints()
                        + ", Code Blocks " + player.getCodeBlocks() + "\n");
            }
        });
        return battle;
    }
}
