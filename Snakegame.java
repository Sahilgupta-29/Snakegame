import java.awt.*;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;
import java.awt.event.*;

public class Snakegame extends JPanel implements ActionListener, KeyListener {

    private class Tile {
        int x;
        int y;

        Tile(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    int count = 0;
    int highScore = 0;
    int level = 1;
    int foodEaten = 0;

    int boardwidth;
    int boardheight;
    int Tilesize = 25;

    Tile Snakehead;
    ArrayList<Tile> Snakebody;
    Tile food;
    Random rand = new Random();

    Timer gameloop;
    boolean gameOver = false;
    boolean isPaused = false;

    int velocityX = 0;
    int velocityY = 0;

    // Colors for gradient effects
    Color headColor1 = new Color(255, 215, 0); // Gold
    Color headColor2 = new Color(255, 140, 0); // Orange
    Color bodyColor1 = new Color(50, 205, 50); // Lime Green
    Color bodyColor2 = new Color(34, 139, 34); // Forest Green
    Color foodColor1 = new Color(255, 69, 0); // Red-Orange
    Color foodColor2 = new Color(255, 0, 0); // Red

    // Animation variables
    float hue = 0;

    Snakegame(int boardwidth, int boardheight) {
        this.boardheight = boardheight;
        this.boardwidth = boardwidth;
        setPreferredSize(new Dimension(this.boardwidth, this.boardheight));
        setBackground(new Color(10, 10, 20)); // Dark blue-black background

        Snakehead = new Tile(5, 5);
        Snakebody = new ArrayList<Tile>();

        food = new Tile(10, 10);
        Foodposition();

        gameloop = new Timer(100, this);
        gameloop.start();

        addKeyListener(this);
        setFocusable(true);
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw gradient background
        drawGradientBackground(g2d);

        // Drawing Grid (faint)
        g.setColor(new Color(255, 255, 255, 30));
        for (int i = 0; i < boardwidth / Tilesize; i++) {
            g.drawLine(i * Tilesize, 0, i * Tilesize, boardheight);
            g.drawLine(0, i * Tilesize, boardwidth, i * Tilesize);
        }

        // Draw glowing effect for food
        drawGlowingFood(g2d);

        // drawing Food with gradient
        drawGradientFood(g2d);

        // drawing Snake Body with gradient
        drawGradientSnakeBody(g2d);

        // drawing Snake Head with gradient (special effect)
        drawGradientSnakeHead(g2d);

        // Draw UI Panel
        drawUIPanel(g2d);

        // Game Over message with enhanced UI
        if (gameOver) {
            drawGameOverScreen(g2d);
        }

        // Pause message
        if (isPaused && !gameOver) {
            drawPauseScreen(g2d);
        }

        // Update high score
        if (count > highScore) {
            highScore = count;
        }
    }

    private void drawGradientBackground(Graphics2D g2d) {
        GradientPaint gradient = new GradientPaint(0, 0, new Color(10, 10, 30),
                0, boardheight, new Color(20, 20, 50));
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, boardwidth, boardheight);
    }

    private void drawGlowingFood(Graphics2D g2d) {
        int centerX = food.x * Tilesize + Tilesize / 2;
        int centerY = food.y * Tilesize + Tilesize / 2;
        float[] dist = { 0.0f, 0.5f, 1.0f };
        Color[] colors = { new Color(255, 100, 100, 200), new Color(255, 50, 50, 100), new Color(255, 0, 0, 0) };
        RadialGradientPaint glow = new RadialGradientPaint(centerX, centerY, Tilesize * 1.5f, dist, colors);
        g2d.setPaint(glow);
        g2d.fillOval(centerX - Tilesize, centerY - Tilesize, Tilesize * 2, Tilesize * 2);
    }

    private void drawGradientFood(Graphics2D g2d) {
        // Pulsating effect
        float size = Tilesize + (float) Math.sin(System.currentTimeMillis() * 0.01) * 2;

        GradientPaint foodGradient = new GradientPaint(
                food.x * Tilesize, food.y * Tilesize, foodColor1,
                (food.x + 1) * Tilesize, (food.y + 1) * Tilesize, foodColor2);
        g2d.setPaint(foodGradient);
        g2d.fillRoundRect(food.x * Tilesize, food.y * Tilesize, (int) size, (int) size, 5, 5);

        // Add shine effect
        g2d.setColor(new Color(255, 255, 255, 100));
        g2d.fillOval(food.x * Tilesize + 2, food.y * Tilesize + 2, 5, 5);
    }

