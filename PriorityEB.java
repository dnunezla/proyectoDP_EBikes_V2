/**
 * Priority electric bike.
 * @author Daniel y Jesús
 * @version 2026.12.22
 */
public class PriorityEB extends ElectricBike
{
    /**
     * Creates a priority bike.
     * @param company The operating company
     * @param location The starting location
     * @param targetLocation The final destination
     * @param id The identificator of the bike
     * @param batteryCapacity The maximum capacity of the battery
     */
    public PriorityEB(EBCompany company, Location location, Location targetLocation,
    String id, int batteryCapacity)
    {
        super(company, location, targetLocation, id, batteryCapacity);
    }

    @Override
    protected void moveTowards(Location destination)
    {
        int steps = 0;
        while (steps < 2 && !getLocation().equals(destination)) {
            super.moveTowards(destination);
            steps++;
        }
        return;
    }

    @Override
    protected boolean isBetterStation(Location candidateLocation, Dock candidateDock,
    Location bestLocation, Dock bestDock)
    {
        return candidateLocation.distance(getTargetLocation())
        < bestLocation.distance(getTargetLocation());
    }

    /**
     * Hook indicating whether this bike type should notify the company after a recharge.
     * @return true if the company must be notified, false otherwise
     */
    @Override
    protected boolean shouldNotifyCompany()
    {
        return false;
    }
}