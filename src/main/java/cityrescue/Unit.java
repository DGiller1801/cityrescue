package cityrescue;

import cityrescue.enums.IncidentType;
import cityrescue.enums.UnitStatus;
import cityrescue.enums.UnitType;

// Abstract class for emergency units
public abstract class Unit {

    private int id;
    private UnitType type;
    private int homeStationId;
    private int x;
    private int y;
    private UnitStatus status;
    private int assignedIncidentId;
    private int ticksWorked;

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

    // Subclasses override these
    public abstract boolean canHandle(IncidentType incidentType);
    public abstract int getTicksToResolve(int severity);

    public int getId() { return id; }
    public UnitType getType() { return type; }
    public int getHomeStationId() { return homeStationId; }
    public void setHomeStationId(int stationId) { this.homeStationId = stationId; }
    public int getX() { return x; }
    public void setX(int x) { this.x = x; }
    public int getY() { return y; }
    public void setY(int y) { this.y = y; }
    public UnitStatus getStatus() { return status; }
    public void setStatus(UnitStatus status) { this.status = status; }
    public int getAssignedIncidentId() { return assignedIncidentId; }
    public void setAssignedIncidentId(int incidentId) { this.assignedIncidentId = incidentId; }
    public int getTicksWorked() { return ticksWorked; }
    public void setTicksWorked(int ticks) { this.ticksWorked = ticks; }
    public void incrementTicksWorked() { this.ticksWorked++; }

    // Manhattan distance to a target
    public int manhattanDistance(int tx, int ty) {
        return Math.abs(x - tx) + Math.abs(y - ty);
    }

    // Format the unit as a string for output
    public String toFormattedString() {
        String incStr;
        if (assignedIncidentId == -1) {
            incStr = "-";
        } else {
            incStr = "" + assignedIncidentId;
        }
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
