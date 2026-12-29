/**
 * Premium electric bike.
 * @author Daniel y Jesús
 * @version 2026.12.22
 */
public class PremiumEB extends ElectricBike
{
    /**
     * Creates a premium bike.
     * @param company The operating company
     * @param location The starting location
     * @param targetLocation The final destination
     * @param id The identificator of the bike
     * @param batteryCapacity The maximum capacity of the battery
     */
    public PremiumEB(EBCompany company, Location location, Location targetLocation,
    String id, int batteryCapacity)
    {
        super(company, location, targetLocation, id, batteryCapacity);
    }

    @Override
    protected Dock selectCandidateDock(BikeStation station)
    {
        Dock best = null;
        if (station != null) {
            for (Dock dock : station.getDocks()) {
                if (dock.isFree() && dock.isCompatible(this)) {
                    if (best == null || dock.getChargingSpeed() > best.getChargingSpeed()) {
                        best = dock;
                    }
                }
            }
        }
        return best;
    }

    @Override
    protected boolean isBetterStation(Location candidateLocation, Dock candidateDock,
    Location bestLocation, Dock bestDock)
    {
        return candidateDock.getChargingSpeed() > bestDock.getChargingSpeed();
    }
}