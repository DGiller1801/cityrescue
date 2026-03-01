package cityrescue;

import cityrescue.enums.IncidentType;
import cityrescue.enums.UnitType;

/**
 * Fire engine unit — handles FIRE incidents, resolves in 4 ticks at scene.
 */
public class FireEngine extends Unit {

    /**
     * Constructs a new FireEngine.
     *
     * @param id            the unique unit ID
     * @param homeStationId the home station ID
     * @param x             starting x-coordinate
     * @param y             starting y-coordinate
     */
    public FireEngine(int id, int homeStationId, int x, int y) {
        super(id, UnitType.FIRE_ENGINE, homeStationId, x, y);
    }

    @Override
    public boolean canHandle(IncidentType incidentType) {
        return incidentType == IncidentType.FIRE;
    }

    @Override
    public int getTicksToResolve(int severity) {
        return 4;
    }
}
