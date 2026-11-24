import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.Timer;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.IOException;

public class Jpenguin
{
    // =========================
    // GAME STATE
    // =========================

    private static GameState gameState = GameState.GAME;


    // =========================
    // LEVEL
    // =========================

    // Which .pingu file to load. Can be overridden by passing a file
    // path when launching: java Jpenguin SomeLevel.pingu
    private static String levelPath = "Level1.pingu";

    // Fields (not main()-local) so loadLevel() can replace them
    private static Player player;
    private static Goal goal;
    private static Platform[] platforms;
    private static Enemy[] enemies;


    public static void main(String[] args)
    {
        if (args.length > 0)
        {
            // Launched with a file (e.g. java Jpenguin MyLevel.pingu,
            // or later, double-clicking a .pingu file)
            levelPath = args[0];
        }
        else
        {
            // Launched normally: let the player pick from a list
            String chosen = LevelMenu.choose();

            if (chosen == null)
                System.exit(0); // closed the menu, or no levels found

            levelPath = chosen;
        }


        // =========================
        // LOAD LEVEL
        // =========================

        try
        {
            loadLevel();
        }
        catch (IOException ex)
        {
            JOptionPane.showMessageDialog(
                null,
                ex.getMessage(),
                "Could not load level",
                JOptionPane.ERROR_MESSAGE
            );

            System.exit(1);
        }


        // =========================
        // PLAYER MOVEMENT
        // =========================

        PlayerMovement playerMovement =
            new PlayerMovement();


        // =========================
        // WINDOW
        // =========================

        JFrame window =
            new JFrame("JPEnGUIn");


        GamePanel gamePanel =
            new GamePanel(
                player,
                platforms,
                enemies,
                goal,
                gameState
            );


        gamePanel.setFocusable(true);

        gamePanel.addKeyListener(
            playerMovement
        );

        gamePanel.addKeyListener(
            new KeyAdapter()
            {
                @Override
                public void keyPressed(KeyEvent e)
                {
                    if (e.getKeyCode() != KeyEvent.VK_ENTER)
                        return;

                    if (gameState != GameState.GAME_OVER)
                        return;

                    // Reload the level file from scratch: brand new
                    // objects, no leftover state
                    try
                    {
                        loadLevel();

                        gamePanel.setLevel(
                            player,
                            platforms,
                            enemies,
                            goal
                        );
                    }
                    catch (IOException ex)
                    {
                        JOptionPane.showMessageDialog(
                            window,
                            ex.getMessage(),
                            "Could not reload level",
                            JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            }
        );


        window.add(gamePanel);


        window.setSize(
            1000,
            750
        );

        window.setResizable(false);

        window.setDefaultCloseOperation(
            JFrame.EXIT_ON_CLOSE
        );

        window.setLocationRelativeTo(null);

        window.setVisible(true);


        gamePanel.requestFocusInWindow();


        // =========================
        // GAME LOOP
        // =========================

        Timer timer =
            new Timer(
                16,
                e ->
                {
                    switch (gameState)
                    {
                        // =========================
                        // GAME
                        // =========================

                        case GAME:

                            // -------------------------
                            // Player
                            // -------------------------

                            playerMovement.update(
                                player
                            );

                            Physics.update(
                                player,
                                platforms
                            );


                            // -------------------------
                            // Enemies
                            // -------------------------

                            for (Enemy enemy : enemies)
                            {
                                if (enemy == null)
                                    continue;


                                enemy.update(
                                    player,
                                    platforms
                                );


                                Physics.update(
                                    enemy,
                                    platforms
                                );
                            }


                            // -------------------------
                            // Player-enemy collision
                            // -------------------------

                            if (Physics.checkPlayerEnemyCollision(
                                player,
                                enemies))
                            {
                                gameState =
                                    GameState.GAME_OVER;
                            }


                            // -------------------------
                            // Player-goal collision
                            // -------------------------

                            else if (Physics.checkPlayerGoalCollision(
                                player,
                                goal))
                            {
                                gameState =
                                    GameState.GAME_COMPLETE;
                            }

                            break;


                        // =========================
                        // GAME OVER
                        // =========================

                        case GAME_OVER:

                            // Waiting for Enter -- handled by the
                            // KeyAdapter above

                            break;


                        // =========================
                        // GAME COMPLETE
                        // =========================

                        case GAME_COMPLETE:

                            // Game complete logic will go here

                            break;
                    }


                    // Give GamePanel the current state

                    gamePanel.setGameState(
                        gameState
                    );


                    // Draw everything again

                    gamePanel.repaint();
                }
            );


        timer.start();
    }


    // =========================
    // LEVEL LOADING
    // =========================

    /**
     * Reads levelPath and replaces the player, goal, platforms and
     * enemies with brand new objects built from the file. Used for the
     * first load and for every restart.
     */
    private static void loadLevel() throws IOException
    {
        LevelInterpreter.Level level =
            LevelInterpreter.load(levelPath);

        player = level.player;
        goal = level.goal;
        platforms = level.platforms;
        enemies = level.enemies;

        gameState = GameState.GAME;
    }
}