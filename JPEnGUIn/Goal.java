import java.awt.Color;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

public class Goal
{
    // Fixed size -- every goal is the same dimensions
    public static final double WIDTH = 21;
    public static final double HEIGHT = 12;

    public static final Color COLOR = Color.YELLOW;

    private final Point2D.Double position;

    public Goal(double x, double y)
    {
        this.position = new Point2D.Double(x, y);
    }

    public Point2D.Double getPosition()
    {
        return position;
    }

    public Rectangle2D getBounds()
    {
        return new Rectangle2D.Double(
            position.x,
            position.y,
            WIDTH,
            HEIGHT
        );
    }
}