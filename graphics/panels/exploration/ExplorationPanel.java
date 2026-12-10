package graphics.panels.exploration;

import entities.MonsterFactory;
import entities.Player;
import graphics.assets.Background;
import graphics.assets.ChimeraSprite;
import graphics.assets.MonsterSprite;
import graphics.assets.PersonSprite;
import graphics.assets.PlayerSprite;
import graphics.assets.Projectile;
import graphics.assets.Sprites;
import graphics.assets.Wood;
import items.weapons.Weapon;
import java.util.Set;
import java.util.function.Consumer;
import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import story.StoryScene;

/*
Summary:
The side-view level. Anything without a sprite yet is a box with its name.
 */
public class ExplorationPanel extends StackPane {
    private static final double PLAYER_WIDTH = 0.035; // part of the screen's width
    private static final double PLAYER_HEIGHT = 0.2;  // part of the screen's height. Everything else is drawn to match her

    private static final double ELOWEN_GAP = 0.065;   // how far behind the player Elowen stands, as part of the screen's width

    private static final double SPRITE_PIXELS = 64;   // how many pixels tall the player's sprite is

    private static final String CHIMERA = "Chimera";
    private static final Set<String> MONSTERS = Set.of("AirSlime", "GaleWolf", "GraveGhoul", "StormGolem", CHIMERA); // the ones met here that have sprites
    private static final double MONSTER_WIDTH = 0.08; // part of the screen's width

    private static final double OMNIS_SIZE = 1.0 / 3;     // how big Omnis's pixels are next to the player's, so it's about her head's size
    private static final double BOOK_DOWN_PIXELS = 11;   // how many of the player's pixels tall the book lying in the dungeon is
    private static final double OMNIS_RIGHT = 14;         // from the player's center to Omnis's, in her sprite's pixels
    private static final double OMNIS_FOLLOW = 5;         // how quickly Omnis catches up with the player. Smaller trails further behind
    private static final double OMNIS_BOB = 1.5;          // how far Omnis floats up and down, in the player's sprite pixels
    private static final double OMNIS_BOB_TIME = 2;       // seconds for one float up and back down
    private static final double OMNIS_BOTTOM = 8;         // the row of her sprite where Omnis's bottom is, near the top of her head

    private final Pane world = new Pane();
    private final Background background = new Background();
    private final PlayerSprite player = new PlayerSprite();
    private final MonsterSprite singleMonster = new MonsterSprite();
    private final ChimeraSprite chimera = new ChimeraSprite(new Projectile());
    private MonsterSprite monster = singleMonster;
    private final PersonSprite elowen = new PersonSprite("elowen"); // traveling behind the player
    private final PersonSprite elowenAhead = new PersonSprite("elowen"); // when the player first meets her
    private final PersonSprite knight = new PersonSprite("knight");
    private boolean talking = false;
    private final ImageView omnis = new ImageView(Sprites.loadUnscaled("omnis/world"));
    private double omnisX;  // where Omnis is heading, next to the player
    private double omnisY;
    private double omnisFloorY; // where Omnis is without the floating, as it catches up
    private final AnimationTimer omnisFollow = new AnimationTimer() {
        private long lastFrame = 0;

        @Override
        public void handle(long now) {
            double seconds = lastFrame == 0 ? 0 : (now - lastFrame) / 1e9;
            lastFrame = now;
            double step = 1 - Math.exp(-OMNIS_FOLLOW * seconds); // the same speed whatever the frame rate
            omnis.setLayoutX(omnis.getLayoutX() + (omnisX - omnis.getLayoutX()) * step);
            omnisFloorY += (omnisY - omnisFloorY) * step;
            double pixel = player.getFitHeight() / SPRITE_PIXELS;
            double bob = Math.sin(now / 1e9 * 2 * Math.PI / OMNIS_BOB_TIME) * OMNIS_BOB * pixel;
            omnis.setLayoutY(omnisFloorY + bob);
        }
    };
    private final PlayerInfoPanel playerInfo = new PlayerInfoPanel();
    private final InventoryPanel inventory = new InventoryPanel();
    private final Label area = new Label();

