/**
 * Urban electric bike.
 * @author Daniel y Jesús
 * @version 2026.12.22
 */
public class UrbanEB extends ElectricBike
{
    /**
     * Creates a urban bike.
     * @param company The operating company
     * @param location The starting location
     * @param targetLocation The final destination
     * @param id The identificator of the bike
     * @param batteryCapacity The maximum capacity of the battery
     */
    public UrbanEB(EBCompany company, Location location, Location targetLocation,
    String id, int batteryCapacity)
    {
        super(company, location, targetLocation, id, batteryCapacity);
    }

    /**
     * Selects the cheapest compatible free dock at the given station,
     * considering any discount or surcharge via {@link Dock#calculateCost(int)}.
     * @param station The candidate bike station
     * @return The cheapest compatible free {@link Dock}, or null if none is available
     */
    @Override
    protected Dock selectCandidateDock(BikeStation station)
    {
        Dock best = null;
        if (station != null) {
            for (Dock dock : station.getDocks()) {
                if (dock.isFree() && dock.isCompatible(this)
                && (best == null || dock.calculateCost(1) < best.calculateCost(1))) {
                    best = dock;
                }
            }
        }
        return best;
    }

    @Override
    protected boolean isBetterStation(Location candidateLocation, Dock candidateDock,
    Location bestLocation, Dock bestDock)
    {
        return candidateDock.calculateCost(1) < bestDock.calculateCost(1);
    }
}