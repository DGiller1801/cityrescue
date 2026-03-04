package cityrescue;

import cityrescue.enums.IncidentStatus;
import cityrescue.enums.IncidentType;

// Stores info about an incident
public class Incident {

    private int id;
    private IncidentType type;
    private int severity;
    private int x;
    private int y;
    private IncidentStatus status;
    private int assignedUnitId;

    public Incident(int id, IncidentType type, int severity, int x, int y) {
        this.id = id;
        this.type = type;
        this.severity = severity;
        this.x = x;
        this.y = y;
        this.status = IncidentStatus.REPORTED;
        this.assignedUnitId = -1; // no unit assigned yet
    }

    public int getId() { return id; }
    public IncidentType getType() { return type; }
    public int getSeverity() { return severity; }
    public void setSeverity(int severity) { this.severity = severity; }
    public int getX() { return x; }
    public int getY() { return y; }
    public IncidentStatus getStatus() { return status; }
    public void setStatus(IncidentStatus status) { this.status = status; }
    public int getAssignedUnitId() { return assignedUnitId; }
    public void setAssignedUnitId(int unitId) { this.assignedUnitId = unitId; }

    // Format the incident as a string for output
    public String toFormattedString() {
        String unitStr;
        if (assignedUnitId == -1) {
            unitStr = "-";
        } else {
            unitStr = "" + assignedUnitId;
        }
        return "I#" + id
                + " TYPE=" + type
                + " SEV=" + severity
                + " LOC=(" + x + "," + y + ")"
                + " STATUS=" + status
                + " UNIT=" + unitStr;
    }
}
