package cityrescue;

import cityrescue.enums.IncidentType;
import cityrescue.enums.UnitType;

/**
 * Ambulance unit — handles MEDICAL incidents, resolves in 2 ticks at scene.
 */
public class Ambulance extends Unit {

    /**
     * Constructs a new Ambulance.
     *
     * @param id            the unique unit ID
     * @param homeStationId the home station ID
     * @param x             starting x-coordinate
     * @param y             starting y-coordinate
     */
    public Ambulance(int id, int homeStationId, int x, int y) {
        super(id, UnitType.AMBULANCE, homeStationId, x, y);
    }

    @Override
    public boolean canHandle(IncidentType incidentType) {
        return incidentType == IncidentType.MEDICAL;
    }

    @Override
    public int getTicksToResolve(int severity) {
        return 2;
    }
}
