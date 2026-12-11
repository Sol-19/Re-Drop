import console.ConsoleGame;
import java.util.Scanner;

public class Check {
    /*
    Summary:
    Starts the console version of the game: the first four fights in the terminal.
    The JavaFX game starts from Main.
     */
    public static void main(String[] args) {
        new ConsoleGame(new Scanner(System.in)).play();
    }
}
