package sokoban;

public enum Direction {
    // Corrected coordinate changes
    // On the screen, moving upward means the Y coordinate decreases by 1
    UP(0, -1),
    // On the screen, moving downward means the Y coordinate increases by 1
    DOWN(0, 1),
    // On the screen, moving leftward means the X coordinate decreases by 1
    LEFT(-1, 0),
    // On the screen, moving rightward means the X coordinate increases by 1
    RIGHT(1, 0);

    private final int deltaX; // X coordinate change amount
    private final int deltaY; // Y coordinate change amount

    Direction(int deltaX, int deltaY) {
        this.deltaX = deltaX;
        this.deltaY = deltaY;
    }

    public int getDeltaX() {
        return deltaX;
    }

    public int getDeltaY() {
        return deltaY;
    }
}