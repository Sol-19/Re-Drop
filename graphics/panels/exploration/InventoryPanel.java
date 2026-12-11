package graphics.panels.exploration;

import entities.Player;
import graphics.assets.Fonts;
import graphics.assets.PlayerSprite;
import graphics.assets.Wood;
import items.weapons.Weapon;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/*
Summary:
The player's weapons, each shown as the player holding it. Clicking one equips it for the next battle.
 */
public class InventoryPanel extends VBox {
    private static final int PICTURE_HEIGHT = 120;

    private final HBox weapons = new HBox(10);
    private Consumer<Weapon> onWeaponChosen;

    public InventoryPanel() {
        this("I or Esc: close");
    }

    // The hint is the line under the weapons
    public InventoryPanel(String hint) {
        setStyle(Wood.PANEL_STYLE);
        setSpacing(10);
        setPadding(new Insets(12));
        setAlignment(Pos.CENTER);
        weapons.setAlignment(Pos.CENTER); // with one or two weapons, the row is narrower than the panel
        setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE); // only as big as what's inside
        Label title = new Label("Inventory");
        title.setStyle(Fonts.HEADING_STYLE);
        getChildren().addAll(title, weapons, new Label(hint));
    }

    // The action gets the weapon the player clicked
    public void setOnWeaponChosen(Consumer<Weapon> action) {
        onWeaponChosen = action;
    }

    // The equipped weapon is highlighted
    public void showWeapons(Player player) {
        weapons.getChildren().clear();
        for (Weapon weapon : player.getWeapons()) {
            PlayerSprite picture = new PlayerSprite();
            picture.hold(weapon);
            picture.setFitHeight(PICTURE_HEIGHT);

            ToggleButton button = new ToggleButton(weapon.toString(), picture);
            Wood.styleButton(button);
            button.setContentDisplay(ContentDisplay.TOP); // the picture goes above the name
            button.setSelected(weapon == player.getEquippedWeapon());
            button.setFocusTraversable(false); // the keyboard is for walking and dialogue
            button.setOnAction(e -> onWeaponChosen.accept(weapon));
            weapons.getChildren().add(button);
        }
    }
}
