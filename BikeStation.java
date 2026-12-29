import java.util.Iterator;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
/**
 * Models an Electric Vehicle Charging Station.
 * A charging station contains multiple {@link Dock} units.
 * @author DP classes 
 * @version 2026.10.13
 */
public class BikeStation
{
    // instance variables - replace the example below with your own
    private String idStation;
    private Location location;
    private Set<Dock> docks;

    /**
     * Constructor for objects of class BikeStation
     * Creates a default station with id CC00 at location 0-0
     */
    public BikeStation()
    {
        idStation= "CC00";
        location= new Location(0,0);
        docks= new TreeSet<Dock>(new ComparatorDocks());
    }

    /**
     * Constructor for objects of class BikeStation
     * Creates a station with a specific id and location
     * @param id The station identifier (must have 4 characters)
     * @param location The position of the station in the city
     * @throws IllegalArgumentException If the id is null or does not have 4 characters
     * @throws NullPointerException If the location is null
     */
    public BikeStation(String id, Location location)
    {    if (id==null || id.length()!= 4) {
            throw new IllegalArgumentException("The idStation must have 4 characters");
        }
        if (location==null) {
            throw new NullPointerException("Location must not be null");
        }
        this.idStation= id;
        this.location= location;
        docks= new TreeSet<Dock>(new ComparatorDocks());
    }

    /**
     * Retrieves the first free {@link Dock} compatible with the given bike
     * according to the station's dock ordering.
     * @param bike The bike to check compatibility for
     * @return A free compatible {@link Dock}, or null if none is available
     */
    public Dock getFreeDock(ElectricBike bike){   
        Dock freeDock = null;
        if (bike != null) {
            Iterator<Dock> it = docks.iterator();
            while (it.hasNext() && freeDock == null) {
                Dock currentDock = it.next();
                if (currentDock.isFree() && currentDock.isCompatible(bike)) {
                    freeDock = currentDock;
                }
            }
        }
        return freeDock;
    }

    /**
     * Retrieves the first free {@link Dock} found at the station.
     * @return A free {@link Dock}, or null if none is free
     */
    public Dock getFreeDock(){
        Dock freeDock = null;
        Iterator<Dock> it = docks.iterator();
        while (it.hasNext() && freeDock == null) {
            Dock currentDock = it.next();
            if (currentDock.isFree()) {
                freeDock = currentDock;
            }
        }
        return freeDock;
    }

    /**
     * Recharges the given bike at the first compatible free dock in this station.
     * @param bike The bike to recharge
     * @return The dock used for recharging, or null if no compatible free dock exists
     */
    public Dock rechargeBike(ElectricBike bike){
        Dock selectedDock= getFreeDock(bike);
        if (selectedDock!=null) {
            selectedDock.setFree(false);
            selectedDock.recharge(bike);
            selectedDock.setFree(true);
        }
        return selectedDock;
    }

    /**
     * @return The unique identifier of the charging station.
     */
    public String getId()
    { 
        return idStation;
    }

    /**
     * Adds a new {@link Dock} to the station.
     * @param dock The new Dock unit.
     */
    public void addDock(Dock dock)
    {
        if(dock!=null){
            docks.add(dock);
        }
    }

    /**
     * Set the current location of the charging station.
     * @param location Where it is. Must not be null.
     * @throws NullPointerException If location is null.
     */
    public void setLocation(Location location)
    {
        if(location==null){
            throw new NullPointerException("Location must not be null");
        }
        this.location=location;
    }

    /**
     * Gets the current location of the station
     * @return The location of the station
     */
    public Location getLocation(){
        Location result = location;
        return result;
    }

    /**
     * Gets the list of docks in this station
     * @return The set of docks
     */
    public Set<Dock> getDocks() {
        Set<Dock> result = docks;
        return result;
    }

    /**
     * Returns a string with the station info and its docks and the bikes recharged
     * @return A string with the station details
     */
    @Override
    public String toString() {
        String result = "(BikeStation: " + idStation + ", " + getNumberEBRecharged() + ", " + location + ")";
        for (Dock dock : docks) {
            result = result + "\n" + dock.toString();
            for (ElectricBike eb : dock.getBikesRecharged()) {
                result = result + "\n(" + eb.toString() + ")";
            }
        }
        return result;
    }

    /**
     * Checks if two stations are equal by comparing their id and location
     * @param obj The object to compare with
     * @return true if both stations have the same id and location or false 
     */
    @Override
    public boolean equals(Object obj)
    {
        boolean equal=false;
        if (this==obj) {
            equal=true;
        } 
        else {
            if (obj!=null && getClass()==obj.getClass()) {
                BikeStation other=(BikeStation) obj;
                if(idStation.equals(other.idStation) && location.equals(other.location)) {
                    equal=true;
                }
            }
        }
        return equal;
    }

    /**
     * Returns a hash code consistent with equals
     * @return The hash code of the id and the location
     */
    @Override
    public int hashCode()
    {
        return Objects.hash(idStation, location);
    }

    /**    
     *@return The total number of electric bikes recharged across 
     *all docks in this station.
     */
    public int getNumberEBRecharged(){
        int total = 0;
        for (Dock dock : docks) {
            total = total + dock.getNumberEBRecharged();
        }
        return total;
    }
}
