package graphics.windows;
import javax.swing.JFrame;

import graphics.screens.BattleScreen;

import java.awt.Dimension;

public class GameWindow {
    private JFrame gameFrame;
    public GameWindow(){
        createGameFrame();
    }
    private void createGameFrame(){
        gameFrame = new JFrame("Re:Drop");
        gameFrame.add(new BattleScreen());

        gameFrame.setMinimumSize(new Dimension(960, 540));
        gameFrame.setSize(1280, 720);
        gameFrame.setLocationRelativeTo(null);
        gameFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        gameFrame.setExtendedState(JFrame.MAXIMIZED_BOTH);

        gameFrame.setVisible(true);
    }
}
