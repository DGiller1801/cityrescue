package cityrescue;

import cityrescue.enums.*;
import cityrescue.exceptions.*;

// Main implementation class
public class CityRescueImpl implements CityRescue {

    private static final int MAX_STATIONS = 20;
    private static final int MAX_UNITS = 50;
    private static final int MAX_INCIDENTS = 200;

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

    @Override
    public void initialise(int width, int height) throws InvalidGridException {
        if (width <= 0 || height <= 0) {
            throw new InvalidGridException("Grid dimensions must be positive.");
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

    @Override
    public int[] getGridSize() {
        return new int[]{map.getWidth(), map.getHeight()};
    }

    @Override
    public void addObstacle(int x, int y) throws InvalidLocationException {
        map.validateInBounds(x, y);
        map.setBlocked(x, y, true);
    }

    @Override
    public void removeObstacle(int x, int y) throws InvalidLocationException {
        map.validateInBounds(x, y);
        map.setBlocked(x, y, false);
    }

    @Override
    public int addStation(String name, int x, int y)
            throws InvalidNameException, InvalidLocationException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidNameException("Station name must not be blank.");
        }
        map.validateInBounds(x, y);
        if (map.isBlocked(x, y)) {
            throw new InvalidLocationException("Cannot place station on a blocked cell.");
        }
        if (stationCount >= MAX_STATIONS) {
            throw new InvalidLocationException("Maximum station limit reached.");
        }

        Station s = new Station(nextStationId, name, x, y);
        stations[stationCount++] = s;
        return nextStationId++;
    }

    @Override
    public void removeStation(int stationId)
            throws IDNotRecognisedException, IllegalStateException {
        int idx = findStationIndex(stationId);
        if (idx == -1) {
            throw new IDNotRecognisedException("Station ID " + stationId + " not found.");
        }
        if (stations[idx].getUnitCount() > 0) {
            throw new IllegalStateException("Station still has units assigned.");
        }

        // shift array to fill the gap
        for (int i = idx; i < stationCount - 1; i++) {
            stations[i] = stations[i + 1];
        }
        stations[--stationCount] = null;
    }

    @Override
    public void setStationCapacity(int stationId, int maxUnits)
            throws IDNotRecognisedException, InvalidCapacityException {
        int idx = findStationIndex(stationId);
        if (idx == -1) {
            throw new IDNotRecognisedException("Station ID " + stationId + " not found.");
        }
        if (maxUnits <= 0) {
            throw new InvalidCapacityException("Capacity must be > 0.");
        }
        if (maxUnits < stations[idx].getUnitCount()) {
            throw new InvalidCapacityException("Capacity less than current unit count.");
        }
        stations[idx].setMaxUnits(maxUnits);
    }

