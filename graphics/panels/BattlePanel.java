package graphics.panels;

import entities.Entity;
import entities.Monster;
import entities.Player;
import graphics.assets.PlayerSprite;
import graphics.assets.Sprites;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import variants.Species;
import variants.Variant;

/*
Summary:
The arena. Shows the player and their HP on the left, and the monster with its name, element and HP on the right.
 */
public class BattlePanel extends BorderPane {
    private static final double SPRITE_SIZE = 0.55; // the sprites' height, as part of the arena's height

    private final Label playerLabel = new Label();
    private final ProgressBar playerHpBar = new ProgressBar();
    private final Label monsterLabel = new Label();
    private final ProgressBar monsterHpBar = new ProgressBar();
    private final PlayerSprite playerSprite = new PlayerSprite();
    private final ImageView monsterSprite = new ImageView();
    private final Button skipButton = new Button("SKIP BATTLE");

    public BattlePanel() {
        setStyle("-fx-border-color: #404040; -fx-border-width: 3;");
        setPadding(new Insets(10));
        setLeft(new VBox(5, playerLabel, playerHpBar));
        setRight(new VBox(5, monsterLabel, monsterHpBar));

        skipButton.setFocusTraversable(false); // so Space can't skip the battle by accident
        BorderPane.setAlignment(skipButton, Pos.TOP_CENTER);
        setCenter(skipButton);

        BorderPane fighters = new BorderPane();
        fighters.setPadding(new Insets(0, 150, 0, 150)); // keeps the fighters away from the edges
        fighters.setLeft(playerSprite);
        fighters.setRight(monsterSprite);
        setBottom(fighters);

        playerSprite.fitHeightProperty().bind(heightProperty().multiply(SPRITE_SIZE));
        monsterSprite.fitHeightProperty().bind(heightProperty().multiply(SPRITE_SIZE));
        monsterSprite.setPreserveRatio(true);
    }

    public void setOnSkip(Runnable action) {
        skipButton.setOnAction(e -> action.run());
    }

    // Call this again whenever HP or the monster's variant changes
    public void showFighters(Player player, Monster monster) {
        playerLabel.setText("Player\n" + hpText(player));
        playerHpBar.setProgress(hpPercent(player));
        playerSprite.hold(player.getEquippedWeapon());

        Variant variant = monster.getVariant();
        monsterLabel.setText(variant.getName() + " (" + monster.getElement() + ")\n" + hpText(monster));
        monsterHpBar.setProgress(hpPercent(monster));

        // The sprite folders are named after the species and variant, like Wolf/GaleWolf
        monsterSprite.setImage(Sprites.load("monsters/" + variant.getSpecies() + "/" + variant.getName() + "/idle2"));
        monsterSprite.setScaleX(variant.getSpecies() == Species.WOLF ? -1 : 1); // only the wolves' sprites face right
    }

    private String hpText(Entity entity) {
        return "HP: " + entity.getHealthPoints() + " / " + entity.getMaxHealthPoints();
    }

    // ProgressBar needs a number from 0.0 (empty) to 1.0 (full)
    private double hpPercent(Entity entity) {
        return (double) entity.getHealthPoints() / entity.getMaxHealthPoints();
    }
}
