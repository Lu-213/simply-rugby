package sokoban;

public class Crate {
    private int x; // abscissa
    private int y; // ordinate
    private boolean isOnTarget; // whether it is at the target position
    private Map currentMap; // associated with the current map

    // Constructor method
    public Crate(int x, int y, Map currentMap) {
        this.x = x;
        this.y = y;
        this.currentMap = currentMap;
        this.isOnTarget = currentMap.isTargetPosition(x, y); // Determine if it is at the target position during initialization
    }

    // Movement method
    public boolean move(Direction dir) {
        int newX = this.x + dir.getDeltaX();
        int newY = this.y + dir.getDeltaY();
        // Depend on the map to verify the validity of the location
        if (currentMap.isPositionValid(newX, newY)) {
            this.x = newX;
            this.y = newY;
            this.isOnTarget = currentMap.isTargetPosition(newX, newY); // Update the target position status
            return true;
        }
        return false;
    }

    // Getter method
    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public boolean isOnTarget() {
        return isOnTarget;
    }
}