    private void drawGradientSnakeBody(Graphics2D g2d) {
        for (int i = 0; i < Snakebody.size(); i++) {
            Tile bodyPart = Snakebody.get(i);

            // Gradient from head to tail
            float ratio = (float) i / Math.max(Snakebody.size(), 1);
            Color startColor = interpolateColor(bodyColor1, bodyColor2, ratio);
            Color endColor = interpolateColor(bodyColor2, bodyColor1, ratio);

            GradientPaint bodyGradient = new GradientPaint(
                    bodyPart.x * Tilesize, bodyPart.y * Tilesize, startColor,
                    (bodyPart.x + 1) * Tilesize, (bodyPart.y + 1) * Tilesize, endColor);
            g2d.setPaint(bodyGradient);
            g2d.fillRoundRect(bodyPart.x * Tilesize, bodyPart.y * Tilesize, Tilesize - 1, Tilesize - 1, 5, 5);

            // Add scale effect
            g2d.setColor(new Color(255, 255, 255, 30));
            g2d.drawOval(bodyPart.x * Tilesize + 5, bodyPart.y * Tilesize + 5, 5, 5);
        }
    }

    private void drawGradientSnakeHead(Graphics2D g2d) {
        // Animated head color
        hue += 0.02f;
        if (hue > 1)
            hue = 0;
        Color animatedColor = Color.getHSBColor(hue, 1, 1);

        GradientPaint headGradient = new GradientPaint(
                Snakehead.x * Tilesize, Snakehead.y * Tilesize, animatedColor,
                (Snakehead.x + 1) * Tilesize, (Snakehead.y + 1) * Tilesize, headColor2);
        g2d.setPaint(headGradient);
        g2d.fillRoundRect(Snakehead.x * Tilesize, Snakehead.y * Tilesize, Tilesize - 1, Tilesize - 1, 10, 10);

        // Draw eyes
        g2d.setColor(Color.WHITE);
        if (velocityX == 1) { // Moving right
            g2d.fillOval(Snakehead.x * Tilesize + 15, Snakehead.y * Tilesize + 5, 4, 4);
            g2d.fillOval(Snakehead.x * Tilesize + 15, Snakehead.y * Tilesize + 15, 4, 4);
        } else if (velocityX == -1) { // Moving left
            g2d.fillOval(Snakehead.x * Tilesize + 5, Snakehead.y * Tilesize + 5, 4, 4);
            g2d.fillOval(Snakehead.x * Tilesize + 5, Snakehead.y * Tilesize + 15, 4, 4);
        } else if (velocityY == -1) { // Moving up
            g2d.fillOval(Snakehead.x * Tilesize + 5, Snakehead.y * Tilesize + 5, 4, 4);
            g2d.fillOval(Snakehead.x * Tilesize + 15, Snakehead.y * Tilesize + 5, 4, 4);
        } else if (velocityY == 1) { // Moving down
            g2d.fillOval(Snakehead.x * Tilesize + 5, Snakehead.y * Tilesize + 15, 4, 4);
            g2d.fillOval(Snakehead.x * Tilesize + 15, Snakehead.y * Tilesize + 15, 4, 4);
        } else { // Stationary
            g2d.fillOval(Snakehead.x * Tilesize + 8, Snakehead.y * Tilesize + 8, 4, 4);
            g2d.fillOval(Snakehead.x * Tilesize + 18, Snakehead.y * Tilesize + 8, 4, 4);
        }

        // Pupils
        g2d.setColor(Color.BLACK);
        if (velocityX == 1) { // Moving right
            g2d.fillOval(Snakehead.x * Tilesize + 17, Snakehead.y * Tilesize + 7, 2, 2);
            g2d.fillOval(Snakehead.x * Tilesize + 17, Snakehead.y * Tilesize + 17, 2, 2);
        } else if (velocityX == -1) { // Moving left
            g2d.fillOval(Snakehead.x * Tilesize + 7, Snakehead.y * Tilesize + 7, 2, 2);
            g2d.fillOval(Snakehead.x * Tilesize + 7, Snakehead.y * Tilesize + 17, 2, 2);
        } else if (velocityY == -1) { // Moving up
            g2d.fillOval(Snakehead.x * Tilesize + 7, Snakehead.y * Tilesize + 7, 2, 2);
            g2d.fillOval(Snakehead.x * Tilesize + 17, Snakehead.y * Tilesize + 7, 2, 2);
        } else if (velocityY == 1) { // Moving down
            g2d.fillOval(Snakehead.x * Tilesize + 7, Snakehead.y * Tilesize + 17, 2, 2);
            g2d.fillOval(Snakehead.x * Tilesize + 17, Snakehead.y * Tilesize + 17, 2, 2);
        } else {
            g2d.fillOval(Snakehead.x * Tilesize + 10, Snakehead.y * Tilesize + 10, 2, 2);
            g2d.fillOval(Snakehead.x * Tilesize + 20, Snakehead.y * Tilesize + 10, 2, 2);
        }
    }

