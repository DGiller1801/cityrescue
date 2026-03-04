package cityrescue;

import cityrescue.exceptions.InvalidLocationException;

// Stores the grid and obstacle info
public class CityMap {

    private int width;
    private int height;
    private boolean[][] blocked;

    public CityMap(int width, int height) {
        this.width = width;
        this.height = height;
        this.blocked = new boolean[width][height];
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    // Check if x,y is inside the grid
    public boolean inBounds(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    // Throws exception if out of bounds
    public void validateInBounds(int x, int y) throws InvalidLocationException {
        if (!inBounds(x, y)) {
            throw new InvalidLocationException("Location (" + x + "," + y + ") is out of bounds.");
        }
    }

    public boolean isBlocked(int x, int y) {
        return blocked[x][y];
    }

    public void setBlocked(int x, int y, boolean blocked) {
        this.blocked[x][y] = blocked;
    }

    // Count total obstacles on the grid
    public int countObstacles() {
        int count = 0;
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                if (blocked[i][j]) {
                    count++;
                }
            }
        }
        return count;
    }

    // Check if a cell is in bounds and not blocked
    public boolean isPassable(int x, int y) {
        return inBounds(x, y) && !blocked[x][y];
    }
}
