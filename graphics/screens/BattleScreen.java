package graphics.screens;

import javax.swing.JPanel;

import graphics.panels.BattlePanel;

public class BattleScreen extends JPanel {
    private final BattlePanel battlePanel = new BattlePanel();

    public BattleScreen() {
        setLayout(null);
        add(battlePanel);
    }

    @Override
    public void doLayout() {
        battlePanel.setBounds(0, 0, getWidth(), getHeight() / 2);
    }
}
