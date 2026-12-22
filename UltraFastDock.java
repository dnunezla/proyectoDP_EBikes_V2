/**
 * Ultra-fast charging dock for premium electric bikes.
 */
public class UltraFastDock extends Dock{
    /**
     * Creates an ultra-fast dock with the given charging parameters.
     * @param id Dock identifier
     * @param power Charging power
     * @param factor Charging factor
     */
    public UltraFastDock(String id, int power, double factor){
        super(id, power, factor);
    }
    /**
     * Checks whether this dock is compatible with the given bike.
     * @param bike The bike to check
     * @return true if the bike is a premium electric bike
     */
    @Override
    public boolean isCompatible(ElectricBike bike){
        return (bike instanceof PremiumEB);
    }
}