package graphics.windows;
import javax.swing.JFrame;

public class GameWindow {
    private JFrame gameFrame;
    public GameWindow(){
        showGameFrame();
    }
    public void showGameFrame(){
        gameFrame = new JFrame();
        gameFrame.setSize(700,700);
        gameFrame.setVisible(true);
    }
}
