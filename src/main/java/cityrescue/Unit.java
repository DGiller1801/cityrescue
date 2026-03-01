package cityrescue;

import cityrescue.enums.IncidentType;
import cityrescue.enums.UnitStatus;
import cityrescue.enums.UnitType;

/**
 * Abstract base class for all emergency units.
 * Subclasses define which incident types they handle and how long they take to resolve.
 */
public abstract class Unit {

    private int id;
    private UnitType type;
    private int homeStationId;
    private int x;
    private int y;
    private UnitStatus status;
    private int assignedIncidentId;
    private int ticksWorked;

    /**
     * Constructs a new Unit.
     *
     * @param id            the unique unit ID
     * @param type          the unit type
     * @param homeStationId the home station ID
     * @param x             starting x-coordinate
     * @param y             starting y-coordinate
     */
    public Unit(int id, UnitType type, int homeStationId, int x, int y) {
        this.id = id;
        this.type = type;
        this.homeStationId = homeStationId;
        this.x = x;
        this.y = y;
        this.status = UnitStatus.IDLE;
        this.assignedIncidentId = -1;
        this.ticksWorked = 0;
    }

    /**
     * Returns whether this unit can handle the given incident type.
     * Must be implemented by subclasses to enforce type compatibility.
     *
     * @param incidentType the incident type
     * @return true if this unit can respond to the given type
     */
    public abstract boolean canHandle(IncidentType incidentType);

    /**
     * Returns how many ticks this unit needs to resolve an incident at the scene.
     * Must be implemented by subclasses.
     *
     * @param severity the incident severity
     * @return number of ticks required at scene
     */
    public abstract int getTicksToResolve(int severity);

    /** @return the unit ID */
    public int getId() {
        return id;
    }

    /** @return the unit type */
    public UnitType getType() {
        return type;
    }

    /** @return the home station ID */
    public int getHomeStationId() {
        return homeStationId;
    }

    /**
     * Sets the home station ID.
     *
     * @param stationId new home station ID
     */
    public void setHomeStationId(int stationId) {
        this.homeStationId = stationId;
    }

    /** @return x-coordinate */
    public int getX() {
        return x;
    }

    /**
     * Sets x-coordinate.
     *
     * @param x new x-coordinate
     */
    public void setX(int x) {
        this.x = x;
    }

    /** @return y-coordinate */
    public int getY() {
        return y;
    }

    /**
     * Sets y-coordinate.
     *
     * @param y new y-coordinate
     */
    public void setY(int y) {
        this.y = y;
    }

    /** @return the current status */
    public UnitStatus getStatus() {
        return status;
    }

    /**
     * Sets the status.
     *
     * @param status new status
     */
    public void setStatus(UnitStatus status) {
        this.status = status;
    }

    /** @return the assigned incident ID, or -1 if none */
    public int getAssignedIncidentId() {
        return assignedIncidentId;
    }

    /**
     * Sets the assigned incident ID.
     *
     * @param incidentId the incident ID, or -1 for none
     */
    public void setAssignedIncidentId(int incidentId) {
        this.assignedIncidentId = incidentId;
    }

    /** @return the number of ticks worked at the current scene */
    public int getTicksWorked() {
        return ticksWorked;
    }

    /**
     * Sets the ticks worked counter.
     *
     * @param ticks ticks worked
     */
    public void setTicksWorked(int ticks) {
        this.ticksWorked = ticks;
    }

    /** Increments the ticks worked counter by one. */
    public void incrementTicksWorked() {
        this.ticksWorked++;
    }

    /**
     * Calculates the Manhattan distance from this unit to the given location.
     *
     * @param tx target x
     * @param ty target y
     * @return Manhattan distance
     */
    public int manhattanDistance(int tx, int ty) {
        return Math.abs(x - tx) + Math.abs(y - ty);
    }

    /**
     * Returns a formatted string representation for viewUnit() and getStatus().
     *
     * @return formatted unit string
     */
    public String toFormattedString() {
        String incStr = (assignedIncidentId == -1) ? "-" : String.valueOf(assignedIncidentId);
        String result = "U#" + id
                + " TYPE=" + type
                + " HOME=" + homeStationId
                + " LOC=(" + x + "," + y + ")"
                + " STATUS=" + status
                + " INCIDENT=" + incStr;
        if (status == UnitStatus.AT_SCENE) {
            result += " WORK=" + ticksWorked;
        }
        return result;
    }
}
