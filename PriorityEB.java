/**
 * Priority electric bike.
 * @author Daniel y Jesús
 * @version 2026.12.22
 */
public class PriorityEB extends ElectricBike
{
    /**
     * Creates a common bike.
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
}