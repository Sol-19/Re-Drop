package graphics.panels.battle;

import entities.ChimeraPart;
import entities.Monster;
import entities.Player;
import graphics.assets.ChimeraSprite;
import graphics.assets.HealthBar;
import graphics.assets.MonsterSprite;
import graphics.assets.PlayerSprite;
import graphics.assets.Projectile;
import items.weapons.Weapon;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import variants.Element;
import variants.Variant;

/*
Summary:
The arena. Shows the player and their HP on the left, and the monster with its name, element and HP on the right.
Messages pop up at the top and fade away.
 */
public class BattlePanel extends BorderPane {
    private static final double SPRITE_SIZE = 0.55; // the sprites' height, as part of the arena's height
    private static final double OVERLAP = 0.35;     // how far an attacker goes into the other fighter, as part of the sprites' height
    private static final Duration MESSAGE_TIME = Duration.seconds(2.5); // before it fades

    private final HealthBar playerHealth = new HealthBar();
    private final Label monsterName = new Label();
    private final HealthBar monsterHealth = new HealthBar();
    private final PlayerSprite playerSprite = new PlayerSprite();
    private final Projectile projectile = new Projectile();
    private final MonsterSprite singleMonsterSprite = new MonsterSprite();
    private final ChimeraSprite chimeraSprite = new ChimeraSprite(projectile);
    private MonsterSprite monsterSprite = singleMonsterSprite;
    private final BorderPane fighters = new BorderPane();
    private final Button skipButton = new Button("SKIP BATTLE");
    private final Label message = new Label();
    private final FadeTransition messageFade = new FadeTransition(Duration.seconds(0.5), message);

    public BattlePanel() {
        setStyle("-fx-border-color: #404040; -fx-border-width: 3;");
        setPadding(new Insets(10));
        setLeft(new VBox(new Label("Player"), playerHealth));
        setRight(new VBox(monsterName, monsterHealth));

        skipButton.setFocusTraversable(false); // so Space can't skip the battle by accident
        message.setStyle("-fx-background-color: #303030; -fx-text-fill: white; -fx-padding: 6 16;");
        message.setMinHeight(Region.USE_PREF_SIZE); // always shows every line
        message.setOpacity(0); // hidden until there's a message
        messageFade.setDelay(MESSAGE_TIME);
        messageFade.setToValue(0);

        fighters.setPadding(new Insets(0, 150, 0, 150)); // keeps the fighters away from the edges
        fighters.setRight(monsterSprite);
        fighters.setLeft(playerSprite); // added last so she's in front when she attacks
        fighters.getChildren().add(projectile);
        setBottom(fighters);

        VBox top = new VBox(8, skipButton, message);
        top.setAlignment(Pos.TOP_CENTER);
        setCenter(top);  // added last so the messages are in front of the fighters
        setMinHeight(0); // so a long message never makes the arena taller

        playerSprite.fitHeightProperty().bind(heightProperty().multiply(SPRITE_SIZE));
        singleMonsterSprite.fitHeightProperty().bind(heightProperty().multiply(SPRITE_SIZE));
        chimeraSprite.fitHeightProperty().bind(heightProperty().multiply(SPRITE_SIZE));
    }

    // The Chimera is drawn as one beast; every other fight shows its monster
    public void useChimeraSprite(boolean chimera) {
        monsterSprite = chimera ? chimeraSprite : singleMonsterSprite;
        fighters.setRight(monsterSprite);
    }

    public void showChimeraPart(ChimeraPart part, Element element) {
        chimeraSprite.showPart(part, element);
    }

    public void setOnSkip(Runnable action) {
        skipButton.setOnAction(e -> action.run());
    }

    public void setOnMonsterNameClicked(Runnable action) {
        monsterName.setOnMouseClicked(e -> action.run());
    }

    public void setMonsterNameClickable(boolean clickable) {
        monsterName.setCursor(clickable ? Cursor.HAND : Cursor.DEFAULT);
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
        playerSprite.hold(player.getEquippedWeapon());

        Variant variant = monster.getVariant();
        monsterName.setText(variant.getName() + " (" + monster.getElement() + ")");
        monsterHealth.show(monster);
        monsterSprite.show(variant, monster.isGlitched());
    }

    // The player attacks the monster. Runs onHit when the weapon lands and onFinished once she's back
    public void playAttack(Weapon weapon, Runnable onHit, Runnable onFinished) {
        playerSprite.attack(weapon, attackDistance(), () -> {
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
