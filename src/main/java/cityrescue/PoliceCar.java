package cityrescue;

import cityrescue.enums.IncidentType;
import cityrescue.enums.UnitType;

/**
 * Police car unit — handles CRIME incidents, resolves in 3 ticks at scene.
 */
public class PoliceCar extends Unit {

    /**
     * Constructs a new PoliceCar.
     *
     * @param id            the unique unit ID
     * @param homeStationId the home station ID
     * @param x             starting x-coordinate
     * @param y             starting y-coordinate
     */
    public PoliceCar(int id, int homeStationId, int x, int y) {
        super(id, UnitType.POLICE_CAR, homeStationId, x, y);
    }

    @Override
    public boolean canHandle(IncidentType incidentType) {
        return incidentType == IncidentType.CRIME;
    }

    @Override
    public int getTicksToResolve(int severity) {
        return 3;
    }
}
