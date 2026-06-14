import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class SpaceInvadersGame extends JPanel implements KeyListener, ActionListener {
    private int playerX, playerY;
    private List<Alien> aliens;
    private List<Bullet> bullets;
    private boolean isGameOver;
    private int score;
    
    private JButton restartButton; // Button for restarting the game

    private static final int PLAYER_WIDTH = 50;
    private static final int PLAYER_HEIGHT = 50;
    private static final int ALIEN_WIDTH = 50;
    private static final int ALIEN_HEIGHT = 50;
    private static final int BULLET_WIDTH = 10;
    private static final int BULLET_HEIGHT = 20;
    private static final int MOVEMENT_SPEED = 20;
    private static final int ALIEN_SPEED = 2;
    private static final int BULLET_SPEED = 5;

    public SpaceInvadersGame() {
        // Initialize the game state and components
        initializeComponents();
        resetGame();
    }

    private void initializeComponents() {
        // Set layout and initialize components
        setLayout(new BorderLayout()); // Use BorderLayout to manage components
        
        // Initialize the restart button
        restartButton = new JButton("Restart");
        restartButton.addActionListener(e -> resetGame());
        restartButton.setVisible(false); // Hide button initially

        // Create a panel to hold the button
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(restartButton);

        // Add the button panel to the main panel
        add(buttonPanel, BorderLayout.SOUTH);
        
        Timer timer = new Timer(15, this);
        timer.start();

        addKeyListener(this);
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
    }

    private void resetGame() {
        playerX = 300;
        playerY = 480;
        isGameOver = false;
        score = 0;
        aliens = new ArrayList<>();
        bullets = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            aliens.add(new Alien(i * 100, 0));
        }
        restartButton.setVisible(false); // Hide button when game resets
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        drawBackground(g);
        drawPlayer(g);
        drawAliens(g);
        drawBullets(g);
        drawScore(g);
        if (isGameOver) {
            drawGameOver(g);
            restartButton.setVisible(true); // Show button when game is over
        }
    }

    private void drawBackground(Graphics g) {
        g.setColor(Color.black);
        g.fillRect(0, 0, getWidth(), getHeight());
    }

    private void drawPlayer(Graphics g) {
        g.setColor(Color.blue);
        g.fillRect(playerX, playerY, PLAYER_WIDTH, PLAYER_HEIGHT);
    }

    private void drawAliens(Graphics g) {
        g.setColor(Color.green);
        for (Alien alien : aliens) {
            g.fillRect(alien.x, alien.y, ALIEN_WIDTH, ALIEN_HEIGHT);
        }
    }

    private void drawBullets(Graphics g) {
        g.setColor(Color.red);
        for (Bullet bullet : bullets) {
            g.fillRect(bullet.x, bullet.y, BULLET_WIDTH, BULLET_HEIGHT);
        }
    }

    private void drawScore(Graphics g) {
        g.setColor(Color.white);
        g.setFont(new Font("Arial", Font.PLAIN, 20));
        g.drawString("Score: " + score, 10, 30);
    }

    private void drawGameOver(Graphics g) {
        g.setFont(new Font("Arial", Font.PLAIN, 50));
        g.drawString("Game Over", 300, 300);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!isGameOver) {
            updateAliens();
            updateBullets();
            checkCollisions();
            removeOffScreenObjects();
            spawnNewAliensIfNeeded();
            repaint();
        }
    }

    private void updateAliens() {
        for (Alien alien : aliens) {
            alien.y += ALIEN_SPEED;
        }
    }

    private void updateBullets() {
        for (Bullet bullet : bullets) {
            bullet.y -= BULLET_SPEED;
        }
    }

    private void removeOffScreenObjects() {
        aliens.removeIf(alien -> alien.y > getHeight());
        bullets.removeIf(bullet -> bullet.y < 0);
    }

    private void spawnNewAliensIfNeeded() {
        if (aliens.isEmpty()) {
            for (int i = 0; i < 6; i++) {
                aliens.add(new Alien(i * 100, 0));
            }
        }
    }

    private void checkCollisions() {
        for (Alien alien : new ArrayList<>(aliens)) {
            for (Bullet bullet : new ArrayList<>(bullets)) {
                if (alien.getBounds().intersects(bullet.getBounds())) {
                    aliens.remove(alien);
                    bullets.remove(bullet);
                    score += 10;
                    break; // Exit loop after removing the bullet
                }
            }

            if (alien.getBounds().intersects(new Rectangle(playerX, playerY, PLAYER_WIDTH, PLAYER_HEIGHT))) {
                isGameOver = true;
                break; // Exit loop after game over
            }
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_LEFT && playerX > 0) {
            playerX -= MOVEMENT_SPEED;
        }
        if (key == KeyEvent.VK_RIGHT && playerX < getWidth() - PLAYER_WIDTH) {
            playerX += MOVEMENT_SPEED;
        }
        if (key == KeyEvent.VK_SPACE) {
            if (isGameOver) {
                resetGame();
            } else {
                bullets.add(new Bullet(playerX + (PLAYER_WIDTH / 2) - (BULLET_WIDTH / 2), playerY));
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {}

    public static void main(String[] args) {
        JFrame frame = new JFrame("Space Invaders");
        SpaceInvadersGame game = new SpaceInvadersGame();
        frame.add(game);
        frame.setSize(800, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    private class Alien {
        int x, y;

        Alien(int x, int y) {
            this.x = x;
            this.y = y;
        }

        Rectangle getBounds() {
            return new Rectangle(x, y, ALIEN_WIDTH, ALIEN_HEIGHT);
        }
    }

    private class Bullet {
        int x, y;

        Bullet(int x, int y) {
            this.x = x;
            this.y = y;
        }

        Rectangle getBounds() {
            return new Rectangle(x, y, BULLET_WIDTH, BULLET_HEIGHT);
        }
    }
}
