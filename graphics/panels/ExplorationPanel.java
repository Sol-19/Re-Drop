package graphics.panels;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;
import story.StoryScene;

/*
Summary:
The side-view level. Everything except the MC is a placeholder until the sprites are ready.
 */
public class ExplorationPanel extends StackPane {
    private static final double GROUND_HEIGHT = 0.18; // part of the screen's height
    private static final double PLAYER_WIDTH = 0.035; // part of the screen's width

    private static final double PLAYER_SIZE = 0.2;    // the sprite's height, as part of the screen's height
    private static final double FEET = 60.0 / 64;     // the sprite is 64 pixels tall and the feet end at pixel 60
    private static final double STRIDE = 0.04;        // how far the MC runs before the next running sprite

    private static final double LYING_DROP = 20.0 / 64; // moves the lying sprite down 20 pixels, so her body is on the ground

    private static final Image LYING = loadSprite("defeat");
    private static final Image HURT = loadSprite("hit");
    private static final Image IDLE = loadSprite("idle");
    private static final Image[] RUN = {loadSprite("run1"), loadSprite("run2")};

    private final Pane world = new Pane();
    private final ImageView player = new ImageView(IDLE);
    private Label omnis;
    private final Label area = new Label();
    private final Label background = new Label();

    private StoryScene scene;
    private double playerX; // the MC's left side, as part of the screen's width
    private String aheadSprite = "";
    private double aheadX;

    public ExplorationPanel() {
        player.setPreserveRatio(true);

        getChildren().add(world);
        addLabel(new Label("HP    Code Blocks    Weapons"), Pos.TOP_LEFT, 12);
        addLabel(area, Pos.TOP_RIGHT, 12);
        addLabel(background, Pos.TOP_CENTER, 50);

        // Redraw when the window changes size
        widthProperty().addListener(e -> drawWorld());
        heightProperty().addListener(e -> drawWorld());
    }

    public void showScene(StoryScene newScene) {
        scene = newScene;
        playerX = scene.startX();
        player.setImage(IDLE);
        player.setScaleX(-1); // the sprites face left, so this flips the MC to the right
        area.setText(scene.name());
        background.setText(scene.background());
        drawWorld();
    }

    // A negative distance runs left. Stops at the edges of the screen
    public void movePlayer(double distance) {
        playerX = Math.clamp(playerX + distance, 0, 1 - PLAYER_WIDTH);
        player.setScaleX(distance < 0 ? 1 : -1);
        player.setImage(RUN[(int) (playerX / STRIDE) % RUN.length]); // switches sprites as the MC moves
        placePlayer();
    }

    public void stopPlayer() {
        player.setImage(IDLE);
    }

    // The MC lies on the ground for a moment, then gets up. Runs onFinished once she's standing
    public void getUp(Runnable onFinished) {
        player.setImage(LYING);
        player.setTranslateY(player.getFitHeight() * LYING_DROP);

        Timeline gettingUp = new Timeline(
            new KeyFrame(Duration.seconds(2), e -> {
                player.setImage(HURT);
                player.setTranslateY(0);
            }),
            new KeyFrame(Duration.seconds(2.7), e -> {
                player.setImage(IDLE);
                onFinished.run();
            })
        );
        gettingUp.play();
    }

    public double getPlayerX() {
        return playerX;
    }

    // Shows a monster or chest a little past x, so the MC stops in front of it. "" shows nothing
    public void showAhead(String sprite, double x) {
        aheadSprite = sprite;
        aheadX = x + 0.1;
        drawWorld();
    }

    private void addLabel(Label label, Pos position, double top) {
        label.setStyle("-fx-border-color: #808080; -fx-padding: 4 10; -fx-font-size: 14;");
        StackPane.setAlignment(label, position);
        StackPane.setMargin(label, new Insets(top, 12, 0, 12));
        getChildren().add(label);
    }

    private void drawWorld() {
        world.getChildren().clear();
        addBox("GROUND", 0, 1 - GROUND_HEIGHT, 1, GROUND_HEIGHT);
        addSprite(scene.exit(), 0.92, 0.045, 0.25);
        switch (aheadSprite) {
            case "AIR SLIME" -> addBox(aheadSprite, aheadX, 0.58, 0.06, 0.08); // floats out of reach
            case "GREAT WOLF" -> addSprite(aheadSprite, aheadX, 0.11, 0.13);
            case "CHEST" -> addSprite(aheadSprite, aheadX, 0.045, 0.055);
            case "ENCYCLOPEDIA" -> addSprite(aheadSprite, aheadX, 0.07, 0.04);
            default -> { }
        }

        // Added last so they're in front of everything
        omnis = addBox("OMNIS", 0, 0, 0.035, 0.05);
        omnis.setVisible(scene.hasOmnis());
        player.setFitHeight(PLAYER_SIZE * getHeight());
        world.getChildren().add(player);
        placePlayer();
    }

    // Moves the MC, and Omnis with them, without redrawing the rest of the world
    private void placePlayer() {
        double size = player.getFitHeight();
        double center = (playerX + PLAYER_WIDTH / 2) * getWidth();
        player.relocate(center - size / 2, (1 - GROUND_HEIGHT) * getHeight() - size * FEET);
        omnis.relocate((playerX + 0.055) * getWidth(), 0.62 * getHeight());
    }

    // Loads the sprite 8 times bigger without smoothing (the last false), so the pixel art stays sharp
    private static Image loadSprite(String name) {
        return new Image("file:graphics/assets/mc/" + name + ".png", 64 * 8, 64 * 8, true, false);
    }

    // A box standing on the ground
    private void addSprite(String name, double x, double width, double height) {
        addBox(name, x, 1 - GROUND_HEIGHT - height, width, height);
    }

    // Positions and sizes are parts of the screen, so 0.5 is half of it
    private Label addBox(String name, double x, double y, double width, double height) {
        Label box = new Label(name);
        box.setStyle("-fx-background-color: #e4e4e4; -fx-border-color: #404040; -fx-font-size: 11;");
        box.setAlignment(Pos.CENTER);
        box.setPrefSize(width * getWidth(), height * getHeight());
        box.relocate(x * getWidth(), y * getHeight());
        world.getChildren().add(box);
        return box;
    }
}
