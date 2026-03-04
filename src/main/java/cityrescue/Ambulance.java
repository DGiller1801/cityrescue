package cityrescue;

import cityrescue.enums.IncidentType;
import cityrescue.enums.UnitType;

// Ambulance - handles medical incidents, takes 2 ticks
public class Ambulance extends Unit {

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
