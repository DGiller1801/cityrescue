package cityrescue;

import cityrescue.exceptions.InvalidLocationException;

/**
 * Represents the 2D grid city map with obstacle tracking.
 * Coordinates are 0-based: (x, y) where 0 &lt;= x &lt; width and 0 &lt;= y &lt; height.
 */
public class CityMap {

    private int width;
    private int height;
    private boolean[][] blocked;

    /**
     * Constructs a new CityMap with the given dimensions.
     *
     * @param width  the grid width (must be &gt; 0)
     * @param height the grid height (must be &gt; 0)
     */
    public CityMap(int width, int height) {
        this.width = width;
        this.height = height;
        this.blocked = new boolean[width][height];
    }

    /** @return the grid width */
    public int getWidth() {
        return width;
    }

    /** @return the grid height */
    public int getHeight() {
        return height;
    }

    /**
     * Checks whether a location is within grid bounds.
     *
     * @param x x-coordinate
     * @param y y-coordinate
     * @return true if in bounds
     */
    public boolean inBounds(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    /**
     * Validates that a location is in bounds, throwing if not.
     *
     * @param x x-coordinate
     * @param y y-coordinate
     * @throws InvalidLocationException if out of bounds
     */
    public void validateInBounds(int x, int y) throws InvalidLocationException {
        if (!inBounds(x, y)) {
            throw new InvalidLocationException("Location (" + x + "," + y
                    + ") is out of bounds for grid " + width + "x" + height);
        }
    }

    /**
     * Checks whether a cell is blocked.
     *
     * @param x x-coordinate
     * @param y y-coordinate
     * @return true if the cell is blocked
     */
    public boolean isBlocked(int x, int y) {
        return blocked[x][y];
    }

    /**
     * Sets the blocked state of a cell.
     *
     * @param x       x-coordinate
     * @param y       y-coordinate
     * @param blocked true to block, false to unblock
     */
    public void setBlocked(int x, int y, boolean blocked) {
        this.blocked[x][y] = blocked;
    }

    /**
     * Counts the total number of obstacle cells.
     *
     * @return obstacle count
     */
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

    /**
     * Checks whether a cell is passable (in bounds and not blocked).
     *
     * @param x x-coordinate
     * @param y y-coordinate
     * @return true if passable
     */
    public boolean isPassable(int x, int y) {
        return inBounds(x, y) && !blocked[x][y];
    }
}