    @Override
    public int[] getStationIds() {
        int[] ids = new int[stationCount];
        for (int i = 0; i < stationCount; i++) {
            ids[i] = stations[i].getId();
        }
        sortAscending(ids);
        return ids;
    }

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
            throw new IllegalStateException("Station is at full capacity.");
        }
        if (unitCount >= MAX_UNITS) {
            throw new IllegalStateException("Maximum unit limit reached.");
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
                throw new InvalidUnitException("Unknown unit type.");
        }

        units[unitCount++] = u;
        s.incrementUnitCount();
        return nextUnitId++;
    }

    @Override
    public void decommissionUnit(int unitId)
            throws IDNotRecognisedException, IllegalStateException {
        int idx = findUnitIndex(unitId);
        if (idx == -1) {
            throw new IDNotRecognisedException("Unit ID " + unitId + " not found.");
        }
        UnitStatus status = units[idx].getStatus();
        if (status == UnitStatus.EN_ROUTE || status == UnitStatus.AT_SCENE) {
            throw new IllegalStateException("Cannot decommission unit while " + status);
        }

        // update station unit count
        int homeId = units[idx].getHomeStationId();
        int sIdx = findStationIndex(homeId);
        if (sIdx != -1) {
            stations[sIdx].decrementUnitCount();
        }

        // shift array to fill the gap
        for (int i = idx; i < unitCount - 1; i++) {
            units[i] = units[i + 1];
        }
        units[--unitCount] = null;
    }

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
            throw new IllegalStateException("Unit must be IDLE to transfer.");
        }
        if (!stations[sIdx].hasCapacity()) {
            throw new IllegalStateException("Destination station has no capacity.");
        }

        // update old station
        int oldStationId = units[uIdx].getHomeStationId();
        int oldSIdx = findStationIndex(oldStationId);
        if (oldSIdx != -1) {
            stations[oldSIdx].decrementUnitCount();
        }

        // move unit to new station
        units[uIdx].setHomeStationId(newStationId);
        units[uIdx].setX(stations[sIdx].getX());
        units[uIdx].setY(stations[sIdx].getY());
        stations[sIdx].incrementUnitCount();
    }

    @Override
    public void setUnitOutOfService(int unitId, boolean outOfService)
            throws IDNotRecognisedException, IllegalStateException {
        int idx = findUnitIndex(unitId);
        if (idx == -1) {
            throw new IDNotRecognisedException("Unit ID " + unitId + " not found.");
        }
        if (outOfService) {
            if (units[idx].getStatus() != UnitStatus.IDLE) {
                throw new IllegalStateException("Unit must be IDLE to set OUT_OF_SERVICE.");
            }
            units[idx].setStatus(UnitStatus.OUT_OF_SERVICE);
        } else {
            units[idx].setStatus(UnitStatus.IDLE);
        }
    }

    @Override
    public int[] getUnitIds() {
        int[] ids = new int[unitCount];
        for (int i = 0; i < unitCount; i++) {
            ids[i] = units[i].getId();
        }
        sortAscending(ids);
        return ids;
    }

    @Override
    public String viewUnit(int unitId) throws IDNotRecognisedException {
        int idx = findUnitIndex(unitId);
        if (idx == -1) {
            throw new IDNotRecognisedException("Unit ID " + unitId + " not found.");
        }
        return units[idx].toFormattedString();
    }

    @Override
    public int reportIncident(IncidentType type, int severity, int x, int y)
            throws InvalidSeverityException, InvalidLocationException {
        if (type == null) {
            throw new InvalidSeverityException("Incident type must not be null.");
        }
        if (severity < 1 || severity > 5) {
            throw new InvalidSeverityException("Severity must be 1-5.");
        }
        map.validateInBounds(x, y);
        if (map.isBlocked(x, y)) {
            throw new InvalidLocationException("Cannot report incident on a blocked cell.");
        }
        if (incidentCount >= MAX_INCIDENTS) {
            throw new InvalidLocationException("Maximum incident limit reached.");
        }

        Incident inc = new Incident(nextIncidentId, type, severity, x, y);
        incidents[incidentCount++] = inc;
        return nextIncidentId++;
    }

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
            throw new IllegalStateException("Cannot cancel incident in state " + st);
        }

        // if dispatched, release the unit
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

    @Override
    public void escalateIncident(int incidentId, int newSeverity)
            throws IDNotRecognisedException, InvalidSeverityException, IllegalStateException {
        int idx = findIncidentIndex(incidentId);
        if (idx == -1) {
            throw new IDNotRecognisedException("Incident ID " + incidentId + " not found.");
        }
        if (newSeverity < 1 || newSeverity > 5) {
            throw new InvalidSeverityException("Severity must be 1-5.");
        }
        IncidentStatus st = incidents[idx].getStatus();
        if (st == IncidentStatus.RESOLVED || st == IncidentStatus.CANCELLED) {
            throw new IllegalStateException("Cannot escalate incident in state " + st);
        }
        incidents[idx].setSeverity(newSeverity);
    }

    @Override
    public int[] getIncidentIds() {
        int[] ids = new int[incidentCount];
        for (int i = 0; i < incidentCount; i++) {
            ids[i] = incidents[i].getId();
        }
        sortAscending(ids);
        return ids;
    }

    @Override
    public String viewIncident(int incidentId) throws IDNotRecognisedException {
        int idx = findIncidentIndex(incidentId);
        if (idx == -1) {
            throw new IDNotRecognisedException("Incident ID " + incidentId + " not found.");
        }
        return incidents[idx].toFormattedString();
    }

    @Override
    public void dispatch() {
        int[] incIds = getIncidentIds();

        for (int i = 0; i < incIds.length; i++) {
            int iIdx = findIncidentIndex(incIds[i]);
            if (iIdx == -1) continue;
            Incident inc = incidents[iIdx];

            // only dispatch reported incidents
            if (inc.getStatus() != IncidentStatus.REPORTED) continue;

            // find the best unit for this incident
            Unit bestUnit = null;
            int bestDist = Integer.MAX_VALUE;

            for (int j = 0; j < unitCount; j++) {
                Unit u = units[j];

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
                    // tie-break: lowest unit id
                    if (u.getId() < bestUnit.getId()) {
                        bestUnit = u;
                    } else if (u.getId() == bestUnit.getId()) {
                        // tie-break: lowest home station id
                        if (u.getHomeStationId() < bestUnit.getHomeStationId()) {
                            bestUnit = u;
                        }
                    }
                }
            }

            // assign the unit if we found one
            if (bestUnit != null) {
                bestUnit.setStatus(UnitStatus.EN_ROUTE);
                bestUnit.setAssignedIncidentId(inc.getId());
                inc.setStatus(IncidentStatus.DISPATCHED);
                inc.setAssignedUnitId(bestUnit.getId());
            }
        }
    }

    @Override
    public void tick() {
        currentTick++;

        int[] uIds = getUnitIds();

        // step 1: move units that are en route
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

        // step 2: check if any en route units have arrived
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

        // step 3: units at scene do work
        for (int i = 0; i < uIds.length; i++) {
            int uIdx = findUnitIndex(uIds[i]);
            if (uIdx == -1) continue;
            Unit u = units[uIdx];

            if (u.getStatus() == UnitStatus.AT_SCENE) {
                u.incrementTicksWorked();
            }
        }

        // step 4: resolve finished incidents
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
            }
        }
    }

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

    // --- helper methods ---

    // find a station's index by id
    private int findStationIndex(int stationId) {
        for (int i = 0; i < stationCount; i++) {
            if (stations[i].getId() == stationId) return i;
        }
        return -1;
    }

    // find a unit's index by id
    private int findUnitIndex(int unitId) {
        for (int i = 0; i < unitCount; i++) {
            if (units[i].getId() == unitId) return i;
        }
        return -1;
    }

    // find an incident's index by id
    private int findIncidentIndex(int incidentId) {
        for (int i = 0; i < incidentCount; i++) {
            if (incidents[i].getId() == incidentId) return i;
        }
        return -1;
    }

    // simple sort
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

    // move a unit one step towards the target
    private void moveUnit(Unit u, int tx, int ty) {
        int cx = u.getX();
        int cy = u.getY();

        // directions: N, E, S, W
        int[] dx = {0, 1, 0, -1};
        int[] dy = {-1, 0, 1, 0};

        int currentDist = Math.abs(cx - tx) + Math.abs(cy - ty);

        // try to move closer first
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

        // if nothing reduces distance, take any legal move
        for (int d = 0; d < 4; d++) {
            int nx = cx + dx[d];
            int ny = cy + dy[d];
            if (map.isPassable(nx, ny)) {
                u.setX(nx);
                u.setY(ny);
                return;
            }
        }

        // stuck, stay put
    }
}
