import acm.graphics.GRect;
import acm.program.GraphicsProgram;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.Timer;
import acm.graphics.GOval;
import acm.graphics.GLabel;
import java.awt.Color;
import java.io.IOException;
import java.nio.file.Path;



public class Breakout extends GraphicsProgram {
    public static final int APPLICATION_WIDTH = GameConstants.CANVAS_WIDTH;
    public static final int APPLICATION_HEIGHT = GameConstants.CANVAS_HEIGHT;

    private final Paddle paddle = new Paddle();
    private final GRect paddleShape =
            new GRect(GameConstants.PADDLE_WIDTH, GameConstants.PADDLE_HEIGHT);

    private final GRect[][] brickShapes =
            new GRect[GameConstants.BRICK_ROWS][GameConstants.BRICK_COLUMNS];
    private final HighScoreStorage memoryScoreStorage = new InMemoryScoreStorage();
    private final GameEngine gameEngine = new GameEngine(memoryScoreStorage);
    private FileScoreStorage fileScoreStorage;
    private final Ball ball = new Ball();
    private final GOval ballShape =
            new GOval(GameConstants.BALL_DIAMETER, GameConstants.BALL_DIAMETER);

    private boolean leftHeld;
    private final GLabel hudLabel = new GLabel("");

    private boolean rightHeld;

    private boolean pauseKeyHeld;

    private GameState gameState = GameState.READY;

    public static void main(String[] args) {
        new Breakout().start(args);
    }

    @Override
    public void run() {
        drawBricks();
        refreshBricks();
        paddleShape.setFilled(true);
        add(paddleShape, paddle.getX(), GameConstants.PADDLE_Y);
        ballShape.setFilled(true);
        syncBallWithPaddle();
        add(ballShape);
        updateHud();
        add(hudLabel, GameConstants.HUD_LEFT, GameConstants.HUD_BASELINE);
        statusLabel.setFont("SansSerif-BOLD-32");
        statusLabel.setVisible(false);
        add(statusLabel);

        getGCanvas().setFocusable(true);
        addKeyListeners();
        getGCanvas().requestFocusInWindow();

        Timer timer = new Timer(GameConstants.UPDATE_DELAY_MS, this);
        timer.start();
    }

    @Override
    public void keyPressed(KeyEvent event) {
        if (event.getKeyCode() == KeyEvent.VK_R) {
            restartRound();
            return;
        }
        if (event.getKeyCode() == KeyEvent.VK_P && !pauseKeyHeld) {
            pauseKeyHeld = true;
            togglePause();
            return;
        }
        if (event.getKeyCode() == KeyEvent.VK_LEFT) {
            leftHeld = true;
        } else if (event.getKeyCode() == KeyEvent.VK_RIGHT) {
            rightHeld = true;
        } else if (event.getKeyCode() == KeyEvent.VK_SPACE && gameState == GameState.READY) {
            ball.launch();
            gameState = GameState.RUNNING;
        }
    }

    @Override
    public void keyReleased(KeyEvent event) {
        if (event.getKeyCode() == KeyEvent.VK_LEFT) {
            leftHeld = false;
        } else if (event.getKeyCode() == KeyEvent.VK_RIGHT) {
            rightHeld = false;
        } else if (event.getKeyCode() == KeyEvent.VK_P) {
            pauseKeyHeld = false;
        } else if (event.getKeyCode() == KeyEvent.VK_S) {
            toggleScoreStorage();
        }
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        if (!getGCanvas().isFocusOwner()) {
            leftHeld = false;
            rightHeld = false;
            pauseKeyHeld = false;
        }

        if (gameState == GameState.PAUSED
                || gameState == GameState.GAME_OVER
                || gameState == GameState.VICTORY) {
            return;
        }
        if (!getGCanvas().isFocusOwner()) {
            leftHeld = false;
            rightHeld = false;
        }

        if (leftHeld != rightHeld) {
            if (leftHeld) {
                paddle.moveLeft();
            } else {
                paddle.moveRight();
            }
            paddleShape.setLocation(paddle.getX(), GameConstants.PADDLE_Y);
        }

        if (gameState == GameState.READY) {
            syncBallWithPaddle();
        } else if (gameState == GameState.RUNNING) {
            if (gameEngine.updateBall(ball, paddle)) {
                refreshBricks();
                updateHud();

                if (gameEngine.hasWon()) {
                    gameState = GameState.VICTORY;
                    ballShape.setLocation(ball.getX(), ball.getY());
                    showStatusMessage("You win! Score: " + gameEngine.getScore());
                    return;
                }
            }

            if (gameEngine.isBallLost(ball)) {
                handleBallLost();
            } else {
                ballShape.setLocation(ball.getX(), ball.getY());
            }
        }
    }

