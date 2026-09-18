import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
 
public class Player
{
    // Position
    private double x, y;
 
    // Size
    private final int width = 12, height = 16;
 
    // Movement
    private double xVel, xAccel, yVel, yAccel;
 
    // Whether the player is currently resting on a platform (needed for jumping)
    private boolean grounded;
 
    // Constructor
    public Player(double x, double y)
    {
        this.x = x;
        this.y = y;
    }
 
    // Methods
 
    public Point2D.Double getPosition()
    {
        return new Point2D.Double(x, y);
    }
 
    public void setPosition(double x, double y)
    {
        this.x = x;
        this.y = y;
    }
 
    public Point2D.Double getVelocity()
    {
        return new Point2D.Double(xVel, yVel);
    }
    
    public void setVelocity(double xVel, double yVel)
    {
        this.xVel = xVel;
        this.yVel = yVel;
    }
 
    public Point2D.Double getAcceleration()
    {
        return new Point2D.Double(xAccel, yAccel);
    }
 
    public void setAcceleration(double xAccel, double yAccel)
    {
        this.xAccel = xAccel;
        this.yAccel = yAccel;
    }
 
    public boolean isGrounded()
    {
        return grounded;
    }
 
    public void setGrounded(boolean grounded)
    {
        this.grounded = grounded;
    }
 
    public Rectangle2D getBounds()
    {
        return new Rectangle2D.Double(x, y, width, height);
    }
}