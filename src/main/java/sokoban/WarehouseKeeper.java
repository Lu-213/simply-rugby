package sokoban;

public class WarehouseKeeper {
    private int x;
    private int y;
    private Map currentMap;

    public WarehouseKeeper(int x, int y, Map currentMap) {
        this.x = x;
        this.y = y;
        this.currentMap = currentMap;
    }

    public boolean move(Direction dir) {
        try {
            int newX = x + dir.getDeltaX();
            int newY = y + dir.getDeltaY();

            if (!currentMap.isPositionValid(newX, newY)) {
                return false;
            }

            Crate targetCrate = findCrateAt(newX, newY);
            if (targetCrate != null) {
                return pushCrate(dir, targetCrate);
            }

            this.x = newX;
            this.y = newY;
            return true;
        } catch (Exception e) {
            System.err.println("Movement failed：" + e.getMessage());
            return false;
        }
    }

    private boolean pushCrate(Direction dir, Crate crate) {
        int crateNewX = crate.getX() + dir.getDeltaX();
        int crateNewY = crate.getY() + dir.getDeltaY();

        if (!currentMap.isPositionValid(crateNewX, crateNewY)) {
            return false;
        }

        if (findCrateAt(crateNewX, crateNewY) != null) {
            return false;
        }

        return crate.move(dir);
    }

    private Crate findCrateAt(int x, int y) {
        for (Crate crate : currentMap.getCrates()) {
            if (crate.getX() == x && crate.getY() == y) {
                return crate;
            }
        }
        return null;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}