package controller;

import battle.encounters.Encounter;
import graphics.assets.Sprites;
import graphics.screens.FadePanel;
import java.nio.file.Path;
import javafx.scene.ImageCursor;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import sounds.Sounds;
import state.BattleState;
import state.ExplorationState;
import state.GameState;
import state.TitleState;

/*
Summary:
Controls which screen is showing. It keeps the current GameState, shows that
state's screen, and passes every key press to it. The screen fades to black between states.
 */
public class GameController {
    private static final int WIDTH = 1280;
    private static final int HEIGHT = 720;
    private static final String STYLE = Path.of("graphics/assets/style.css").toUri().toString();

    // Created once, so a screen keeps its contents when the player comes back to it
    private final GameState title = new TitleState();
    private final ExplorationState exploration = new ExplorationState();
    private final BattleState battle = new BattleState(this);

    private final Scene scene;
    private final FadePanel black = new FadePanel();
    private GameState current = title;
    private final StackPane root = new StackPane(current.getScreen(), black); // the current screen is always the first

    public GameController() {
        scene = new Scene(root, WIDTH, HEIGHT);
        scene.getStylesheets().add(STYLE);
        scene.setCursor(new ImageCursor(Sprites.loadUnscaled("cursor"))); // stays when the screen changes
        scene.setOnKeyPressed(e -> {
            if (!black.isFading()) {
                current.handleKey(e.getCode(), this);
            }
        });
        scene.setOnKeyReleased(e -> current.handleKeyRelease(e.getCode()));
        Sounds.playMusic("menu");
    }

    public Scene getScene() {
        return scene;
    }

    public void showExploration() {
        black.fade(() -> {
            exploration.showPlayer(); // the last battle may have changed it
            exploration.playSceneMusic();
            changeState(exploration);
        });
    }

    // whenBlack runs while nothing can be seen, for changes to the exploration the player shouldn't see yet
    public void showBattle(Encounter encounter, String background, Runnable whenBlack) {
        black.fade(() -> {
            whenBlack.run();
            battle.startFight(encounter, background);
            changeState(battle);
        });
    }

    private void changeState(GameState next) {
        current = next;
        root.getChildren().set(0, next.getScreen());
    }
}
