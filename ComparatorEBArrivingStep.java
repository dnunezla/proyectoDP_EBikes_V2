import java.util.*; 
/**
 * Write a description of class ComparatorEBArrivingStep here.
 * 
 * @author Daniel y Jesús
 * @version 2026.10.15
 */
public class ComparatorEBArrivingStep implements Comparator<ElectricBike>
{
    /**
     * Compares two {@link ElectricBike} objects for order
     * First it compares their arriving step from lowest to highest
     * and if they are equal it compares their IDs in ascending order
     * @param eb1 The first electric bike to compare
     * @param eb2 The second electric bike to compare
     * @return A negative number or zero or a positive number depending on the order of the bikes
     */
    public int compare(ElectricBike eb1, ElectricBike eb2) {
        int result = eb1.getArrivingStep().compareTo(eb2.getArrivingStep());
        if (result == 0) {
            result = eb1.getId_eB().compareTo(eb2.getId_eB());
        }
        return result;
    }

} 