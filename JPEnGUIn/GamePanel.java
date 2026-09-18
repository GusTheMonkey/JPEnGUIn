import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Color;

public class GamePanel extends JPanel
{
    private Player player;
    private Platform[] platforms;

    public GamePanel(Player player, Platform[] platforms)
    {
        this.player = player;
        this.platforms = platforms;
    }

    @Override
    protected void paintComponent(Graphics g)
    {
        super.paintComponent(g);

        // Draw platforms
        g.setColor(Color.CYAN);
        for (Platform platform : platforms)
        {
            if (platform == null)
                continue;

            g.fillRect(
                (int) platform.getPosition().getX(),
                (int) platform.getPosition().getY(),
                (int) platform.getBounds().getWidth(),
                (int) platform.getBounds().getHeight()
            );
        }

        // Draw player
        g.setColor(Color.BLUE);
        g.fillRect(
            (int) player.getPosition().getX(),
            (int) player.getPosition().getY(),
            (int) player.getBounds().getWidth(),
            (int) player.getBounds().getHeight()
        );
    }
}