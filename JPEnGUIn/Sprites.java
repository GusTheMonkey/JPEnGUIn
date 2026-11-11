import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class Sprites
{
    // All sprites are assumed to be drawn FACING RIGHT.
    // If a sprite is missing, it's null and GamePanel falls back
    // to a colored rectangle.

    public static final BufferedImage PLAYER   = load("sprites/penguin.png");
    public static final BufferedImage GOAL     = load("sprites/fish.png");
    public static final BufferedImage GOOMBA   = load("sprites/walrus.png");
    public static final BufferedImage CRUSHER  = load("sprites/iceicle.png");

    // Swooper has a 2-frame animation
    public static final BufferedImage[] SWOOPER = {
        load("sprites/bird0.png"),
        load("sprites/bird1.png")
    };

    private static BufferedImage load(String path)
    {
        try
        {
            return ImageIO.read(new File(path));
        }
        catch (IOException | IllegalArgumentException e)
        {
            System.err.println("Could not load " + path);
            return null;
        }
    }
}