    private void syncBallWithPaddle() {
        ball.placeAbove(paddle);
        ballShape.setLocation(ball.getX(), ball.getY());
    }
    private void handleBallLost() {
        gameState = gameEngine.loseLife();
        updateHud();

        if (gameState == GameState.READY) {
            syncBallWithPaddle();
            return;
        }

        ballShape.setVisible(false);
        showStatusMessage("Game Over");
    }
    private void drawBricks() {
        for (int row = 0; row < GameConstants.BRICK_ROWS; row++) {
            for (int col = 0; col < GameConstants.BRICK_COLUMNS; col++) {
                Brick brick = gameEngine.getBrick(row, col);
                GRect shape = new GRect(GameConstants.BRICK_WIDTH, GameConstants.BRICK_HEIGHT);
                shape.setFilled(true);
                int colorIndex = (int) (Math.random() * BRICK_COLORS.length);
                shape.setColor(BRICK_COLORS[colorIndex]);
                brickShapes[row][col] = shape;
                add(shape, brick.getX(), brick.getY());
            }
        }
    }
    private void refreshBricks() {
        for (int row = 0; row < GameConstants.BRICK_ROWS; row++) {
            for (int col = 0; col < GameConstants.BRICK_COLUMNS; col++) {
                Brick brick = gameEngine.getBrick(row, col);
                GRect shape = brickShapes[row][col];
                Color baseColor = shape.getColor();

                if (brick.getHitsRemaining() > GameConstants.NORMAL_BRICK_HITS) {
                    shape.setFillColor(baseColor.darker());
                } else {
                    shape.setFillColor(baseColor);
                }

                shape.setVisible(!brick.isDestroyed());
            }
        }
    }
    private void updateHud() {
        String storageMode = "Memory";
        if (fileScoreStorage != null) {
            storageMode = fileScoreStorage.hasSaveError() ? "File (unsaved)" : "File";
        }

        hudLabel.setLabel("Lives: " + gameEngine.getLives()
                + "   Score: " + gameEngine.getScore()
                + "   High score: " + gameEngine.getHighScore()
                + "   Storage: " + storageMode + " (S)");
    }
    private final GLabel statusLabel = new GLabel("");
    private void restartRound() {
        gameEngine.resetRound();
        gameState = GameState.READY;
        leftHeld = false;
        rightHeld = false;

        paddle.resetPosition();
        paddleShape.setLocation(paddle.getX(), GameConstants.PADDLE_Y);
        syncBallWithPaddle();
        ballShape.setVisible(true);
        statusLabel.setVisible(false);

        refreshBricks();
        updateHud();
    }

    private void showStatusMessage(String text) {
        statusLabel.setLabel(text);
        double x = (APPLICATION_WIDTH - statusLabel.getWidth()) / 2.0;
        double y = (APPLICATION_HEIGHT + statusLabel.getAscent()
                - statusLabel.getDescent()) / 2.0;
        statusLabel.setLocation(x, y);
        statusLabel.setVisible(true);
    }
    private static final Color[] BRICK_COLORS = {
            new Color(238, 119, 119),
            new Color(255, 184, 100),
            new Color(247, 216, 106),
            new Color(126, 203, 153),
            new Color(29, 160, 196),
            new Color(182, 151, 249)
    };
    private void togglePause() {
        if (gameState == GameState.RUNNING) {
            gameState = GameState.PAUSED;
            showStatusMessage("Paused");
        } else if (gameState == GameState.PAUSED) {
            gameState = GameState.RUNNING;
            statusLabel.setVisible(false);
        }
    }
    private void toggleScoreStorage() {
        try {
            if (fileScoreStorage == null) {
                FileScoreStorage fileStorage = new FileScoreStorage(Path.of("high-score.txt"));
                gameEngine.switchHighScoreStorage(fileStorage);
                fileScoreStorage = fileStorage;
            } else {
                gameEngine.switchHighScoreStorage(memoryScoreStorage);
                fileScoreStorage = null;
            }

            updateHud();
        } catch (IOException error) {
            updateHud();
            hudLabel.setLabel(hudLabel.getLabel() + "   File unavailable");
            System.err.println(error.getMessage());
        }
    }
}