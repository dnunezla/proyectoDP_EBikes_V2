import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;
import java.util.Map;
import java.util.TreeMap;
/**
 * Models the operation of an Electric Bike (EB) Company. 
 * It manages a fleet of {@link ElectricBike}s and a network of {@link BikeStation}s.
 * * @author David J. Barnes and Michael Kölling
 * @author DP classes
 * @version 2026.10.13
 */
public class EBCompany
{
    //esto es para Singleton
    private static volatile EBCompany instance;

    public static final int MOVINGCOST=5;

    private String name;
    private List<ElectricBike> subscribedBikes;
    private List<BikeStation> stations;
    private Map<String, List<ElectricBike>> notifiedCharges;
    /**
     * Constructor for objects of class EVCompany
     * @param name The name of the company
     */
    private EBCompany(String name)
    {
        // initialise instance variables
        this.name=name;
        stations= new ArrayList<BikeStation> ();
        subscribedBikes= new ArrayList<ElectricBike> ();
        notifiedCharges = new TreeMap<String, List<ElectricBike>>();
    }

    public static EBCompany getInstance(String name)
    {
        if (instance == null) {
            synchronized (EBCompany.class) {
                if (instance == null) {
                    instance = new EBCompany(name);
                }
            }
        }
        return instance;
    }

    public static EBCompany resetCompanyForTests()
    {
        instance=null;
        return instance;
    }

    public void notifyCharge(Dock dock, ElectricBike bike)
    {
        if (dock != null && bike != null) {
            String dockId = dock.getIdDock();
            List<ElectricBike> bikesAtDock = notifiedCharges.get(dockId);
            if (bikesAtDock == null) {
                bikesAtDock = new ArrayList<ElectricBike>();
                notifiedCharges.put(dockId, bikesAtDock);
            }
            if (!bikesAtDock.contains(bike)) {
                bikesAtDock.add(bike);
            }
        }
        return;
    }

    public Map<String, List<ElectricBike>> getNotifiedCharges()
    {
        return notifiedCharges;
    }

    /**
     * Adds an {@link ElectricBike} to the company's fleet
     * @param bike The electric bike to add
     * @throws IllegalArgumentException if the electric bike is null
     */
    public void addElectricBike(ElectricBike eB){
        if(eB==null){
            throw new IllegalArgumentException("ElectricBike cannot be null");
        }else if (!subscribedBikes.contains(eB)){
            subscribedBikes.add(eB);
        }
    }

    /**
     * Adds a {@link BikeStation} to the company's network
     * @param station The bike station to add
     * @throws IllegalArgumentException if the station is null
     */
    public void addBikeStation(BikeStation station){
        if(station==null){
            throw new IllegalArgumentException("Station cannot be null");
        }else if (!stations.contains(station)){
            stations.add(station);
        }
    }

    /**
     * Gets the name of the company
     * @return The name of the company
     */
    public String getName(){
        return name;
    }

    /**
     * Returns the stations in the company
     * @return An unmodifiable view of the list of stations
     */
    public List<BikeStation> getStations() {
        return stations;
    }

    /**
     * Retrieves a {@link BikeStation} by its unique ID.
     * @param id The ID of the station to find.
     * @return The {@link BikeStation} with the matching ID, or {@code null} if not found.
     */
    public BikeStation getBikeStation(String id)
    {
        BikeStation foundStation= null;
        BikeStation station= null;
        Iterator<BikeStation> it=stations.iterator();
        while (it.hasNext() && foundStation==null){
            station=it.next();
            if (station.getId().equals(id)){
                foundStation= station;
            }
        } 
        return foundStation;
    }

    /**
     * Retrieves a {@link BikeStation} by its {@link Location}.
     * @param location The {@link Location} of the station to find.
     * @return The {@link BikeStation} at the matching location, or {@code null} if not found.
     */
    public BikeStation getBikeStation(Location location)
    {
        BikeStation foundStation= null;
        BikeStation station=null;
        Iterator<BikeStation> it=stations.iterator();
        while (it.hasNext() && foundStation==null) {
            station= it.next() ;
            if (station.getLocation().equals(location)) {
                foundStation= station;
            }
        }
        return foundStation;
    }

    /**
     * @return The total number of managed {@link BikeStation}s.
     */
    public int getNumberOfStations(){
        return stations.size();
    }

    /**
     * Clears all managed bikes and stations, resetting the company to an empty state.
     */
    public void reset(){
        subscribedBikes.clear();
        stations.clear();
        if (notifiedCharges != null) {
            notifiedCharges.clear();
        }

    }
}