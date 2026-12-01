package graphics.panels;

import java.awt.Color;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.border.TitledBorder;

public class BattlePanel extends JPanel{
    private TitledBorder battleBorder;
    public BattlePanel(){
        createBattleBorder();
        setBorder(battleBorder);
    }
    private void createBattleBorder(){
        battleBorder = BorderFactory.createTitledBorder("Battle");
        battleBorder.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 3)); 
    }
}
