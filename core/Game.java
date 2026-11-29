package core;
import entities.MonsterFactory;

import java.util.Scanner;
import entities.Entity;
import entities.Monster;
import entities.Player;
import exceptions.InvalidMonsterException;
import graphics.windows.GameWindow;


public class Game {
    private static Scanner scanner = new Scanner(System.in);
    
    public Game(){
        new GameWindow();
        Entity player = new Player();
        Monster monster01 = new MonsterFactory("fire","slime").getEntity();
        System.out.println("Created new player: ");
        player.repr();
        System.out.println("Created new Monster: ");
        monster01.repr();
        userEdit(monster01);
    }
    
    public static void userEdit(Monster monster) {

        while (true) {
            System.out.print("Change element: ");
            String userinput = scanner.nextLine().trim().toLowerCase();
            try {
                switch (monster.getVariant().species().toLowerCase()){
                    case "slime":
                        monster.setVariant(MonsterFactory.slimeVariant(userinput));
                        break;
                    case "wolf":
                        monster.setVariant(MonsterFactory.wolfVariant(userinput));
                        break;
                    case "ghoul":
                        monster.setVariant(MonsterFactory.ghoulVariant(userinput));
                        break;
                    case "golem":
                        monster.setVariant(MonsterFactory.golemVariant(userinput));
                        break;
                    default:
                        throw new InvalidMonsterException("Error");
                }
            } catch (InvalidMonsterException e) {
                System.out.println(e.getMessage());
                continue;
            }
            monster.repr();
        }
    }
}

