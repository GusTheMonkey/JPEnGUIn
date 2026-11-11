import javax.swing.JFrame;
import javax.swing.Timer;

public class Jpenguin
{
    // =========================
    // GAME STATE
    // =========================

    private static GameState gameState = GameState.GAME;


    public static void main(String[] args)
    {
        // =========================
        // PLAYER
        // =========================

        Player player =
            new Player(100, 100);

        
        // =========================
        // GOAL
        // =========================

        Goal goal =
            new Goal(
                440,
                140
            );

        // =========================
        // PLATFORMS
        // =========================

        Platform[] platforms =
            new Platform[100];

        platforms[0] =
            new Platform(
                50,
                200,
                1000,
                100
            );

        platforms[1] =
            new Platform(
                50,
                100,
                50,
                500
            );

        platforms[2] =
            new Platform(
                500,
                100,
                50,
                500
            );


        // =========================
        // ENEMIES
        // =========================

        Enemy enemies[] =
        new Enemy[100];
        
        enemies[0] =
            new Enemy.Goomba(
                300, 100
            );

        enemies[1] =
            new Enemy.Swooper(
                400, 100
            );

        enemies[2] =
            new Enemy.Crusher(
                400, 100
            );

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

                            else if (Physics.checkPlayerGoalCollision(player, goal))
                            {
                                gameState = GameState.GAME_COMPLETE;
                                gamePanel.setGameState(gameState);
                            }

                            break;


                        // =========================
                        // GAME OVER
                        // =========================

                        case GAME_OVER:

                            // Game over logic will go here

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
}