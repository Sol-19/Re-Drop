package graphics.panels;

import entities.Player;
import graphics.assets.Sprites;
import items.weapons.Weapon;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/*
Summary:
The player's weapons, each shown as the MC holding it. Clicking one equips it for the next battle.
 */
public class InventoryPanel extends VBox {
    private static final int PICTURE_HEIGHT = 120;

    private final HBox weapons = new HBox(10);
    private Consumer<Weapon> onWeaponChosen;

    public InventoryPanel() {
        setStyle("-fx-background-color: white; -fx-border-color: #404040; -fx-border-width: 3;");
        setSpacing(10);
        setPadding(new Insets(12));
        setAlignment(Pos.CENTER);
        setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE); // only as big as what's inside
        getChildren().addAll(new Label("INVENTORY"), weapons, new Label("I or Esc: close"));
    }

    // The action gets the weapon the player clicked
    public void setOnWeaponChosen(Consumer<Weapon> action) {
        onWeaponChosen = action;
    }

    // The equipped weapon is highlighted
    public void showWeapons(Player player) {
        weapons.getChildren().clear();
        for (Weapon weapon : player.getWeapons()) {
            ImageView picture = new ImageView(Sprites.load(spriteOf(weapon)));
            picture.setPreserveRatio(true);
            picture.setFitHeight(PICTURE_HEIGHT);

            ToggleButton button = new ToggleButton(weapon.toString(), picture);
            button.setContentDisplay(ContentDisplay.TOP); // the picture goes above the name
            button.setSelected(weapon == player.getEquippedWeapon());
            button.setFocusTraversable(false); // the keyboard is for walking and dialogue
            button.setOnAction(e -> onWeaponChosen.accept(weapon));
            weapons.getChildren().add(button);
        }
    }

    private String spriteOf(Weapon weapon) {
        return switch (weapon.getName()) {
            case "EarthHammer" -> "mc/hammer-idle";
            case "WaterBow" -> "mc/bow-idle";
            case "WindGauntlet" -> "mc/gauntlet-idle";
            default -> "mc/idle"; // there's no Dagger sprite yet
        };
    }
}
