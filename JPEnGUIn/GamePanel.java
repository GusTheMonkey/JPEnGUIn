import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.IdentityHashMap;
import java.util.Map;

public class GamePanel extends JPanel
{
    // Built once, reused every frame -- also means deriveFont() never has
    // to run inside paintComponent()
    private static final Font MESSAGE_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 48);

    // How long each Swooper animation frame is shown (milliseconds)
    private static final int SWOOPER_FRAME_MS = 150;

    private Player player;
    private Platform[] platforms;
    private Enemy[] enemies;
    private Goal goal;

    private GameState gameState;

    // Remembers which way each object last faced (true = right)
    private final Map<Object, Boolean> facing = new IdentityHashMap<>();

    // Player facing is driven by input (A = left, D = right), not velocity
    private boolean playerFacingRight = true;
    private boolean aHeld = false;
    private boolean dHeld = false;

    public GamePanel(
        Player player,
        Platform[] platforms,
        Enemy[] enemies,
        Goal goal,
        GameState gameState)
    {
        this.player = player;
        this.platforms = platforms;
        this.enemies = enemies;
        this.goal = goal;
        this.gameState = gameState;

        setBackground(new Color(0));

        warmUpTextRendering();
        setupFacingInput();
    }

    /**
     * Tracks A/D presses just to decide which way the player sprite
     * faces. This is separate from PlayerMovement, which still handles
     * the actual movement.
     */
    private void setupFacingInput()
    {
        addKeyListener(new KeyAdapter()
        {
            @Override
            public void keyPressed(KeyEvent e)
            {
                if (e.getKeyCode() == KeyEvent.VK_A)
                    aHeld = true;
                else if (e.getKeyCode() == KeyEvent.VK_D)
                    dHeld = true;

                updateFacing();
            }

            @Override
            public void keyReleased(KeyEvent e)
            {
                if (e.getKeyCode() == KeyEvent.VK_A)
                    aHeld = false;
                else if (e.getKeyCode() == KeyEvent.VK_D)
                    dHeld = false;

                updateFacing();
            }
        });
    }

    /**
     * The player only turns when exactly one of A/D is held.
     * Both held (or neither) keeps the current direction.
     */
    private void updateFacing()
    {
        if (aHeld && !dHeld)
            playerFacingRight = false;
        else if (dHeld && !aHeld)
            playerFacingRight = true;
    }

    /**
     * Java's text rendering pipeline (font metrics, glyph rasterization)
     * initializes lazily on the first call to drawString() with a given
     * font -- this can cause a noticeable one-time stutter. Since normal
     * gameplay never draws text, that first call would otherwise happen
     * the instant the player dies, which is exactly the "half second
     * delay before GAME OVER" you're seeing. Drawing once, off-screen,
     * here in the constructor (before the window is even visible) pays
     * that cost up front instead.
     */
    private void warmUpTextRendering()
    {
        BufferedImage dummy = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = dummy.createGraphics();

        g.setFont(MESSAGE_FONT);
        g.drawString("GAME OVER", 0, 0);

        g.dispose();
    }

    public void setGameState(GameState gameState)
    {
        this.gameState = gameState;
    }

    public void setLevel(Player player, Platform[] platforms, Enemy[] enemies, Goal goal)
    {
        this.player = player;
        this.platforms = platforms;
        this.enemies = enemies;
        this.goal = goal;

        // The old enemies are gone, so drop their remembered directions.
        // Without this, the map keeps every dead enemy object alive forever.
        facing.clear();

        playerFacingRight = true;
    }


    // =========================
    // SPRITE HELPERS
    // =========================

    /**
     * Draws an image scaled to the given bounds. If the image is null
     * (file missing), draws a colored rectangle instead. When
     * facingRight is false the image is mirrored horizontally.
     */
    private void drawSprite(
        Graphics g,
        BufferedImage image,
        Color fallback,
        Rectangle2D bounds,
        boolean facingRight)
    {
        int x = (int) bounds.getX();
        int y = (int) bounds.getY();
        int w = (int) bounds.getWidth();
        int h = (int) bounds.getHeight();

        if (image == null)
        {
            g.setColor(fallback);
            g.fillRect(x, y, w, h);
            return;
        }

        if (facingRight)
        {
            g.drawImage(image, x, y, w, h, null);
        }
        else
        {
            // Negative width mirrors the image
            g.drawImage(image, x + w, y, -w, h, null);
        }
    }

    /**
     * Returns the direction an object should face. Velocity of exactly
     * zero (e.g. a Goomba bumping a wall for one frame) keeps the
     * previous direction instead of snapping back to the right.
     */
    private boolean isFacingRight(Object key, double velocityX)
    {
        boolean right = facing.getOrDefault(key, true);

        if (velocityX > 0)
            right = true;
        else if (velocityX < 0)
            right = false;

        facing.put(key, right);

        return right;
    }

    /**
     * Time-based, so the animation speed doesn't depend on frame rate.
     */
    private BufferedImage currentSwooperFrame()
    {
        int frame = (int) ((System.currentTimeMillis() / SWOOPER_FRAME_MS) % 2);

        return Sprites.SWOOPER[frame];
    }


    @Override
    protected void paintComponent(Graphics g)
    {
        super.paintComponent(g);

        // =========================
        // GAME OVER
        // =========================

        if (gameState == GameState.GAME_OVER)
        {
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, getWidth(), getHeight());

            g.setColor(Color.RED);
            g.setFont(MESSAGE_FONT);

            g.drawString(
                "GAME OVER",
                350,
                375
            );

            return;
        }


        // =========================
        // GAME COMPLETE
        // =========================

        if (gameState == GameState.GAME_COMPLETE)
        {
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, getWidth(), getHeight());

            g.setColor(Color.GREEN);
            g.setFont(MESSAGE_FONT);

            g.drawString(
                "GAME COMPLETE",
                300,
                375
            );

            return;
        }


        // =========================
        // GAME
        // =========================

        // Draw platforms (plain colored panels, no sprite)
        g.setColor(Color.WHITE);

        for (Platform platform : platforms)
        {
            if (platform == null)
                continue;

            Rectangle2D b = platform.getBounds();

            g.fillRect(
                (int) b.getX(),
                (int) b.getY(),
                (int) b.getWidth(),
                (int) b.getHeight()
            );
        }


        // Draw goal
        if (goal != null)
        {
            drawSprite(
                g,
                Sprites.GOAL,
                Goal.COLOR,
                goal.getBounds(),
                true
            );
        }


        // Draw enemies
        for (Enemy enemy : enemies)
        {
            if (enemy == null)
                continue;

            BufferedImage image = null;

            if (enemy instanceof Enemy.Goomba)
                image = Sprites.GOOMBA;
            else if (enemy instanceof Enemy.Swooper)
                image = currentSwooperFrame();
            else if (enemy instanceof Enemy.Crusher)
                image = Sprites.CRUSHER;

            boolean facingRight =
                isFacingRight(enemy, enemy.getVelocity().x);

            drawSprite(
                g,
                image,
                Color.RED,
                enemy.getBounds(),
                facingRight
            );
        }


        // Draw player
        drawSprite(
            g,
            Sprites.PLAYER,
            Color.BLUE,
            player.getBounds(),
            playerFacingRight
        );
    }
}