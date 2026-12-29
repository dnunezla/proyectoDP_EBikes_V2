/**
 * Ultra-fast charging dock compatible only with {@link PremiumEB}
 * Applies a 10% surcharge to the recharge cost 

 */
public class UltraFastDock extends Dock{
    private static final double SURCHARGE_FACTOR = 1.1;
    /**
     * Creates an ultra-fast dock with the given charging parameters
     * @param id Dock identifier
     * @param power Charging power
     * @param factor Charging factor
     */
    public UltraFastDock(String id, int power, double factor){
        super(id, power, factor);
    }

    /**
     * Checks whether this dock is compatible with the given bike
     * @param bike The bike to check
     * @return true if the bike is a premium electric bike
     */
    @Override
    public boolean isCompatible(ElectricBike bike){
        return (bike instanceof PremiumEB);
    }

    /**
     * Calculates the recharge cost applying a 10% surcharge
     * @param whToCharge energy to supply in Wh
     * @return recharge cost in EUR including the 10% surcharge
     */
    @Override
    protected double calculateCost(int whToCharge)
    {
        return super.calculateCost(whToCharge)*SURCHARGE_FACTOR;
    }
}