import console.ConsoleGame;
import java.util.Random;
import java.util.Scanner;

public class Check {
    /*
    Summary:
    Starts the console version of the game (roadmap B5): E1 to E4 in the terminal.
    The JavaFX game starts from Main.
     */
    public static void main(String[] args) {
        new ConsoleGame(new Scanner(System.in), new Random()).play();
    }
}
