import java.awt.geom.Point2D;

public class Physics
{
    public static void update(Player player)
    {
        Point2D.Double velocity = player.getVelocity();
        Point2D.Double acceleration = player.getAcceleration();
        Point2D.Double position = player.getPosition();

        // Acceleration → velocity
        velocity.x += acceleration.x;
        velocity.y += acceleration.y;

        // Velocity → position
        position.x += velocity.x;
        position.y += velocity.y;

        player.setVelocity(velocity.x, velocity.y);
        player.setPosition(position.x, position.y);
    }
}