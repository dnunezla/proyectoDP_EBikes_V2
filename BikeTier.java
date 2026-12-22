
/**
 * Defines tiers/types of electric bikes for dock access rules.
 */
public enum BikeTier {
    PRIORITY, COMMON, URBAN, PREMIUM;
    /**
     * Returns the total number of bike tiers available.
     * @return The number of types of electric bikes
     */
    public static int numTiers(){
        return BikeTier.values().length;
    }
}