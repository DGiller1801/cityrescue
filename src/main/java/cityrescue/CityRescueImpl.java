package cityrescue;

import cityrescue.enums.*;
import cityrescue.exceptions.*;

/**
 * Full implementation of the CityRescue emergency dispatch simulator.
 * <p>
 * This class manages a 2D grid city map with stations, emergency units, and
 * incidents. It processes dispatch and tick operations deterministically,
 * following the tie-break and ordering rules from the specification.
 * </p>
 *
 * @author [Your Name]
 */
public class CityRescueImpl implements CityRescue {

    // ── Constants ──
    /** Maximum number of stations allowed. */
    private static final int MAX_STATIONS = 20;
    /** Maximum number of units allowed. */
    private static final int MAX_UNITS = 50;
    /** Maximum number of incidents allowed. */
    private static final int MAX_INCIDENTS = 200;

    // ── Fields ──
    private CityMap map;

    private Station[] stations;
    private int stationCount;
    private int nextStationId;

    private Unit[] units;
    private int unitCount;
    private int nextUnitId;

    private Incident[] incidents;
    private int incidentCount;
    private int nextIncidentId;

    private int currentTick;

    // ═══════════════════════════════════════════════════════════════════════
    // 1. INITIALISE
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * {@inheritDoc}
     */
    @Override
    public void initialise(int width, int height) throws InvalidGridException {
        if (width <= 0 || height <= 0) {
            throw new InvalidGridException("Grid dimensions must be positive. Got: "
                    + width + "x" + height);
        }

        this.map = new CityMap(width, height);

        this.stations = new Station[MAX_STATIONS];
        this.stationCount = 0;
        this.nextStationId = 1;

        this.units = new Unit[MAX_UNITS];
        this.unitCount = 0;
        this.nextUnitId = 1;

        this.incidents = new Incident[MAX_INCIDENTS];
        this.incidentCount = 0;
        this.nextIncidentId = 1;

        this.currentTick = 0;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 2. GET GRID SIZE
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * {@inheritDoc}
     */
    @Override
    public int[] getGridSize() {
        return new int[]{map.getWidth(), map.getHeight()};
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 3. ADD OBSTACLE
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * {@inheritDoc}
     */
    @Override
    public void addObstacle(int x, int y) throws InvalidLocationException {
        map.validateInBounds(x, y);
        map.setBlocked(x, y, true);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 4. REMOVE OBSTACLE
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * {@inheritDoc}
     */
    @Override
    public void removeObstacle(int x, int y) throws InvalidLocationException {
        map.validateInBounds(x, y);
        map.setBlocked(x, y, false);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 5. ADD STATION
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * {@inheritDoc}
     */
    @Override
    public int addStation(String name, int x, int y)
            throws InvalidNameException, InvalidLocationException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidNameException("Station name must not be blank.");
        }
        map.validateInBounds(x, y);
        if (map.isBlocked(x, y)) {
            throw new InvalidLocationException("Cannot place station on a blocked cell ("
                    + x + "," + y + ").");
        }
        if (stationCount >= MAX_STATIONS) {
            throw new InvalidLocationException("Maximum station limit reached ("
                    + MAX_STATIONS + ").");
        }

        Station s = new Station(nextStationId, name, x, y);
        stations[stationCount++] = s;
        return nextStationId++;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 6. REMOVE STATION
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * {@inheritDoc}
     */
    @Override
    public void removeStation(int stationId)
            throws IDNotRecognisedException, IllegalStateException {
        int idx = findStationIndex(stationId);
        if (idx == -1) {
            throw new IDNotRecognisedException("Station ID " + stationId + " not found.");
        }
        if (stations[idx].getUnitCount() > 0) {
            throw new IllegalStateException("Station " + stationId
                    + " still has units assigned.");
        }

        // Remove by shifting array
        for (int i = idx; i < stationCount - 1; i++) {
            stations[i] = stations[i + 1];
        }
        stations[--stationCount] = null;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 7. SET STATION CAPACITY
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * {@inheritDoc}
     */
    @Override
    public void setStationCapacity(int stationId, int maxUnits)
            throws IDNotRecognisedException, InvalidCapacityException {
        int idx = findStationIndex(stationId);
        if (idx == -1) {
            throw new IDNotRecognisedException("Station ID " + stationId + " not found.");
        }
        if (maxUnits <= 0) {
            throw new InvalidCapacityException("Capacity must be > 0. Got: " + maxUnits);
        }
        if (maxUnits < stations[idx].getUnitCount()) {
            throw new InvalidCapacityException("Capacity " + maxUnits
                    + " is less than current unit count " + stations[idx].getUnitCount());
        }
        stations[idx].setMaxUnits(maxUnits);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 8. GET STATION IDS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * {@inheritDoc}
     */
    @Override
    public int[] getStationIds() {
        int[] ids = new int[stationCount];
        for (int i = 0; i < stationCount; i++) {
            ids[i] = stations[i].getId();
        }
        sortAscending(ids);
        return ids;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 9. ADD UNIT
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * {@inheritDoc}
     */
    @Override
    public int addUnit(int stationId, UnitType type)
            throws IDNotRecognisedException, InvalidUnitException, IllegalStateException {
        int sIdx = findStationIndex(stationId);
        if (sIdx == -1) {
            throw new IDNotRecognisedException("Station ID " + stationId + " not found.");
        }
        if (type == null) {
            throw new InvalidUnitException("Unit type must not be null.");
        }
        if (!stations[sIdx].hasCapacity()) {
            throw new IllegalStateException("Station " + stationId + " is at full capacity.");
        }
        if (unitCount >= MAX_UNITS) {
            throw new IllegalStateException("Maximum unit limit reached (" + MAX_UNITS + ").");
        }

        Station s = stations[sIdx];
        Unit u;
        switch (type) {
            case AMBULANCE:
                u = new Ambulance(nextUnitId, stationId, s.getX(), s.getY());
                break;
            case FIRE_ENGINE:
                u = new FireEngine(nextUnitId, stationId, s.getX(), s.getY());
                break;
            case POLICE_CAR:
                u = new PoliceCar(nextUnitId, stationId, s.getX(), s.getY());
                break;
            default:
                throw new InvalidUnitException("Unknown unit type: " + type);
        }

        units[unitCount++] = u;
        s.incrementUnitCount();
        return nextUnitId++;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 10. DECOMMISSION UNIT
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * {@inheritDoc}
     */
    @Override
    public void decommissionUnit(int unitId)
            throws IDNotRecognisedException, IllegalStateException {
        int idx = findUnitIndex(unitId);
        if (idx == -1) {
            throw new IDNotRecognisedException("Unit ID " + unitId + " not found.");
        }
        UnitStatus status = units[idx].getStatus();
        if (status == UnitStatus.EN_ROUTE || status == UnitStatus.AT_SCENE) {
            throw new IllegalStateException("Cannot decommission unit " + unitId
                    + " while " + status);
        }

        // Decrement the home station's unit count
        int homeId = units[idx].getHomeStationId();
        int sIdx = findStationIndex(homeId);
        if (sIdx != -1) {
            stations[sIdx].decrementUnitCount();
        }

        // Remove by shifting
        for (int i = idx; i < unitCount - 1; i++) {
            units[i] = units[i + 1];
        }
        units[--unitCount] = null;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 11. TRANSFER UNIT
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * {@inheritDoc}
     */
    @Override
    public void transferUnit(int unitId, int newStationId)
            throws IDNotRecognisedException, IllegalStateException {
        int uIdx = findUnitIndex(unitId);
        if (uIdx == -1) {
            throw new IDNotRecognisedException("Unit ID " + unitId + " not found.");
        }
        int sIdx = findStationIndex(newStationId);
        if (sIdx == -1) {
            throw new IDNotRecognisedException("Station ID " + newStationId + " not found.");
        }
        if (units[uIdx].getStatus() != UnitStatus.IDLE) {
            throw new IllegalStateException("Unit " + unitId
                    + " must be IDLE to transfer. Currently: " + units[uIdx].getStatus());
        }
        if (!stations[sIdx].hasCapacity()) {
            throw new IllegalStateException("Destination station " + newStationId
                    + " has no capacity.");
        }

        // Decrement old station count
        int oldStationId = units[uIdx].getHomeStationId();
        int oldSIdx = findStationIndex(oldStationId);
        if (oldSIdx != -1) {
            stations[oldSIdx].decrementUnitCount();
        }

        // Update unit
        units[uIdx].setHomeStationId(newStationId);
        units[uIdx].setX(stations[sIdx].getX());
        units[uIdx].setY(stations[sIdx].getY());

        // Increment new station count
        stations[sIdx].incrementUnitCount();
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 12. SET UNIT OUT OF SERVICE
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * {@inheritDoc}
     */
    @Override
    public void setUnitOutOfService(int unitId, boolean outOfService)
            throws IDNotRecognisedException, IllegalStateException {
        int idx = findUnitIndex(unitId);
        if (idx == -1) {
            throw new IDNotRecognisedException("Unit ID " + unitId + " not found.");
        }
        if (outOfService) {
            if (units[idx].getStatus() != UnitStatus.IDLE) {
                throw new IllegalStateException("Unit " + unitId
                        + " must be IDLE to set OUT_OF_SERVICE. Currently: "
                        + units[idx].getStatus());
            }
            units[idx].setStatus(UnitStatus.OUT_OF_SERVICE);
        } else {
            units[idx].setStatus(UnitStatus.IDLE);
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 13. GET UNIT IDS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * {@inheritDoc}
     */
    @Override
    public int[] getUnitIds() {
        int[] ids = new int[unitCount];
        for (int i = 0; i < unitCount; i++) {
            ids[i] = units[i].getId();
        }
        sortAscending(ids);
        return ids;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 14. VIEW UNIT
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * {@inheritDoc}
     */
    @Override
    public String viewUnit(int unitId) throws IDNotRecognisedException {
        int idx = findUnitIndex(unitId);
        if (idx == -1) {
            throw new IDNotRecognisedException("Unit ID " + unitId + " not found.");
        }
        return units[idx].toFormattedString();
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 15. REPORT INCIDENT
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * {@inheritDoc}
     */
    @Override
    public int reportIncident(IncidentType type, int severity, int x, int y)
            throws InvalidSeverityException, InvalidLocationException {
        if (type == null) {
            throw new InvalidSeverityException("Incident type must not be null.");
        }
        if (severity < 1 || severity > 5) {
            throw new InvalidSeverityException("Severity must be 1-5. Got: " + severity);
        }
        map.validateInBounds(x, y);
        if (map.isBlocked(x, y)) {
            throw new InvalidLocationException("Cannot report incident on a blocked cell ("
                    + x + "," + y + ").");
        }
        if (incidentCount >= MAX_INCIDENTS) {
            throw new InvalidLocationException("Maximum incident limit reached ("
                    + MAX_INCIDENTS + ").");
        }

        Incident inc = new Incident(nextIncidentId, type, severity, x, y);
        incidents[incidentCount++] = inc;
        return nextIncidentId++;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 16. CANCEL INCIDENT
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * {@inheritDoc}
     */
    @Override
    public void cancelIncident(int incidentId)
            throws IDNotRecognisedException, IllegalStateException {
        int idx = findIncidentIndex(incidentId);
        if (idx == -1) {
            throw new IDNotRecognisedException("Incident ID " + incidentId + " not found.");
        }
        Incident inc = incidents[idx];
        IncidentStatus st = inc.getStatus();
        if (st != IncidentStatus.REPORTED && st != IncidentStatus.DISPATCHED) {
            throw new IllegalStateException("Incident " + incidentId
                    + " cannot be cancelled in state " + st);
        }

        // If DISPATCHED, release the assigned unit
        if (st == IncidentStatus.DISPATCHED) {
            int uIdx = findUnitIndex(inc.getAssignedUnitId());
            if (uIdx != -1) {
                units[uIdx].setStatus(UnitStatus.IDLE);
                units[uIdx].setAssignedIncidentId(-1);
            }
        }

        inc.setStatus(IncidentStatus.CANCELLED);
        inc.setAssignedUnitId(-1);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 17. ESCALATE INCIDENT
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * {@inheritDoc}
     */
    @Override
    public void escalateIncident(int incidentId, int newSeverity)
            throws IDNotRecognisedException, InvalidSeverityException, IllegalStateException {
        int idx = findIncidentIndex(incidentId);
        if (idx == -1) {
            throw new IDNotRecognisedException("Incident ID " + incidentId + " not found.");
        }
        if (newSeverity < 1 || newSeverity > 5) {
            throw new InvalidSeverityException("Severity must be 1-5. Got: " + newSeverity);
        }
        IncidentStatus st = incidents[idx].getStatus();
        if (st == IncidentStatus.RESOLVED || st == IncidentStatus.CANCELLED) {
            throw new IllegalStateException("Cannot escalate incident " + incidentId
                    + " in state " + st);
        }
        incidents[idx].setSeverity(newSeverity);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 18. GET INCIDENT IDS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * {@inheritDoc}
     */
    @Override
    public int[] getIncidentIds() {
        int[] ids = new int[incidentCount];
        for (int i = 0; i < incidentCount; i++) {
            ids[i] = incidents[i].getId();
        }
        sortAscending(ids);
        return ids;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 19. VIEW INCIDENT
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * {@inheritDoc}
     */
    @Override
    public String viewIncident(int incidentId) throws IDNotRecognisedException {
        int idx = findIncidentIndex(incidentId);
        if (idx == -1) {
            throw new IDNotRecognisedException("Incident ID " + incidentId + " not found.");
        }
        return incidents[idx].toFormattedString();
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 20. DISPATCH
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * {@inheritDoc}
     * <p>
     * For each REPORTED incident (ascending ID order), finds the best eligible
     * unit using the tie-break rules: shortest Manhattan distance, then lowest
     * unitId, then lowest homeStationId.
     * </p>
     */
    @Override
    public void dispatch() {
        // Get incident IDs in ascending order
        int[] incIds = getIncidentIds();

        for (int i = 0; i < incIds.length; i++) {
            int iIdx = findIncidentIndex(incIds[i]);
            if (iIdx == -1) continue;
            Incident inc = incidents[iIdx];

            if (inc.getStatus() != IncidentStatus.REPORTED) continue;

            // Find the best eligible unit
            Unit bestUnit = null;
            int bestDist = Integer.MAX_VALUE;

            for (int j = 0; j < unitCount; j++) {
                Unit u = units[j];

                // Must be IDLE and able to handle this incident type
                if (u.getStatus() != UnitStatus.IDLE) continue;
                if (!u.canHandle(inc.getType())) continue;

                int dist = u.manhattanDistance(inc.getX(), inc.getY());

                if (bestUnit == null) {
                    bestUnit = u;
                    bestDist = dist;
                } else if (dist < bestDist) {
                    bestUnit = u;
                    bestDist = dist;
                } else if (dist == bestDist) {
                    // Tie-break 1: lowest unitId
                    if (u.getId() < bestUnit.getId()) {
                        bestUnit = u;
                    } else if (u.getId() == bestUnit.getId()) {
                        // Tie-break 2: lowest homeStationId
                        if (u.getHomeStationId() < bestUnit.getHomeStationId()) {
                            bestUnit = u;
                        }
                    }
                }
            }

            if (bestUnit != null) {
                bestUnit.setStatus(UnitStatus.EN_ROUTE);
                bestUnit.setAssignedIncidentId(inc.getId());
                inc.setStatus(IncidentStatus.DISPATCHED);
                inc.setAssignedUnitId(bestUnit.getId());
            }
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 21. TICK
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * {@inheritDoc}
     * <p>
     * Advances time by one tick. Processing order:
     * <ol>
     *   <li>Increment tick counter</li>
     *   <li>Move EN_ROUTE units (ascending unitId)</li>
     *   <li>Mark arrivals (EN_ROUTE units at target become AT_SCENE)</li>
     *   <li>Process on-scene work (increment ticks worked)</li>
     *   <li>Resolve completed incidents (ascending incidentId)</li>
     * </ol>
     * </p>
     */
    @Override
    public void tick() {
        currentTick++;

        // Get unit IDs sorted ascending
        int[] uIds = getUnitIds();

        // Step 1: Move EN_ROUTE units
        for (int i = 0; i < uIds.length; i++) {
            int uIdx = findUnitIndex(uIds[i]);
            if (uIdx == -1) continue;
            Unit u = units[uIdx];

            if (u.getStatus() != UnitStatus.EN_ROUTE) continue;

            int iIdx = findIncidentIndex(u.getAssignedIncidentId());
            if (iIdx == -1) continue;
            Incident inc = incidents[iIdx];

            moveUnit(u, inc.getX(), inc.getY());
        }

        // Step 2: Mark arrivals — EN_ROUTE units that reached their target
        for (int i = 0; i < uIds.length; i++) {
            int uIdx = findUnitIndex(uIds[i]);
            if (uIdx == -1) continue;
            Unit u = units[uIdx];

            if (u.getStatus() != UnitStatus.EN_ROUTE) continue;

            int iIdx = findIncidentIndex(u.getAssignedIncidentId());
            if (iIdx == -1) continue;
            Incident inc = incidents[iIdx];

            if (u.getX() == inc.getX() && u.getY() == inc.getY()) {
                u.setStatus(UnitStatus.AT_SCENE);
                u.setTicksWorked(0);
                inc.setStatus(IncidentStatus.IN_PROGRESS);
            }
        }

        // Step 3: Process on-scene work (increment ticks worked for AT_SCENE units)
        for (int i = 0; i < uIds.length; i++) {
            int uIdx = findUnitIndex(uIds[i]);
            if (uIdx == -1) continue;
            Unit u = units[uIdx];

            if (u.getStatus() == UnitStatus.AT_SCENE) {
                u.incrementTicksWorked();
            }
        }

        // Step 4: Resolve completed incidents (ascending incidentId)
        int[] incIds = getIncidentIds();
        for (int i = 0; i < incIds.length; i++) {
            int iIdx = findIncidentIndex(incIds[i]);
            if (iIdx == -1) continue;
            Incident inc = incidents[iIdx];

            if (inc.getStatus() != IncidentStatus.IN_PROGRESS) continue;

            int uIdx = findUnitIndex(inc.getAssignedUnitId());
            if (uIdx == -1) continue;
            Unit u = units[uIdx];

            if (u.getTicksWorked() >= u.getTicksToResolve(inc.getSeverity())) {
                inc.setStatus(IncidentStatus.RESOLVED);
                u.setStatus(UnitStatus.IDLE);
                u.setAssignedIncidentId(-1);
                // Unit stays at its current location
            }
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 22. GET STATUS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * {@inheritDoc}
     */
    @Override
    public String getStatus() {
        StringBuilder sb = new StringBuilder();

        sb.append("TICK=").append(currentTick).append("\n");
        sb.append("STATIONS=").append(stationCount)
          .append(" UNITS=").append(unitCount)
          .append(" INCIDENTS=").append(incidentCount)
          .append(" OBSTACLES=").append(map.countObstacles())
          .append("\n");

        sb.append("INCIDENTS\n");
        int[] incIds = getIncidentIds();
        for (int i = 0; i < incIds.length; i++) {
            int idx = findIncidentIndex(incIds[i]);
            if (idx != -1) {
                sb.append(incidents[idx].toFormattedString()).append("\n");
            }
        }

        sb.append("UNITS\n");
        int[] uIds = getUnitIds();
        for (int i = 0; i < uIds.length; i++) {
            int idx = findUnitIndex(uIds[i]);
            if (idx != -1) {
                sb.append(units[idx].toFormattedString()).append("\n");
            }
        }

        return sb.toString().trim();
    }

    // ═══════════════════════════════════════════════════════════════════════
    // PRIVATE HELPER METHODS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Finds the array index of a station by its ID.
     *
     * @param stationId the station ID to find
     * @return the index in the stations array, or -1 if not found
     */
    private int findStationIndex(int stationId) {
        for (int i = 0; i < stationCount; i++) {
            if (stations[i].getId() == stationId) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Finds the array index of a unit by its ID.
     *
     * @param unitId the unit ID to find
     * @return the index in the units array, or -1 if not found
     */
    private int findUnitIndex(int unitId) {
        for (int i = 0; i < unitCount; i++) {
            if (units[i].getId() == unitId) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Finds the array index of an incident by its ID.
     *
     * @param incidentId the incident ID to find
     * @return the index in the incidents array, or -1 if not found
     */
    private int findIncidentIndex(int incidentId) {
        for (int i = 0; i < incidentCount; i++) {
            if (incidents[i].getId() == incidentId) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Sorts an int array in ascending order using simple insertion sort.
     *
     * @param arr the array to sort
     */
    private void sortAscending(int[] arr) {
        for (int i = 1; i < arr.length; i++) {
            int key = arr[i];
            int j = i - 1;
            while (j >= 0 && arr[j] > key) {
                arr[j + 1] = arr[j];
                j--;
            }
            arr[j + 1] = key;
        }
    }

    /**
     * Moves a unit one step towards the target using the deterministic movement rule.
     * <p>
     * Direction priority: N, E, S, W.
     * First tries a move that reduces Manhattan distance, then any legal move.
     * </p>
     *
     * @param u  the unit to move
     * @param tx target x-coordinate
     * @param ty target y-coordinate
     */
    private void moveUnit(Unit u, int tx, int ty) {
        int cx = u.getX();
        int cy = u.getY();

        // Direction offsets in order: N, E, S, W
        // N = y-1, E = x+1, S = y+1, W = x-1
        int[] dx = {0, 1, 0, -1};
        int[] dy = {-1, 0, 1, 0};

        int currentDist = Math.abs(cx - tx) + Math.abs(cy - ty);

        // First pass: find a legal move that reduces Manhattan distance
        for (int d = 0; d < 4; d++) {
            int nx = cx + dx[d];
            int ny = cy + dy[d];
            if (map.isPassable(nx, ny)) {
                int newDist = Math.abs(nx - tx) + Math.abs(ny - ty);
                if (newDist < currentDist) {
                    u.setX(nx);
                    u.setY(ny);
                    return;
                }
            }
        }

        // Second pass: take the first legal move in N, E, S, W order
        for (int d = 0; d < 4; d++) {
            int nx = cx + dx[d];
            int ny = cy + dy[d];
            if (map.isPassable(nx, ny)) {
                u.setX(nx);
                u.setY(ny);
                return;
            }
        }

        // No legal move — unit stays put
    }
}
