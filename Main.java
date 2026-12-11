import controller.GameController;
import graphics.assets.Sprites;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {
    /*
    Summary:
    This is the entry point of the game. It opens the window and hands it to the GameController.
     */
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        GameController game = new GameController();

        stage.setScene(game.getScene());
        stage.setMinWidth(960);
        stage.setMinHeight(540);
        stage.setTitle("Re:Drop");
        stage.getIcons().add(Sprites.loadUnscaled("icon"));
        stage.show();
        stage.setMaximized(true);
    }
}
