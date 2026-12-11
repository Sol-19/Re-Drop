package graphics.panels.battle;

import entities.ChimeraPart;
import entities.Monster;
import entities.Player;
import graphics.assets.Background;
import graphics.assets.ChimeraSprite;
import graphics.assets.HealthBar;
import graphics.assets.MonsterSprite;
import graphics.assets.PlayerSprite;
import graphics.assets.Projectile;
import graphics.assets.Sprites;
import graphics.assets.Wood;
import items.weapons.Weapon;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.PauseTransition;
import javafx.animation.RotateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import variants.Element;
import variants.Variant;

/*
Summary:
The arena. Shows the player and their HP on the left, and the monster with its name, element and HP on the right.
Messages pop up at the top and fade away.
In the Chimera fight, a spinning arrows icon after the name shows that the targeted part can be changed.
 */
public class BattlePanel extends StackPane {
    private static final double SPRITE_SIZE = 0.55; // the player's sprite's height, as part of the arena's height
    private static final double SIDE_GAP = 150;     // keeps the fighters away from the edges
    private static final double OVERLAP = 0.35;     // how far an attacker goes into the other fighter, as part of the player's height
    private static final Insets INFO_PADDING = new Insets(6, 12, 10, 12);
    private static final Duration MESSAGE_TIME = Duration.seconds(2.5); // before it fades
    private static final int HEALTH_BAR_SCALE = 3;
    private static final int SWITCH_SCALE = 2; // the switch icon's pixels, as big as the element symbol's
    private static final double NAME_GAP = 6; // between the name and the switch icon
    private static final Duration SWITCH_SPIN_TIME = Duration.seconds(4); // one full turn
    private static final Duration SWITCH_CLICK_TIME = Duration.seconds(0.4); // how long it spins fast after a click
    private static final double SWITCH_CLICK_RATE = 6; // how many times faster it spins then
    private static final String SWITCH_TIP = "Click to change the targeted part";
    private static final boolean DEV_MODE = Boolean.getBoolean("redrop.dev"); // started with -Dredrop.dev=true

    private final HealthBar playerHealth = new HealthBar(HEALTH_BAR_SCALE);
    private final Label monsterName = new Label();
    private final ImageView elementSymbol = new ImageView();
    private final ImageView targetSwitch = new ImageView(Sprites.loadUnscaled("ui/switch-target"));
    private final RotateTransition switchSpin = new RotateTransition(SWITCH_SPIN_TIME, targetSwitch);
    private final PauseTransition switchSlowDown = new PauseTransition(SWITCH_CLICK_TIME);
    private final HealthBar monsterHealth = new HealthBar(HEALTH_BAR_SCALE);
    private final PlayerSprite playerSprite = new PlayerSprite();
    private final Projectile projectile = new Projectile();
    private final MonsterSprite singleMonsterSprite = new MonsterSprite();
    private final ChimeraSprite chimeraSprite = new ChimeraSprite(projectile);
    private MonsterSprite monsterSprite = singleMonsterSprite;
    private final Pane arena = new Pane();
    private final Background background = new Background();
    private final Button skipButton = new Button("SKIP BATTLE");
    private final Label message = new Label();
    private final FadeTransition messageFade = new FadeTransition(Duration.seconds(0.5), message);

    public BattlePanel() {
        setStyle("-fx-border-color: #404040; -fx-border-width: 3;");
        setMinHeight(0); // so a long message never makes the arena taller

        Wood.styleButton(skipButton);
        skipButton.setFocusTraversable(false); // so Space can't skip the battle by accident
        skipButton.setVisible(DEV_MODE); // only for testing
        skipButton.setManaged(DEV_MODE); // no empty gap when it's hidden
        message.setStyle("-fx-background-color: #303030; -fx-text-fill: white; -fx-padding: 6 16;");
        message.setMinHeight(Region.USE_PREF_SIZE); // always shows every line
        message.setOpacity(0); // hidden until there's a message
        messageFade.setDelay(MESSAGE_TIME);
        messageFade.setToValue(0);

        monsterName.setGraphic(elementSymbol);
        monsterName.setContentDisplay(ContentDisplay.RIGHT); // the symbol goes after the name
        setUpTargetSwitch();
        HBox nameRow = new HBox(NAME_GAP, monsterName, targetSwitch);
        nameRow.setAlignment(Pos.CENTER_LEFT);

        VBox top = new VBox(8, skipButton, message);
        top.setAlignment(Pos.TOP_CENTER);
        BorderPane info = new BorderPane(top);
        info.setPadding(new Insets(10));
        info.setLeft(infoBox(new Label("Player"), playerHealth));
        info.setRight(infoBox(nameRow, monsterHealth));

        // Hides the parts of the background that are outside the arena
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(arena.widthProperty());
        clip.heightProperty().bind(arena.heightProperty());
        arena.setClip(clip);

        useChimeraSprite(false);
        getChildren().addAll(arena, info); // the info is added last so it's in front of the fighters

        // Redraw when the window changes size
        arena.widthProperty().addListener(e -> drawArena());
        arena.heightProperty().addListener(e -> drawArena());
    }