    private StoryScene scene;
    private double playerX; // where the player's left side is drawn, as part of the screen's width
    private String aheadSprite = "";
    private double aheadX;

    public ExplorationPanel() {
        omnis.setSmooth(false);
        omnis.setPreserveRatio(true);
        elowen.setScaleX(-1); // looks the same way as the player
        getChildren().add(world);
        world.setOnMouseClicked(e -> inventory.setVisible(false)); // clicking outside the inventory closes it
        playerInfo.setOnInventory(this::toggleInventory);
        addBorderedBox(playerInfo, Pos.TOP_LEFT, 12);
        addBorderedBox(area, Pos.TOP_RIGHT, 12);

        inventory.setVisible(false);
        getChildren().add(inventory); // added last so it's in front of everything

        // Redraw when the window changes size
        widthProperty().addListener(e -> drawWorld());
        heightProperty().addListener(e -> drawWorld());
        omnisFollow.start();
    }

    public void setOnWeaponChosen(Consumer<Weapon> action) {
        inventory.setOnWeaponChosen(action);
    }

    // Opens the inventory, or closes it if it's open. Does nothing if it's turned off or the player doesn't have one yet
    public void toggleInventory() {
        if (playerInfo.canOpenInventory()) {
            inventory.setVisible(!inventory.isVisible());
        }
    }

    // Turning it off also closes it
    public void setInventoryEnabled(boolean enabled) {
        playerInfo.setInventoryEnabled(enabled);
        if (!enabled) {
            inventory.setVisible(false);
        }
    }

    public boolean isInventoryOpen() {
        return inventory.isVisible();
    }

    // Shows the player's HP, Code Blocks and weapons
    public void showPlayer(Player player) {
        playerInfo.showPlayer(player);
        this.player.showHealth(player);
        inventory.showWeapons(player);
    }

    public void showScene(StoryScene newScene) {
        scene = newScene;
        playerX = scene.startX();
        player.stand();
        player.faceRight();
        playerInfo.setVisible(scene.hasInventory());
        area.setText(scene.name());
        background.show(scene.background());
        drawWorld();
    }

    // Elowen only shows while there's dialogue
    public void setTalking(boolean talking) {
        this.talking = talking;
        elowen.setVisible(scene.hasElowen() && talking);
    }

    // Runs to x. A direction of -1 faces left and 1 faces right
    public void movePlayer(double x, int direction) {
        playerX = x;
        if (direction < 0) {
            player.faceLeft();
        } else {
            player.faceRight();
        }
        player.run(playerX);
        placePlayer();
    }

    public void stopPlayer() {
        player.stand();
    }

    public void getUp(Runnable onFinished) {
        setInventoryEnabled(false);
        player.getUp(() -> {
            setInventoryEnabled(true);
            onFinished.run();
        });
    }

    // Shows a monster, person or chest at x, and the player turns to it. "" shows nothing
    public void showAhead(String sprite, double x) {
        aheadSprite = sprite;
        aheadX = x;
        if (!sprite.isEmpty()) {
            facePoint(x);
        }
        if (MONSTERS.contains(sprite)) {
            showMonster(sprite, x);
        }
        drawWorld();
    }

    // The monster faces the player, even from behind her
    private void showMonster(String name, double x) {
        if (name.equals(CHIMERA)) {
            chimera.show(false);
            monster = chimera;
        } else {
            singleMonster.show(MonsterFactory.variantByName(name), false);
            monster = singleMonster;
        }
        if (x < playerX) {
            monster.faceRight();
        }
    }

    private void facePoint(double x) {
        if (x < playerX) {
            player.faceLeft();
        } else {
            player.faceRight();
        }
    }

