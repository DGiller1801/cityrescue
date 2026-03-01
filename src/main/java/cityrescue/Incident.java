package cityrescue;

import cityrescue.enums.IncidentStatus;
import cityrescue.enums.IncidentType;

/**
 * Represents an emergency incident reported in the city.
 * Tracks its type, severity, location, lifecycle status, and assigned unit.
 */
public class Incident {

    private int id;
    private IncidentType type;
    private int severity;
    private int x;
    private int y;
    private IncidentStatus status;
    private int assignedUnitId;

    /**
     * Constructs a new Incident.
     *
     * @param id       the unique incident ID
     * @param type     the incident type
     * @param severity the severity (1-5)
     * @param x        x-coordinate
     * @param y        y-coordinate
     */
    public Incident(int id, IncidentType type, int severity, int x, int y) {
        this.id = id;
        this.type = type;
        this.severity = severity;
        this.x = x;
        this.y = y;
        this.status = IncidentStatus.REPORTED;
        this.assignedUnitId = -1;
    }

    /** @return the incident ID */
    public int getId() {
        return id;
    }

    /** @return the incident type */
    public IncidentType getType() {
        return type;
    }

    /** @return the severity level (1-5) */
    public int getSeverity() {
        return severity;
    }

    /**
     * Sets the severity.
     *
     * @param severity new severity (1-5)
     */
    public void setSeverity(int severity) {
        this.severity = severity;
    }

    /** @return x-coordinate */
    public int getX() {
        return x;
    }

    /** @return y-coordinate */
    public int getY() {
        return y;
    }

    /** @return the current status */
    public IncidentStatus getStatus() {
        return status;
    }

    /**
     * Sets the status.
     *
     * @param status new status
     */
    public void setStatus(IncidentStatus status) {
        this.status = status;
    }

    /** @return the assigned unit ID, or -1 if none */
    public int getAssignedUnitId() {
        return assignedUnitId;
    }

    /**
     * Sets the assigned unit ID.
     *
     * @param unitId the unit ID, or -1 for none
     */
    public void setAssignedUnitId(int unitId) {
        this.assignedUnitId = unitId;
    }

    /**
     * Returns a formatted string representation for viewIncident() and getStatus().
     *
     * @return formatted incident string
     */
    public String toFormattedString() {
        String unitStr = (assignedUnitId == -1) ? "-" : String.valueOf(assignedUnitId);
        return "I#" + id
                + " TYPE=" + type
                + " SEV=" + severity
                + " LOC=(" + x + "," + y + ")"
                + " STATUS=" + status
                + " UNIT=" + unitStr;
    }
}