    private void drawUIPanel(Graphics2D g2d) {
        // Semi-transparent panel for UI
        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.fillRoundRect(5, 5, 150, 80, 10, 10);

        // Displaying Scorecard
        g2d.setColor(Color.white);
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        g2d.drawString("Score: " + count, 15, 25);

        g2d.setColor(new Color(255, 215, 0)); // Gold for high score
        g2d.drawString("High Score: " + highScore, 15, 45);

        g2d.setColor(new Color(100, 200, 255)); // Light blue for level
        g2d.drawString("Level: " + level, 15, 65);

        // Level progress bar
        int progress = (foodEaten % 5) * 20;
        g2d.setColor(new Color(255, 255, 255, 50));
        g2d.fillRoundRect(15, 70, 100, 8, 4, 4);
        g2d.setColor(new Color(100, 255, 100));
        g2d.fillRoundRect(15, 70, progress, 8, 4, 4);
    }

    private void drawGameOverScreen(Graphics2D g2d) {
        // Semi-transparent overlay
        g2d.setColor(new Color(0, 0, 0, 200));
        g2d.fillRect(0, 0, boardwidth, boardheight);

        // Game Over text with glow
        g2d.setFont(new Font("Arial", Font.BOLD, 50));
        String gameOverText = "GAME OVER";
        FontMetrics metrics = getFontMetrics(g2d.getFont());

        // Glow effect
        g2d.setColor(new Color(255, 0, 0, 100));
        for (int i = 0; i < 10; i++) {
            g2d.drawString(gameOverText,
                    (boardwidth - metrics.stringWidth(gameOverText)) / 2 + i,
                    boardheight / 2 - 50 + i);
        }

        g2d.setColor(Color.RED);
        g2d.drawString(gameOverText,
                (boardwidth - metrics.stringWidth(gameOverText)) / 2,
                boardheight / 2 - 50);

        // Restart instruction
        g2d.setFont(new Font("Arial", Font.PLAIN, 20));
        g2d.setColor(Color.WHITE);
        String restartText = "Press SPACE to restart";
        metrics = getFontMetrics(g2d.getFont());
        g2d.drawString(restartText,
                (boardwidth - metrics.stringWidth(restartText)) / 2,
                boardheight / 2 + 20);

        // Final score
        String finalScore = "Your Score: " + count;
        g2d.setFont(new Font("Arial", Font.BOLD, 30));
        g2d.setColor(Color.YELLOW);
        metrics = getFontMetrics(g2d.getFont());
        g2d.drawString(finalScore,
                (boardwidth - metrics.stringWidth(finalScore)) / 2,
                boardheight / 2 - 100);
    }

    private void drawPauseScreen(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.fillRect(0, 0, boardwidth, boardheight);

        g2d.setFont(new Font("Arial", Font.BOLD, 40));
        g2d.setColor(Color.WHITE);
        String pauseText = "PAUSED";
        FontMetrics metrics = getFontMetrics(g2d.getFont());
        g2d.drawString(pauseText,
                (boardwidth - metrics.stringWidth(pauseText)) / 2,
                boardheight / 2);

        g2d.setFont(new Font("Arial", Font.PLAIN, 16));
        String continueText = "Press P to continue";
        metrics = getFontMetrics(g2d.getFont());
        g2d.drawString(continueText,
                (boardwidth - metrics.stringWidth(continueText)) / 2,
                boardheight / 2 + 30);
    }

