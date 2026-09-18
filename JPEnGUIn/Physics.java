import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

public class Physics
{
    private static final double MAX_RUN_SPEED = 6;
    private static final double MAX_FALL_SPEED = 15;

    public static void update(Player player, Platform[] platforms)
    {
        Point2D.Double velocity = player.getVelocity();
        Point2D.Double acceleration = player.getAcceleration();
        Point2D.Double position = player.getPosition();

        // Acceleration -> velocity
        velocity.x += acceleration.x;
        velocity.y += acceleration.y;

        // Cap speeds so acceleration doesn't build up forever
        velocity.x = clamp(velocity.x, -MAX_RUN_SPEED, MAX_RUN_SPEED);
        velocity.y = Math.min(velocity.y, MAX_FALL_SPEED);

        player.setVelocity(velocity.x, velocity.y);

        // --- Resolve X axis ---
        position.x += velocity.x;
        player.setPosition(position.x, position.y);
        resolveAxis(player, platforms, true);

        // --- Resolve Y axis ---
        player.setGrounded(false); // recalculated fresh below, each frame
        position = player.getPosition(); // re-fetch, X may have changed it
        position.y += player.getVelocity().y;
        player.setPosition(position.x, position.y);
        resolveAxis(player, platforms, false);
    }

    private static void resolveAxis(Player player, Platform[] platforms, boolean horizontal)
    {
        for (Platform platform : platforms)
        {
            if (platform == null)
                continue;

            Rectangle2D playerBounds = player.getBounds();
            Rectangle2D platformBounds = platform.getBounds();

            if (!playerBounds.intersects(platformBounds))
                continue;

            Rectangle2D overlap = playerBounds.createIntersection(platformBounds);
            Point2D.Double pos = player.getPosition();
            Point2D.Double vel = player.getVelocity();

            if (horizontal)
            {
                if (vel.x > 0)
                    pos.x -= overlap.getWidth();
                else if (vel.x < 0)
                    pos.x += overlap.getWidth();

                player.setPosition(pos.x, pos.y);
                player.setVelocity(0, vel.y);
            }
            else
            {
                if (vel.y > 0)
                {
                    // Was falling and hit a platform from above -> landed
                    pos.y -= overlap.getHeight();
                    player.setGrounded(true);
                }
                else if (vel.y < 0)
                {
                    // Was moving up and hit a platform from below (bonked head)
                    pos.y += overlap.getHeight();
                }

                player.setPosition(pos.x, pos.y);
                player.setVelocity(vel.x, 0);
            }
        }
    }

    private static double clamp(double value, double min, double max)
    {
        return Math.max(min, Math.min(value, max));
    }
}