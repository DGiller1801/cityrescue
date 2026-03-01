package cityrescue;

/**
 * Represents an emergency station placed on the city grid.
 * Stations have a name, location, capacity, and track which units are based there.
 */
public class Station {

    private int id;
    private String name;
    private int x;
    private int y;
    private int maxUnits;
    private int unitCount;

    /** Default station capacity. */
    public static final int DEFAULT_CAPACITY = 5;

    /**
     * Constructs a new Station.
     *
     * @param id   the unique station ID
     * @param name the station name
     * @param x    x-coordinate on the grid
     * @param y    y-coordinate on the grid
     */
    public Station(int id, String name, int x, int y) {
        this.id = id;
        this.name = name;
        this.x = x;
        this.y = y;
        this.maxUnits = DEFAULT_CAPACITY;
        this.unitCount = 0;
    }

    /** @return the station ID */
    public int getId() {
        return id;
    }

    /** @return the station name */
    public String getName() {
        return name;
    }

    /** @return x-coordinate */
    public int getX() {
        return x;
    }

    /** @return y-coordinate */
    public int getY() {
        return y;
    }

    /** @return maximum unit capacity */
    public int getMaxUnits() {
        return maxUnits;
    }

    /**
     * Sets the maximum unit capacity.
     *
     * @param maxUnits new capacity
     */
    public void setMaxUnits(int maxUnits) {
        this.maxUnits = maxUnits;
    }

    /** @return current number of units assigned to this station */
    public int getUnitCount() {
        return unitCount;
    }

    /**
     * Sets the current unit count.
     *
     * @param unitCount the new count
     */
    public void setUnitCount(int unitCount) {
        this.unitCount = unitCount;
    }

    /** @return true if the station has room for another unit */
    public boolean hasCapacity() {
        return unitCount < maxUnits;
    }

    /** Increments the unit count by one. */
    public void incrementUnitCount() {
        this.unitCount++;
    }

    /** Decrements the unit count by one. */
    public void decrementUnitCount() {
        this.unitCount--;
    }
}
