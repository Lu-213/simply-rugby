package sokoban;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class SokobanGUI extends JFrame {
    private static final int BLOCK_SIZE = 40; // Pixel size of each grid cell

    // Game core logic objects
    private Player player;
    private Map currentMap;
    private WarehouseKeeper keeper;

    // UI components
    private GamePanel gamePanel;
    private JLabel statusLabel;

    /**
     * Level selection window
     */
    private class LevelSelectWindow extends JFrame {
        public LevelSelectWindow() {
            super("Select Level");
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setSize(400, 300);
            setLocationRelativeTo(null);
            setLayout(new GridLayout(3, 2, 20, 20));
            setResizable(false);

            // Add 5 level buttons
            for (int i = 1; i <= 5; i++) {
                int level = i;
                JButton btn = new JButton("Level " + i + " (" + getDifficultyDesc(i) + ")");
                btn.setFont(new Font("Arial", Font.PLAIN, 16));
                btn.addActionListener(e -> {
                    startNewLevel(level);
                    player.setCurrentLevel(level);
                    // Adapt to map size
                    gamePanel.setPreferredSize(new Dimension(
                            currentMap.getWidth() * BLOCK_SIZE,
                            currentMap.getHeight() * BLOCK_SIZE
                    ));
                    SokobanGUI.this.pack();
                    dispose();
                    SokobanGUI.this.setVisible(true);
                    gamePanel.requestFocusInWindow();
                });
                add(btn);
            }

            // Exit button
            JButton exitBtn = new JButton("Exit Game");
            exitBtn.setFont(new Font("Arial", Font.PLAIN, 16));
            exitBtn.addActionListener(e -> System.exit(0));
            add(exitBtn);
        }

        // Helper method for difficulty description
        private String getDifficultyDesc(int level) {
            String[] desc = {"Easy", "Simple", "Medium", "Hard", "Expert"};
            return desc[level - 1];
        }
    }

    /**
     * Constructor: Initialize GUI and game
     */
    public SokobanGUI() {
        super("Sokoban");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // 1. Initialize player
        player = new Player("Player1");

        // 2. Create game panel
        gamePanel = new GamePanel();
        add(gamePanel, BorderLayout.CENTER);

        // 3. Create status bar
        statusLabel = new JLabel(" Steps: 0 | Level: 1 ");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        add(statusLabel, BorderLayout.SOUTH);

        // 4. Add key listener
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKeyPress(e);
            }
        });

        // 5. Initial window settings
        setLocationRelativeTo(null);
        setResizable(false);

        // 6. Show level selection window
        LevelSelectWindow selectWindow = new LevelSelectWindow();
        selectWindow.setVisible(true);
    }

    /**
     * Start a new level (Full level correction: Number of boxes = Number of targets)
     */
    private void startNewLevel(int levelNumber) {
        switch (levelNumber) {
            // Level 1: 2 boxes -> 2 targets (Easy)
            case 1:
                currentMap = new Map(1, 8, 6);
                int[][] layout1 = {
                        {1,1,1,1,1,1,1,1},
                        {1,0,0,0,0,0,0,1},
                        {1,0,0,0,0,0,0,1},
                        {1,0,0,2,2,0,0,1}, // 2 targets
                        {1,0,0,0,0,0,0,1},
                        {1,1,1,1,1,1,1,1}
                };
                currentMap.loadLayout(layout1);
                keeper = new WarehouseKeeper(1, 1, currentMap);
                currentMap.addCrate(new Crate(2, 3, currentMap)); // Box 1
                currentMap.addCrate(new Crate(4, 3, currentMap)); // Box 2
                break;

            // Level 2: 3 boxes -> 3 targets (Simple)
            case 2:
                currentMap = new Map(2, 8, 6);
                int[][] layout2 = {
                        {1,1,1,1,1,1,1,1},
                        {1,0,0,1,0,0,0,1},
                        {1,0,2,2,2,0,0,1}, // 3 targets
                        {1,0,1,0,0,0,0,1},
                        {1,0,0,0,0,0,0,1},
                        {1,1,1,1,1,1,1,1}
                };
                currentMap.loadLayout(layout2);
                keeper = new WarehouseKeeper(1, 1, currentMap);
                currentMap.addCrate(new Crate(2, 2, currentMap)); // Box 1
                currentMap.addCrate(new Crate(3, 3, currentMap)); // Box 2
                currentMap.addCrate(new Crate(4, 3, currentMap)); // Box 3
                break;

            // Level 3: 4 boxes -> 4 targets (Medium)
            case 3:
                currentMap = new Map(3, 10, 8);
                int[][] layout3 = {
                        {1,1,1,1,1,1,1,1,1,1},
                        {1,0,0,0,0,0,0,0,0,1},
                        {1,0,1,1,0,0,1,1,0,1},
                        {1,0,0,2,2,2,2,0,0,1}, // 4 targets
                        {1,0,1,0,0,0,0,1,0,1},
                        {1,0,1,0,0,0,0,1,0,1},
                        {1,0,0,0,0,0,0,0,0,1},
                        {1,1,1,1,1,1,1,1,1,1}
                };
                currentMap.loadLayout(layout3);
                keeper = new WarehouseKeeper(1, 1, currentMap);
                currentMap.addCrate(new Crate(2, 3, currentMap)); // Box 1
                currentMap.addCrate(new Crate(3, 4, currentMap)); // Box 2
                currentMap.addCrate(new Crate(4, 4, currentMap)); // Box 3
                currentMap.addCrate(new Crate(5, 3, currentMap)); // Box 4
                break;

            // Level 4: 5 boxes -> 5 targets (Hard difficulty, compliant with documentation constraints)
            case 4:
                currentMap = new Map(4, 10, 8); // Map size: 10 columns x 8 rows (as per "2D grid" requirement)
                // Map layout: 0=empty, 1=wall (obstacle), 2=target (Diamond)
                int[][] layout4 = {
                        {1,1,1,1,1,1,1,1,1,1}, // Top wall
                        {1,0,0,0,0,1,0,0,0,1}, // Upper section: left open + middle vertical wall
                        {1,0,0,0,0,1,0,0,0,1}, // Upper section: passage + middle vertical wall
                        {1,0,0,2,2,1,2,2,2,1}, // Target area: 5 scattered targets (to avoid simplicity)
                        {1,0,0,0,0,0,0,0,0,1}, // Middle section: all empty (transition space, no walls)
                        {1,0,0,0,0,1,0,0,0,1}, // Lower section: left open + middle wall (transition)
                        {1,0,0,0,0,1,0,0,0,1}, // Lower section: left open + middle wall (transition)
                        {1,1,1,1,1,1,1,1,1,1}  // Bottom wall
                };
                currentMap.loadLayout(layout4);
                // Keeper starting position: (1,1) in the left open area, free to navigate to all boxes
                keeper = new WarehouseKeeper(1, 1, currentMap);
                // Box starting positions: all in empty areas (0), away from corners/walls, no overlaps
                currentMap.addCrate(new Crate(2, 2, currentMap)); // Top-left open area
                currentMap.addCrate(new Crate(3, 2, currentMap)); // Top-left open area (adjacent but not blocking)
                currentMap.addCrate(new Crate(2, 4, currentMap)); // Bottom-left transition area
                currentMap.addCrate(new Crate(3, 4, currentMap)); // Bottom-left transition area (adjacent but not blocking)
                currentMap.addCrate(new Crate(4, 4, currentMap)); // Bottom-left transition area (adjacent but not blocking)
                break;

            case 5:
                currentMap = new Map(5, 12, 10);
                int[][] layout5 = {
                        {1,1,1,1,1,1,1,1,1,1,1,1},
                        {1,0,0,0,1,1,0,0,0,0,0,1},
                        {1,0,0,0,0,1,0,1,1,0,0,1},
                        {1,0,1,2,0,1,0,1,2,0,0,1},
                        {1,0,0,2,0,0,0,0,2,2,1,1},
                        {1,1,1,2,0,0,0,0,0,0,0,1},
                        {1,0,0,0,0,0,1,0,1,1,0,1},
                        {1,0,0,0,1,0,0,0,1,0,0,1},
                        {1,0,0,0,1,1,1,0,0,0,0,1},
                        {1,1,1,1,1,1,1,1,1,1,1,1}
                };
                currentMap.loadLayout(layout5);
                keeper = new WarehouseKeeper(1, 1, currentMap);
                currentMap.addCrate(new Crate(2, 2, currentMap));
                currentMap.addCrate(new Crate(3, 3, currentMap));
                currentMap.addCrate(new Crate(4, 4, currentMap));
                currentMap.addCrate(new Crate(5, 4, currentMap));
                currentMap.addCrate(new Crate(6, 5, currentMap));
                currentMap.addCrate(new Crate(2, 6, currentMap));
                break;

            // Completed all levels
            default:
                JOptionPane.showMessageDialog(this, "Congratulations! You have completed all 5 levels!", "Game Over", JOptionPane.INFORMATION_MESSAGE);
                System.exit(0);
        }
    }

    /**
     * Handle keyboard input
     */
    private void handleKeyPress(KeyEvent e) {
        if (keeper == null || currentMap == null) return;

        boolean moved = false;
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP:
                moved = keeper.move(Direction.UP);
                break;
            case KeyEvent.VK_DOWN:
                moved = keeper.move(Direction.DOWN);
                break;
            case KeyEvent.VK_LEFT:
                moved = keeper.move(Direction.LEFT);
                break;
            case KeyEvent.VK_RIGHT:
                moved = keeper.move(Direction.RIGHT);
                break;
        }

        if (moved) {
            player.incrementMoveCount();
            updateStatus();
            gamePanel.repaint();

            if (isLevelCompleted()) {
                JOptionPane.showMessageDialog(this, "Level " + player.getCurrentLevel() + " completed!\nTotal steps: " + player.getMoveCount(), "Congratulations", JOptionPane.INFORMATION_MESSAGE);
                int nextLevel = player.getCurrentLevel() + 1;
                player.setCurrentLevel(nextLevel);
                startNewLevel(nextLevel);
                gamePanel.setPreferredSize(new Dimension(
                        currentMap.getWidth() * BLOCK_SIZE,
                        currentMap.getHeight() * BLOCK_SIZE
                ));
                updateStatus();
                pack();
                gamePanel.repaint();
            }
        }
    }

    /**
     * Check if the level is completed (all boxes on targets)
     */
    private boolean isLevelCompleted() {
        for (Crate crate : currentMap.getCrates()) {
            if (!crate.isOnTarget()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Update the status bar
     */
    private void updateStatus() {
        statusLabel.setText(" Steps: " + player.getMoveCount() + " | Level: " + player.getCurrentLevel() + " ");
    }

    /**
     * Game panel (drawing logic)
     */
    private class GamePanel extends JPanel {
        public GamePanel() {
            addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    handleKeyPress(e);
                }
            });
            setFocusable(true);
            setBackground(Color.LIGHT_GRAY);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (currentMap == null) return;

            // Draw map grid
            for (int y = 0; y < currentMap.getHeight(); y++) {
                for (int x = 0; x < currentMap.getWidth(); x++) {
                    int pixelX = x * BLOCK_SIZE;
                    int pixelY = y * BLOCK_SIZE;

                    // Cell background and border
                    g.setColor(Color.LIGHT_GRAY);
                    g.fillRect(pixelX, pixelY, BLOCK_SIZE, BLOCK_SIZE);
                    g.setColor(Color.GRAY);
                    g.drawRect(pixelX, pixelY, BLOCK_SIZE, BLOCK_SIZE);

                    // Draw walls (blue)
                    if (currentMap.getValueAt(x, y) == 1) {
                        g.setColor(Color.BLUE);
                        g.fillRect(pixelX, pixelY, BLOCK_SIZE, BLOCK_SIZE);
                    }
                    // Draw targets (yellow circles)
                    else if (currentMap.getValueAt(x, y) == 2) {
                        g.setColor(Color.YELLOW);
                        g.fillOval(pixelX + 5, pixelY + 5, BLOCK_SIZE - 10, BLOCK_SIZE - 10);
                    }
                }
            }

            // Draw boxes (orange/green)
            for (Crate crate : currentMap.getCrates()) {
                int pixelX = crate.getX() * BLOCK_SIZE;
                int pixelY = crate.getY() * BLOCK_SIZE;
                g.setColor(crate.isOnTarget() ? Color.GREEN : Color.ORANGE);
                g.fill3DRect(pixelX + 2, pixelY + 2, BLOCK_SIZE - 4, BLOCK_SIZE - 4, true);
            }

            // Draw keeper (red circle)
            int keeperX = keeper.getX() * BLOCK_SIZE;
            int keeperY = keeper.getY() * BLOCK_SIZE;
            g.setColor(Color.RED);
            g.fillOval(keeperX + 5, keeperY + 5, BLOCK_SIZE - 10, BLOCK_SIZE - 10);
        }
    }

    /**
     * Program entry point
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SokobanGUI());
    }
}