import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

public class Platform
{
    // Position
    private double x, y;

    // Size
    private double width, height;

    // Constructor
    public Platform(double x, double y, double width, double height)
    {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public Point2D.Double getPosition()
    {
        return new Point2D.Double(x, y);
    }

    public Rectangle2D getBounds()
    {
        return new Rectangle2D.Double(x, y, width, height);
    }
}