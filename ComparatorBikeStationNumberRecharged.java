import java.util.*;
/**
 * Compares two {@link BikeStation} objects for order
 * First it compares the number of recharged bikes from highest to lowest
 * and if they are equal it compares their IDs in ascending order
 * 
 * @author Daniel y Jesús
 * @version 2026.10.15
 */
    public class ComparatorBikeStationNumberRecharged implements Comparator<BikeStation>
{  
    /**
     * Compares two {@link BikeStation} objects for order * First it compares the number of recharged bikes from highest to lowest
     * and if they are equal it compares their IDs in ascending order
     * @param s1 The first bike station to compare
     * @param s2 The second bike station to compare
     * @return A negative number or zero or a positive number depending on the order of the stations
     */
    public int compare(BikeStation s1, BikeStation s2) {
        int result= s2.getNumberEBRecharged()-s1.getNumberEBRecharged();
         if (result==0) {
            result=s1.getId().compareTo(s2.getId());
        }
        return result;
    }
}