    private Color interpolateColor(Color c1, Color c2, float ratio) {
        int r = (int) (c1.getRed() * (1 - ratio) + c2.getRed() * ratio);
        int g = (int) (c1.getGreen() * (1 - ratio) + c2.getGreen() * ratio);
        int b = (int) (c1.getBlue() * (1 - ratio) + c2.getBlue() * ratio);
        return new Color(r, g, b);
    }

    public void Foodposition() {
        food.x = rand.nextInt(boardwidth / Tilesize);
        food.y = rand.nextInt(boardheight / Tilesize);

        // Make sure food doesn't spawn on snake
        for (Tile bodyPart : Snakebody) {
            if (bodyPart.x == food.x && bodyPart.y == food.y) {
                Foodposition(); // Recursively find new position
                return;
            }
        }

        // Make sure food doesn't spawn on head
        if (Snakehead.x == food.x && Snakehead.y == food.y) {
            Foodposition();
        }
    }

    public boolean collision(Tile tile1, Tile tile2) {
        return tile1.x == tile2.x && tile1.y == tile2.y;
    }

    public void move() {
        // Eat food
        if (collision(Snakehead, food)) {
            Snakebody.add(new Tile(food.x, food.y));
            count++;
            foodEaten++;

            // Check for level up (every 5 foods)
            if (foodEaten % 5 == 0) {
                levelUp();
            }

            Foodposition();
        }

        // Move snake body
        if (Snakebody.size() > 0) {
            // Move body parts from tail to head
            for (int i = Snakebody.size() - 1; i > 0; i--) {
                Tile current = Snakebody.get(i);
                Tile previous = Snakebody.get(i - 1);
                current.x = previous.x;
                current.y = previous.y;
            }
            // Move first body part to old head position
            Snakebody.get(0).x = Snakehead.x;
            Snakebody.get(0).y = Snakehead.y;
        }

        // Move head
        Snakehead.x += velocityX;
        Snakehead.y += velocityY;

        // Check wall collision (with option for wrap-around mode later)
        if (Snakehead.x < 0 || Snakehead.x >= boardwidth / Tilesize ||
                Snakehead.y < 0 || Snakehead.y >= boardheight / Tilesize) {
            gameOver = true;
            gameloop.stop();
        }

        // Check self collision
        for (Tile bodyPart : Snakebody) {
            if (collision(Snakehead, bodyPart)) {
                gameOver = true;
                gameloop.stop();
            }
        }
    }

    public void levelUp() {
        level++;

        // Increase speed (decrease timer delay)
        int newDelay = Math.max(50, 100 - (level * 5)); // Minimum 50ms delay
        gameloop.setDelay(newDelay);

        // Add visual feedback for level up
        System.out.println("Level Up! Now at level " + level + " (Speed: " + newDelay + "ms)");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameOver && !isPaused) {
            move();
            repaint();
        } else {
            repaint(); // Keep repainting for animations
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (gameOver) {
            // Restart game if space is pressed
            if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                resetGame();
            }
            return;
        }

        // Pause functionality
        if (e.getKeyCode() == KeyEvent.VK_P) {
            isPaused = !isPaused;
            repaint();
            return;
        }

        if (!isPaused) {
            if (e.getKeyCode() == KeyEvent.VK_UP && velocityY != 1) {
                velocityX = 0;
                velocityY = -1;
            } else if (e.getKeyCode() == KeyEvent.VK_DOWN && velocityY != -1) {
                velocityX = 0;
                velocityY = 1;
            } else if (e.getKeyCode() == KeyEvent.VK_RIGHT && velocityX != -1) {
                velocityX = 1;
                velocityY = 0;
            } else if (e.getKeyCode() == KeyEvent.VK_LEFT && velocityX != 1) {
                velocityX = -1;
                velocityY = 0;
            }
        }
    }

    public void resetGame() {
        // Reset game state
        Snakehead = new Tile(5, 5);
        Snakebody.clear();
        velocityX = 0;
        velocityY = 0;
        gameOver = false;
        isPaused = false;
        count = 0;
        foodEaten = 0;
        level = 1;
        gameloop.setDelay(100); // Reset to original speed
        Foodposition();
        gameloop.start();
        repaint();
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }
}