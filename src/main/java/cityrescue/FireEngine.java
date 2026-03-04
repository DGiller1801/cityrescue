package cityrescue;

import cityrescue.enums.IncidentType;
import cityrescue.enums.UnitType;

// Fire engine - handles fire incidents, takes 4 ticks
public class FireEngine extends Unit {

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
