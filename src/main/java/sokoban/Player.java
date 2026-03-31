package sokoban;

public class Player {
    private String playerName;
    private int currentLevel;
    private int moveCount;

    public Player(String playerName) {
        this.playerName = playerName;
        this.currentLevel = 1;
        this.moveCount = 0;
    }

    public void incrementMoveCount() {
        this.moveCount++;
    }

    public int getMoveCount() {
        return moveCount;
    }

    public void setCurrentLevel(int currentLevel) {
        if (currentLevel >= 1) {
            this.currentLevel = currentLevel;
            this.moveCount = 0; // Reset the number of steps when switching levels
        }
    }

    public int getCurrentLevel() {
        return currentLevel;
    }

    public String getPlayerName() {
        return playerName;
    }
}