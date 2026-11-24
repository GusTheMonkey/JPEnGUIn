import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

public class Physics
{
    private static final double MAX_RUN_SPEED = 6;
    private static final double MAX_FALL_SPEED = 15;


    // =========================
    // PLAYER PHYSICS
    // =========================

    public static void update(
        Player player,
        Platform[] platforms)
    {
        Point2D.Double velocity =
            player.getVelocity();

        Point2D.Double acceleration =
            player.getAcceleration();

        Point2D.Double position =
            player.getPosition();


        // Acceleration -> velocity

        velocity.x += acceleration.x;
        velocity.y += acceleration.y;


        // Cap speeds

        velocity.x = clamp(
            velocity.x,
            -MAX_RUN_SPEED,
            MAX_RUN_SPEED
        );

        velocity.y = Math.min(
            velocity.y,
            MAX_FALL_SPEED
        );


        player.setVelocity(
            velocity.x,
            velocity.y
        );


        // -------------------------
        // Resolve X axis
        // -------------------------

        position.x += velocity.x;

        player.setPosition(
            position.x,
            position.y
        );

        resolvePlayerAxis(
            player,
            platforms,
            true
        );


        // -------------------------
        // Resolve Y axis
        // -------------------------

        player.setGrounded(false);

        position = player.getPosition();

        position.y += player.getVelocity().y;

        player.setPosition(
            position.x,
            position.y
        );

        resolvePlayerAxis(
            player,
            platforms,
            false
        );
    }


    // =========================
    // ENEMY PHYSICS
    // =========================

    public static void update(
        Enemy enemy,
        Platform[] platforms)
    {
        // Static enemies don't need physics

        if (!enemy.isDynamic())
            return;


        Point2D.Double velocity =
            enemy.getVelocity();

        Point2D.Double acceleration =
            enemy.getAcceleration();

        Point2D.Double position =
            enemy.getPosition();


        // Acceleration -> velocity

        velocity.x += acceleration.x;
        velocity.y += acceleration.y;


        // Cap speeds

        velocity.x = clamp(
            velocity.x,
            -MAX_RUN_SPEED,
            MAX_RUN_SPEED
        );

        velocity.y = Math.min(
            velocity.y,
            MAX_FALL_SPEED
        );


        enemy.setVelocity(
            velocity.x,
            velocity.y
        );


        // -------------------------
        // Resolve X axis
        // -------------------------

        position.x += velocity.x;

        enemy.setPosition(
            position.x,
            position.y
        );

        resolveEnemyAxis(
            enemy,
            platforms,
            true
        );


        // -------------------------
        // Resolve Y axis
        // -------------------------

        enemy.setGrounded(false);

        position = enemy.getPosition();

        position.y += enemy.getVelocity().y;

        enemy.setPosition(
            position.x,
            position.y
        );

        resolveEnemyAxis(
            enemy,
            platforms,
            false
        );
    }


    // =========================
    // PLAYER COLLISION
    // =========================

    private static void resolvePlayerAxis(
        Player player,
        Platform[] platforms,
        boolean horizontal)
    {
        for (Platform platform : platforms)
        {
            if (platform == null)
                continue;


            Rectangle2D playerBounds =
                player.getBounds();

            Rectangle2D platformBounds =
                platform.getBounds();


            if (!playerBounds.intersects(
                platformBounds))
            {
                continue;
            }


            Rectangle2D overlap =
                playerBounds.createIntersection(
                    platformBounds
                );


            Point2D.Double pos =
                player.getPosition();

            Point2D.Double vel =
                player.getVelocity();


            // -------------------------
            // Horizontal collision
            // -------------------------

            if (horizontal)
            {
                if (vel.x > 0)
                {
                    // Moving right

                    pos.x -= overlap.getWidth();
                }
                else if (vel.x < 0)
                {
                    // Moving left

                    pos.x += overlap.getWidth();
                }


                player.setPosition(
                    pos.x,
                    pos.y
                );


                // Stop horizontal movement

                player.setVelocity(
                    0,
                    vel.y
                );
            }


            // -------------------------
            // Vertical collision
            // -------------------------

            else
            {
                if (vel.y > 0)
                {
                    // Falling onto platform

                    pos.y -= overlap.getHeight();

                    player.setGrounded(true);
                }
                else if (vel.y < 0)
                {
                    // Moving upward into platform

                    pos.y += overlap.getHeight();
                }


                player.setPosition(
                    pos.x,
                    pos.y
                );


                // Stop vertical movement

                player.setVelocity(
                    vel.x,
                    0
                );
            }
        }
    }


    // =========================
    // ENEMY COLLISION
    // =========================

    private static void resolveEnemyAxis(
        Enemy enemy,
        Platform[] platforms,
        boolean horizontal)
    {
        for (Platform platform : platforms)
        {
            if (platform == null)
                continue;


            Rectangle2D enemyBounds =
                enemy.getBounds();

            Rectangle2D platformBounds =
                platform.getBounds();


            if (!enemyBounds.intersects(
                platformBounds))
            {
                continue;
            }


            Rectangle2D overlap =
                enemyBounds.createIntersection(
                    platformBounds
                );


            Point2D.Double pos =
                enemy.getPosition();

            Point2D.Double vel =
                enemy.getVelocity();


            // -------------------------
            // Horizontal collision
            // -------------------------

            if (horizontal)
            {
                if (vel.x > 0)
                {
                    // Enemy hit a wall moving right

                    pos.x -= overlap.getWidth();
                }
                else if (vel.x < 0)
                {
                    // Enemy hit a wall moving left

                    pos.x += overlap.getWidth();
                }


                enemy.setPosition(
                    pos.x,
                    pos.y
                );


                // Stop horizontal movement

                // Goomba detects this zero velocity
                // on the next frame and reverses direction.

                enemy.setVelocity(
                    0,
                    vel.y
                );
            }


            // -------------------------
            // Vertical collision
            // -------------------------

            else
            {
                if (vel.y > 0)
                {
                    // Enemy landed on platform

                    pos.y -= overlap.getHeight();

                    enemy.setGrounded(true);
                }
                else if (vel.y < 0)
                {
                    // Enemy hit platform from below

                    pos.y += overlap.getHeight();
                }


                enemy.setPosition(
                    pos.x,
                    pos.y
                );


                // Stop vertical movement

                enemy.setVelocity(
                    vel.x,
                    0
                );
            }
        }
    }


    // =========================
    // PLAYER-ENEMY COLLISION
    // =========================

    public static boolean checkPlayerEnemyCollision(
        Player player,
        Enemy[] enemies)
    {
        for (Enemy enemy : enemies)
        {
            if (enemy == null)
                continue;


            if (player.getBounds().intersects(
                enemy.getBounds()))
            {
                return true;
            }
        }


        return false;
    }

    // =========================
    // PLAYER-GOAL COLLISION
    // =========================

    public static boolean checkPlayerGoalCollision(Player player, Goal goal)
    {
        return goal != null
            && player.getBounds().intersects(goal.getBounds());
    }

    // =========================
    // UTILITY
    // =========================

    private static double clamp(
        double value,
        double min,
        double max)
    {
        return Math.max(
            min,
            Math.min(value, max)
        );
    }
}