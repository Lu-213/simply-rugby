package sokoban;

import java.util.ArrayList;
import java.util.List;

public class Map {
    private int level;
    private int[][] grid; // 0: Empty, 1: Wall, 2: Target Point
    private int width;
    private int height;
    private List<Crate> crates;

    public Map(int level, int width, int height) {
        this.level = level;
        this.width = width;
        this.height = height;
        this.crates = new ArrayList<>();
        this.grid = new int[height][width];
    }

    public void loadLayout(int[][] layout) {
        if (layout.length != height || layout[0].length != width) {
            throw new IllegalArgumentException("The layout size does not match the map size");
        }
        this.grid = layout;
    }

    public boolean isPositionValid(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) return false;
        return grid[y][x] != 1; // 1 represents a wall
    }

    public boolean isTargetPosition(int x, int y) {
        return grid[y][x] == 2;
    }

    public int getValueAt(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height)
            return 1; // Areas outside the map boundaries are considered walls
        return grid[y][x];
    }

    public void addCrate(Crate crate) {
        if (crate != null) {
            crates.add(crate);
        }
    }

    public List<Crate> getCrates() {
        return new ArrayList<>(crates);
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}