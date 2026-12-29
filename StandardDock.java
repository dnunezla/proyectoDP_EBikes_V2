/**
 * Standard charging dock compatible with common and urban electric bikes.
 */
public class StandardDock extends Dock{
    /**
     * Creates a standard dock with the given charging parameters.
     * @param idDock Dock identifier
     * @param chargingSpeed Charging speed
     * @param chargingFee Charging fee
     */
    public StandardDock(String idDock, int chargingSpeed, double chargingFee){
        super(idDock, chargingSpeed, chargingFee);
    }

    /**
     * Checks whether this dock is compatible with the given bike.
     * @param bike The bike to check
     * @return true if the bike is a common or urban electric bike
     */
    @Override
    public boolean isCompatible(ElectricBike bike){
        return (bike instanceof CommonEB || bike instanceof UrbanEB);
    }
}