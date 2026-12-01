import core.Game;
import graphics.screens.BattleScreen;
import graphics.screens.ExplorationScreen;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class Main extends Application{
    /*
    Summary:
    This is the entry point of the game. It controls to create a new game
     */
    Pane battleScreen = new BattleScreen(); 
    Pane explorationScreen = new ExplorationScreen();
    boolean battle = false;

    public static void main (String args[]){
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        new Game();
        Pane root = (battle?battleScreen:explorationScreen);
        Scene scene = new Scene(root, 1280, 720);

        // Temporary: Enter toggles between battle and exploration
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                battle = !battle;
                scene.setRoot(battle ? battleScreen : explorationScreen);
            }
        });

        stage.setScene(scene);
        stage.setMinWidth(960); 
        stage.setMinHeight(540);
        stage.setTitle("Re:Drop");
        stage.show();
        stage.setMaximized(true);
    }
}