    private void addBorderedBox(Region box, Pos position, double top) {
        box.setStyle(Wood.PANEL_STYLE + "-fx-padding: 4 10;");
        box.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE); // only as big as what's inside
        StackPane.setAlignment(box, position);
        StackPane.setMargin(box, new Insets(top, 12, 0, 12));
        getChildren().add(box);
    }

    private void drawWorld() {
        world.getChildren().clear();
        background.fill(getWidth(), getHeight());
        world.getChildren().add(background);
        scene.scenery().forEach(scenery -> addPicture(scenery.sprite(), scenery.x()));
        if (MONSTERS.contains(aheadSprite)) {
            addMonster();
        } else {
            addAheadBox();
        }

        addPicture(elowen, 0, elowen.getImage().getHeight()); // placePlayer() moves her behind the player
        setTalking(talking);

        // Added last so they're in front of everything
        omnis.setFitHeight(omnis.getImage().getHeight() * playerHeight() / SPRITE_PIXELS * OMNIS_SIZE);
        omnis.setVisible(scene.hasOmnis());
        world.getChildren().add(omnis);
        player.setFitHeight(playerHeight());
        world.getChildren().add(player);
        placePlayer();
        omnis.relocate(omnisX, omnisY); // a new scene starts with Omnis already in place
        omnisFloorY = omnisY;
    }

    private void addMonster() {
        monster.fitTo(playerHeight());
        double center = (aheadX + MONSTER_WIDTH / 2) * getWidth();
        double width = monster.getLayoutBounds().getWidth();
        monster.relocate(center - width / 2, (1 - Background.GROUND_HEIGHT) * getHeight() - monster.getFeetY());
        world.getChildren().add(monster);
    }

    private void addAheadBox() {
        switch (aheadSprite) {
            case "" -> { } // nothing ahead
            case "CHEST" -> addPicture("chest/closed", aheadX);
            case "OPEN_CHEST" -> addPicture("chest/open", aheadX);
            case "ELOWEN" -> addPicture(elowenAhead, aheadX, elowenAhead.getImage().getHeight());
            case "KNIGHT" -> addPicture(knight, aheadX, knight.getImage().getHeight());
            case "ENCYCLOPEDIA" -> addPicture("omnis/down", aheadX, BOOK_DOWN_PIXELS);
            default -> addSprite(aheadSprite, aheadX, 0.05, 0.16); // a person or another monster
        }
    }

    private double playerHeight() {
        return PLAYER_HEIGHT * getHeight();
    }

    // Moves the player, with Omnis and Elowen, without redrawing the rest of the world
    private void placePlayer() {
        double size = player.getFitHeight();
        double center = (playerX + PLAYER_WIDTH / 2) * getWidth();
        player.relocate(center - size / 2, (1 - Background.GROUND_HEIGHT) * getHeight() - player.getFeetY());
        double omnisWidth = omnis.getLayoutBounds().getWidth();
        double pixel = size / SPRITE_PIXELS;
        double omnisBottom = player.getLayoutY() + OMNIS_BOTTOM * pixel;
        omnisX = center + OMNIS_RIGHT * pixel - omnisWidth / 2;
        omnisY = omnisBottom - omnis.getFitHeight();
        elowen.setLayoutX(center - ELOWEN_GAP * getWidth() - elowen.getLayoutBounds().getWidth() / 2);
    }

    // A picture standing on the ground, with its pixels as big as the player's
    private void addPicture(String sprite, double x) {
        addPicture(sprite, x, Sprites.loadUnscaled(sprite).getHeight());
    }

    // A picture standing on the ground, drawn as tall as this many of the player's pixels
    private void addPicture(String sprite, double x, double pixels) {
        ImageView picture = new ImageView(Sprites.loadUnscaled(sprite));
        picture.setSmooth(false);
        picture.setPreserveRatio(true);
        addPicture(picture, x, pixels);
    }

    private void addPicture(ImageView picture, double x, double pixels) {
        picture.setFitHeight(pixels * playerHeight() / SPRITE_PIXELS);
        picture.relocate(x * getWidth(), (1 - Background.GROUND_HEIGHT) * getHeight() - picture.getFitHeight());
        world.getChildren().add(picture);
    }

    // A box standing on the ground
    private void addSprite(String name, double x, double width, double height) {
        addBox(name, x, 1 - Background.GROUND_HEIGHT - height, width, height);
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
