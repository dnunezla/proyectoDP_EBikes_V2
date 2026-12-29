/**
 * Priority charging dock reserved for priority electric bikes.
 */
public class PriorityDock extends Dock{
    /**
     * Creates a priority dock with the given charging parameters.
     * @param idDock Dock identifier
     * @param chargingSpeed Charging speed
     * @param chargingFee Charging fee
     */
    public PriorityDock(String idDock, int chargingSpeed, double chargingFee)
    {
        super(idDock, chargingSpeed, chargingFee);
    }

    /**
     * Checks whether this dock is compatible with the given bike.
     * @param bike The bike to check
     * @return true if the bike is a priority electric bike
     */
    @Override
    public boolean isCompatible(ElectricBike bike){
        return (bike instanceof PriorityEB);
    }
}