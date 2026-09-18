import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class PlayerMovement implements KeyListener
{
    private static final double RUN_ACCEL = 0.6;  // horizontal acceleration while a key is held
    private static final double FRICTION = 0.4;   // deceleration applied when no horizontal key is held
    private static final double JUMP_FORCE = 6;
    private static final double GRAVITY = 0.5;          // normal downward acceleration
    private static final double JUMP_HOLD_GRAVITY = 0.2; // weaker gravity while rising with jump held

    private boolean leftPressed, rightPressed, jumpPressed;

    public void update(Player player)
    {
        double xAccel;

        if (leftPressed && !rightPressed)
            xAccel = -RUN_ACCEL;
        else if (rightPressed && !leftPressed)
            xAccel = RUN_ACCEL;
        else
            xAccel = frictionAccel(player); // no (or conflicting) input -> slow to a stop

        // Only touch x for now; y gets set below based on jump state

        // Jump: a one-off velocity impulse, not something to accelerate into
        if (jumpPressed && player.isGrounded())
        {
            player.setVelocity(player.getVelocity().x, -JUMP_FORCE);
            player.setGrounded(false); // leave the ground immediately
        }

        // Variable jump height: apply weaker gravity while the player is
        // still rising AND holding jump, so holding it carries them higher.
        // The instant jump is released (or the player starts falling),
        // gravity snaps back to full strength.
        boolean rising = player.getVelocity().y < 0;
        double yAccel = (rising && jumpPressed) ? JUMP_HOLD_GRAVITY : GRAVITY;

        player.setAcceleration(xAccel, yAccel);
    }

    private double frictionAccel(Player player)
    {
        double xVel = player.getVelocity().x;

        if (xVel > 0)
            return -Math.min(FRICTION, xVel);
        else if (xVel < 0)
            return Math.min(FRICTION, -xVel);
        else
            return 0;
    }

    @Override
    public void keyPressed(KeyEvent e)
    {
        switch (e.getKeyCode())
        {
            case KeyEvent.VK_A:
            case KeyEvent.VK_LEFT:
                leftPressed = true;
                break;
            case KeyEvent.VK_D:
            case KeyEvent.VK_RIGHT:
                rightPressed = true;
                break;
            case KeyEvent.VK_W:
            case KeyEvent.VK_UP:
            case KeyEvent.VK_SPACE:
                jumpPressed = true;
                break;
        }
    }

    @Override
    public void keyReleased(KeyEvent e)
    {
        switch (e.getKeyCode())
        {
            case KeyEvent.VK_A:
            case KeyEvent.VK_LEFT:
                leftPressed = false;
                break;
            case KeyEvent.VK_D:
            case KeyEvent.VK_RIGHT:
                rightPressed = false;
                break;
            case KeyEvent.VK_W:
            case KeyEvent.VK_UP:
            case KeyEvent.VK_SPACE:
                jumpPressed = false;
                break;
        }
    }

    @Override
    public void keyTyped(KeyEvent e)
    {
        // Not needed, but required by the KeyListener interface
    }
}