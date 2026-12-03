package graphics.panels;

import entities.Entity;
import entities.Monster;
import entities.MonsterFactory;
import entities.Player;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

/*
Summary:
The arena. Shows the player's HP on the left and the monster's name, element and HP on the right.
 */
public class BattlePanel extends BorderPane {
    private final Label playerLabel = new Label();
    private final ProgressBar playerHpBar = new ProgressBar();
    private final Label monsterLabel = new Label();
    private final ProgressBar monsterHpBar = new ProgressBar();

    public BattlePanel() {
        setStyle("-fx-border-color: #404040; -fx-border-width: 3;");
        setPadding(new Insets(10));
        setLeft(new VBox(5, playerLabel, playerHpBar));
        setRight(new VBox(5, monsterLabel, monsterHpBar));

        // Temporary: sample fighters until Battle exists
        showFighters(new Player(), MonsterFactory.createMonster("GaleWolf"));
    }

    // Call this again whenever HP or the monster's variant changes
    public void showFighters(Player player, Monster monster) {
        playerLabel.setText("Player\n" + hpText(player));
        playerHpBar.setProgress(hpPercent(player));

        monsterLabel.setText(monster.getVariant().getName() + " (" + monster.getElement() + ")\n" + hpText(monster));
        monsterHpBar.setProgress(hpPercent(monster));
    }

    private String hpText(Entity entity) {
        return "HP: " + entity.getHealthPoints() + " / " + entity.getMaxHealthPoints();
    }

    // ProgressBar needs a number from 0.0 (empty) to 1.0 (full)
    private double hpPercent(Entity entity) {
        return (double) entity.getHealthPoints() / entity.getMaxHealthPoints();
    }
}
