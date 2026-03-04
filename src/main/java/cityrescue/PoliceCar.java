package cityrescue;

import cityrescue.enums.IncidentType;
import cityrescue.enums.UnitType;

// Police car - handles crime incidents, takes 3 ticks
public class PoliceCar extends Unit {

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
