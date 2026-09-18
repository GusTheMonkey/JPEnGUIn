import javax.swing.JFrame;
import javax.swing.Timer;

public class Jpenguin
{
    public static void main(String[] args)
    {
        Player player = new Player(100, 100);
        Platform[] platforms = new Platform[50];
        platforms[0] = new Platform(50, 200, 1000, 100);
        platforms[1] = new Platform(50, 100, 50, 50);

        PlayerMovement playerMovement = new PlayerMovement();

        JFrame window = new JFrame("JPEnGUIn");
        GamePanel gamePanel = new GamePanel(player, platforms);
        gamePanel.setFocusable(true);
        gamePanel.addKeyListener(playerMovement);
        window.add(gamePanel);
        window.setSize(1000, 750);
        window.setResizable(false);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setLocationRelativeTo(null);
        window.setVisible(true);
        gamePanel.requestFocusInWindow(); // must happen after setVisible

        Timer timer = new Timer(16, e -> {
            playerMovement.update(player);
            Physics.update(player, platforms);
            gamePanel.repaint();
        });
        timer.start();
    }
}