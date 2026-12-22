/**
 * Solar charging dock compatible with urban electric bikes.
 */
public class SolarDock extends Dock{
    /**
     * Creates a solar dock with the given charging parameters.
     * @param id Dock identifier
     * @param power Charging power
     * @param factor Charging factor
     */
    public SolarDock(String id, int power, double factor){
        super(id, power, factor);
    }

    /**
     * Checks whether this dock is compatible with the given bike.
     * @param bike The bike to check
     * @return true if the bike is an urban electric bike
     */
    @Override
    public boolean isCompatible(ElectricBike bike){
        return (bike instanceof UrbanEB);
    }
}