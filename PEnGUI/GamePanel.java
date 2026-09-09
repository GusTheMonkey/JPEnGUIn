import javax.swing.JPanel;
import java.awt.Graphics;

public class GamePanel extends JPanel
{
    private Player player;

    public GamePanel(Player player)
    {
        this.player = player;
    }

    @Override
    protected void paintComponent(Graphics g)
    {
        super.paintComponent(g);

        g.fillRect(
            (int) player.getPosition().getX(),
            (int) player.getPosition().getY(),
            (int) player.getBounds().getWidth(),
            (int) player.getBounds().getHeight()
        );
    }
}