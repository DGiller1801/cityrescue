package cityrescue;

// Represents a station on the map
public class Station {

    private int id;
    private String name;
    private int x;
    private int y;
    private int maxUnits;
    private int unitCount;

    public Station(int id, String name, int x, int y) {
        this.id = id;
        this.name = name;
        this.x = x;
        this.y = y;
        this.maxUnits = 5; // default capacity
        this.unitCount = 0;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getMaxUnits() { return maxUnits; }
    public void setMaxUnits(int maxUnits) { this.maxUnits = maxUnits; }
    public int getUnitCount() { return unitCount; }
    public void setUnitCount(int unitCount) { this.unitCount = unitCount; }

    public boolean hasCapacity() {
        return unitCount < maxUnits;
    }

    public void incrementUnitCount() { this.unitCount++; }
    public void decrementUnitCount() { this.unitCount--; }
}
