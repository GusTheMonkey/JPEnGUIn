import javax.swing.JFrame;
import javax.swing.Timer;

public class PEnGUI
{
    public static void main(String[] args)
    {
        Player player = new Player(100, 100);
        player.setAcceleration(0, 0.5);

        JFrame window = new JFrame("PEnGUI");
        GamePanel gamePanel = new GamePanel(player);
        window.add(gamePanel);
        window.setSize(512, 480);
        window.setResizable(false);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setLocationRelativeTo(null);
        window.setVisible(true);

        Timer timer = new Timer(16, e -> {
            Physics.update(player);
            gamePanel.repaint();
        });
        timer.start();
    }
}