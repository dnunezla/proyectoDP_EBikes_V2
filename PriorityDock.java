/**
 * Priority charging dock reserved for priority electric bikes.
 */
public class PriorityDock extends Dock{
    /**
     * Creates a priority dock with the given charging parameters.
     * @param id Dock identifier
     * @param power Charging power
     * @param factor Charging factor
     */
    public PriorityDock(String id, int power, double factor){
        super(id, power, factor);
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