    // The arrows after the Chimera's name: they spin slowly so they're noticed, and fast for a moment when clicked
    private void setUpTargetSwitch() {
        targetSwitch.setFitHeight(targetSwitch.getImage().getHeight() * SWITCH_SCALE);
        targetSwitch.setPreserveRatio(true);
        targetSwitch.setSmooth(false); // keeps the pixel art sharp
        targetSwitch.setCursor(Cursor.HAND);
        Tooltip tip = new Tooltip(SWITCH_TIP);
        tip.setShowDelay(Duration.millis(200));
        Tooltip.install(targetSwitch, tip);

        switchSpin.setByAngle(360);
        switchSpin.setInterpolator(Interpolator.LINEAR); // the same speed all the way round
        switchSpin.setCycleCount(Animation.INDEFINITE);
        switchSlowDown.setOnFinished(e -> switchSpin.setRate(1));
        showTargetSwitch(false);
    }

    private void showTargetSwitch(boolean shown) {
        targetSwitch.setVisible(shown);
        targetSwitch.setManaged(shown); // takes no space when hidden
        if (shown) {
            switchSpin.play();
        } else {
            switchSpin.stop();
        }
    }

    // The Chimera is drawn as one beast; every other fight shows its monster
    public void useChimeraSprite(boolean chimera) {
        monsterSprite = chimera ? chimeraSprite : singleMonsterSprite;
        arena.getChildren().setAll(background, monsterSprite, playerSprite, projectile); // the player is in front when she attacks
    }

    // A picture's name in graphics/assets/backgrounds
    public void showBackground(String name) {
        background.show(name);
        background.fill(arena.getWidth(), arena.getHeight());
    }

    private void drawArena() {
        background.fill(arena.getWidth(), arena.getHeight());
        placeFighters();
    }

    // Wood, so it's readable over the arena
    private VBox infoBox(Node... contents) {
        VBox box = new VBox(contents);
        box.setStyle(Wood.PANEL_STYLE);
        box.setPadding(INFO_PADDING);
        box.setMaxHeight(Region.USE_PREF_SIZE); // only as tall as what's inside
        return box;
    }

    // Both fighters stand on the same ground, whatever their size
    private void placeFighters() {
        double ground = (1 - Background.GROUND_HEIGHT) * arena.getHeight();
        double playerHeight = SPRITE_SIZE * arena.getHeight();

        playerSprite.setFitHeight(playerHeight);
        playerSprite.relocate(SIDE_GAP, ground - playerSprite.getFeetY());

        monsterSprite.fitTo(playerHeight);
        double monsterWidth = monsterSprite.getLayoutBounds().getWidth();
        monsterSprite.relocate(arena.getWidth() - SIDE_GAP - monsterWidth, ground - monsterSprite.getFeetY());
    }

    public void showChimeraPart(ChimeraPart part, Element element) {
        chimeraSprite.showPart(part, element);
    }

    public void setOnSkip(Runnable action) {
        skipButton.setOnAction(e -> action.run());
    }

    public void setOnMonsterNameClicked(Runnable action) {
        monsterName.setOnMouseClicked(e -> action.run());
        targetSwitch.setOnMouseClicked(e -> {
            action.run();
            switchSpin.setRate(SWITCH_CLICK_RATE);
            switchSlowDown.playFromStart();
        });
    }

    public void setMonsterNameClickable(boolean clickable) {
        monsterName.setCursor(clickable ? Cursor.HAND : null); // null uses the game's own cursor
        showTargetSwitch(clickable);
    }

    // An empty text hides it
    public void showMessage(String text) {
        messageFade.stop();
        message.setText(text);
        message.setOpacity(text.isEmpty() ? 0 : 1);
        if (!text.isEmpty()) {
            messageFade.playFromStart();
        }
    }

    // Call this again whenever HP or the monster's variant changes
    public void showFighters(Player player, Monster monster) {
        playerHealth.show(player);
        playerSprite.showHealth(player);
        playerSprite.hold(player.getEquippedWeapon());

        Variant variant = monster.getVariant();
        monsterName.setText(variant.getName());
        elementSymbol.setImage(Sprites.loadUnscaled("elements/" + monster.getElement().name().toLowerCase()));
        monsterHealth.show(monster);
        monsterSprite.show(variant, monster.isGlitched());
        placeFighters(); // the new monster may be a different size
    }

    // The player attacks the monster. Runs onHit when the weapon lands and onFinished once she's back
    public void playAttack(Weapon weapon, Runnable onHit, Runnable onFinished) {
        playerSprite.attack(weapon, attackDistance(), projectile, () -> {
            onHit.run();
            monsterSprite.hit();
        }, onFinished);
    }

    // The monster attacks the player. Runs onHit when it lands.
    // Runs onFinished once the monster is back, or once the player has fallen if she has no HP left
    public void playMonsterAttack(Player player, Element element, Runnable onHit, Runnable onFinished) {
        monsterSprite.attack(element, attackDistance(), () -> {
            onHit.run();
            playerSprite.hit(() -> recover(player));
        }, () -> {
            if (player.isAlive()) {
                onFinished.run();
            } else {
                playerSprite.die(onFinished);
            }
        });
    }

    // After a hit, the player stands again. With no HP left, she stays hurt until she falls
    private void recover(Player player) {
        if (player.isAlive()) {
            playerSprite.hold(player.getEquippedWeapon());
        }
    }

    // How far a fighter moves to reach the other one
    private double attackDistance() {
        double gap = monsterSprite.getFrontX() - playerSprite.getBoundsInParent().getMaxX();
        return gap + playerSprite.getFitHeight() * OVERLAP;
    }
}
