/**
 * Solar charging dock compatible with urban electric bikes
 * Applies a 10% renewable energy discount to the recharge cost
 */
public class SolarDock extends Dock{
    private static final double DISCOUNT_FACTOR = 0.9;
    /**
     * Creates a solar dock with the given charging parameters.
     * @param idDock Dock identifier
     * @param chargingSpeed Charging speed
     * @param chargingFee Charging fee
     */
    public SolarDock(String idDock, int chargingSpeed, double chargingFee)
    {
        super(idDock, chargingSpeed, chargingFee);
    }

    /**
     * Checks whether this dock is compatible with the given bike.
     * SolarDock accepts only {@link UrbanEB}.
     * @param bike The bike to check
     * @return true if the bike is an urban electric bike
     */
    @Override
    public boolean isCompatible(ElectricBike bike){
        return (bike instanceof UrbanEB);
    }

    /**
     * Calculates the recharge cost applying a 10% renewable energy discount.
     *
     * @param whToCharge energy to supply in Wh
     * @return discounted recharge cost in EUR
     */
    @Override
    protected double calculateCost(int whToCharge)
    {
        return super.calculateCost(whToCharge)*DISCOUNT_FACTOR;
    }
}