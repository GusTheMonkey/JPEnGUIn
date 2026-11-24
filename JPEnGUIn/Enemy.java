import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

/**
 * Base class for every enemy in the game. Shared fields and physics
 * plumbing (position, velocity, acceleration, bounds, grounded state)
 * live here. What an enemy actually DOES each frame is defined by
 * overriding update() in a subclass -- one subclass per enemy type,
 * all nested below so the whole enemy roster lives in this one file.
 */
public abstract class Enemy
{
    // Display name, purely for your own reference
    private String name;

    // Whether Physics should apply gravity and platform collision to this
    // enemy. false = this enemy ignores physics entirely; its own update()
    // is fully responsible for moving it
    private boolean isDynamic;

    // Position
    private double x, y;

    // Size -- configurable per enemy, not fixed
    private double width, height;

    // Movement
    private double xVel, xAccel, yVel, yAccel;

    // Whether the enemy is currently resting on a platform (only relevant
    // when isDynamic is true)
    private boolean grounded;

    protected Enemy(String name, double x, double y, double width, double height, boolean isDynamic)
    {
        this.name = name;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.isDynamic = isDynamic;
    }

    /**
     * Called once per frame, before Physics.update(), so this enemy can
     * react to the player and the world. Every subclass must define its
     * own version of this -- that's the whole behavior.
     */
    public abstract void update(Player player, Platform[] platforms);

    // --- standard getters/setters ---

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public boolean isDynamic()
    {
        return isDynamic;
    }

    public void setDynamic(boolean isDynamic)
    {
        this.isDynamic = isDynamic;
    }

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

    // =========================================================
    // ENEMY TYPES
    // Each one is just Enemy + its own fields + its own update().
    // Add a new creature by adding a new nested class below.
    // =========================================================

    /**
     * Walks back and forth, turning around when it bumps a wall.
     * Affected by gravity (isDynamic = true), so it needs a platform
     * to walk on and will fall if it walks off an edge.
     */
    public static class Goomba extends Enemy
    {
        private static final double SPEED = 1;
        private static final double GRAVITY = 0.5;

        private double direction = 1; // 1 = moving right, -1 = moving left

        public Goomba(double x, double y)
        {
            super("Goomba", x, y, 27, 24, true);
            setAcceleration(0, GRAVITY);
        }

        @Override
        public void update(Player player, Platform[] platforms)
        {
            // Physics zeroes xVel on the frame a wall collision happens.
            // If our last commanded velocity got wiped out, we hit something.
            if (getVelocity().x == 0)
                direction *= -1;

            setVelocity(direction * SPEED, getVelocity().y);
        }
    }

    /**
     * A stationary hazard. Ignores physics entirely -- it just sits there.
     */
    public static class Spike extends Enemy
    {
        public Spike(double x, double y)
        {
            super("Spike", x, y, 16, 16, false);
        }

        @Override
        public void update(Player player, Platform[] platforms)
        {
            // Intentionally empty: the spike doesn't move
        }
    }

    /**
     * Flies directly toward the player every frame. Ignores physics --
     * it moves itself, so gravity never fights it.
     */
    public static class Swooper extends Enemy
    {
        private static final double SPEED = 1.2;

        public Swooper(double x, double y)
        {
            super("Swooper", x, y, 33, 18, false);
        }

        @Override
        public void update(Player player, Platform[] platforms)
        {
            Point2D.Double from = getPosition();
            Point2D.Double to = player.getPosition();

            double dx = to.x - from.x;
            double dy = to.y - from.y;
            double distance = Math.hypot(dx, dy);

            if (distance < 0.01)
                return; // already on top of the player

            double vx = (dx / distance) * SPEED;
            double vy = (dy / distance) * SPEED;

            setVelocity(vx, vy);
            setPosition(from.x + vx, from.y + vy);
        }
    }

    /**
     * Patrols in a loop between a fixed set of points. Ignores physics --
     * it moves itself along the path.
     */
    public static class BackNForth extends Enemy
    {
        private static final double SPEED = 2;

        private final Point2D.Double[] waypoints;
        private int targetIndex = 0;

        public BackNForth(double x, double y, Point2D.Double[] waypoints)
        {
            super("BackNForth", x, y, 10, 10, false);
            this.waypoints = waypoints;
        }

        @Override
        public void update(Player player, Platform[] platforms)
        {
            Point2D.Double target = waypoints[targetIndex];
            Point2D.Double pos = getPosition();

            double dx = target.x - pos.x;
            double dy = target.y - pos.y;
            double distance = Math.hypot(dx, dy);

            if (distance < SPEED)
            {
                setPosition(target.x, target.y);
                targetIndex = (targetIndex + 1) % waypoints.length;
            }
            else
            {
                setPosition(pos.x + (dx / distance) * SPEED, pos.y + (dy / distance) * SPEED);
            }
        }
    }

    /**
     * Waits until the player is roughly underneath it, then drops.
     * A tiny state machine -- an enum field instead of a data-map string.
     */
    public static class Crusher extends Enemy
    {
        private enum State { WAITING, FALLING }

        private static final double FALL_SPEED = 6;

        private State state = State.WAITING;

        public Crusher(double x, double y)
        {
            super("Crusher", x, y, 27, 27, false);
        }

        @Override
        public void update(Player player, Platform[] platforms)
        {
            switch (state)
            {
                case WAITING:
                    double playerX = player.getPosition().x;
                    double myX = getPosition().x;
                    if (Math.abs(playerX - myX) < getBounds().getWidth() / 2)
                        state = State.FALLING;
                    break;

                case FALLING:
                    Point2D.Double pos = getPosition();
                    setPosition(pos.x, pos.y + FALL_SPEED);
                    break;
            }
        }
    }
}