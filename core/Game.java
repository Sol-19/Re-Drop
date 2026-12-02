package core;
import abilities.buffs.Reflect;
import entities.MonsterFactory;

import java.util.Scanner;
import entities.Entity;
import entities.Monster;
import entities.Player;
import exceptions.InvalidMonsterException;


public class Game {
    private static Scanner scanner = new Scanner(System.in);
    
    public Game(){
        Entity player = new Player();
        Monster monster01 = MonsterFactory.createMonster("MagmaSlime", new Reflect());
        System.out.println("Created new player: ");
        System.out.println(player);
        System.out.println("Created new Monster: ");
        System.out.println(monster01);
    }
    
    public static void userEdit(Monster monster) {

        while (true) {
            System.out.print("Change variant: ");
            String userinput = scanner.nextLine().trim();
            try {
                monster.setVariant(MonsterFactory.variantByName(userinput));
            } catch (InvalidMonsterException e) {
                System.out.println(e.getMessage());
                continue;
            }
            System.out.println(monster);
            break;
        }
    }
}

