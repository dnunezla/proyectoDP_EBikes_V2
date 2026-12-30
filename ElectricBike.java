import java.util.List;
import java.util.ArrayList;
import java.util.Iterator;
/**
 * Model the common elements of an Electric bike (EB) that operates 
 * within the simulation, moving towards a target and potentially recharging.
 * * @author David J. Barnes and Michael Kölling
 * @author DP classes 
 * @version 2026.10.13
 */

public class ElectricBike
{
    // instance variables - replace the example below with your own
    private String id_eB;
    private EBCompany company;
    private Location location;
    private Location targetLocation;
    private Location rechargingLocation;
    private int idleCount;
    private int batteryCapacity;
    private int batteryLevel;
    private int wsCharged;
    private int chargesCount;
    private double chargesCost;
    private int arrivingStep;
    private List<Dock> docksUsed;

    /**
     * Constructor of class ElectricBike.
     * @param company The EB's operating company. Must not be null.
     * @param location The EB's starting {@link Location}. Must not be null.
     * @param targetLocation The EB's final destination {@link Location}. Must not be null.
     * @param id The identificator of the bike.
     * @param batteryCapacity The maximum capacity of the battery.
     * @throws NullPointerException If company, location, or targetLocation is null.
     * @throws IllegalArgumentException If id is invalid.
     */
    public ElectricBike(EBCompany company, Location location, Location targetLocation, String id, int batteryCapacity)
    {
        if (company==null) {
            throw new NullPointerException("Company cannot be null");
        }
        if (location ==null) {
            throw new NullPointerException("Location cannot be null");
        }
        if (targetLocation== null) {
            throw new NullPointerException("TargetLocation cannot be null");
        }
        if (id ==null || id.length()> 6) {
            throw new IllegalArgumentException("The id must have exactly 5 or characters.");
        }
        if (batteryCapacity< 0) {
            throw new IllegalArgumentException("Battery capacity cannot be negative.");
        }

        this.company= company;
        this.location=location;
        this.targetLocation=targetLocation;
        this.rechargingLocation= null;
        this.id_eB= id;
        this.batteryCapacity=batteryCapacity;
        this.batteryLevel= batteryCapacity;
        this.idleCount=0;
        this.wsCharged=0;
        this.chargesCount= 0;
        this.chargesCost= 0;
        this.arrivingStep = EBikeDemo.MAXSTEPS;
        this.docksUsed=new ArrayList<Dock>();
    }

    /**
     * @return The id of the electric bike.
     */
    public String getId_eB(){
        return id_eB;
    }

    /**
     * @return The company of the electric bike.
     */
    public EBCompany getCompany(){
        return company;
    }

    /**
     * @return The location of the electric bike.
     */
    public Location getLocation(){
        return location;
    }

    /**
     * @return The count of times the bike has been idle.
     */
    public int getIdleCount(){
        return idleCount;
    }

    /**
     * @return The maximum battery capacity.
     */
    public int getBatteryCapacity(){
        return batteryCapacity;
    }

    /**
     * @return The current battery level.
     */
    public int getBatteryLevel(){
        return batteryLevel;
    }

    /**
     * @return The number of charging stations visited.
     */
    public int getWsCharged(){
        return wsCharged;
    }

    /**
     * @return The total count of charges.
     */
    public int getChargesCount(){
        return chargesCount;
    }

    /**
     * @return The cost of charges.
     */
    public double getChargesCost(){
        return chargesCost;
    }

    /**
     * @return The pointer to the list's beginning .
     */
    public List<Dock> getDocksUsed(){
        return docksUsed;
    }

    /**
     * @return The simulation step in which the bike arrived at its target location.
     */
    public Integer getArrivingStep(){
        return arrivingStep;
    }

    public void setArrivingStep(int arrivingStep) {
        this.arrivingStep = arrivingStep;
    }

    public String locationToString(){
        String result=location.toString();
        if (rechargingLocation!=null) {
            result = result + ", " + rechargingLocation.toString();
        }
        result=result+ ", " +targetLocation.toString();
        return result;
    }

    @Override
    public String toString(){
        return getClass().getName()+ ": "+getId_eB()+ ", " +getBatteryCapacity()+ "wh, " 
        +getBatteryLevel() +"wh, " +getChargesCount() +", " +getChargesCost() +"€, " +getIdleCount()+
        ", "+locationToString();
    }

    /**
     * Set the current location.
     * @param location Where it is. Must not be null.
     * @throws NullPointerException If location is null.
     */
    public void setLocation(Location location)
    {
        if (location== null) {
            throw new NullPointerException("Location cannot be null");
        }
        this.location= location;
    }

    /**
     * Get the final target location.
     * @return Where this bike is ultimately headed.
     */
    public Location getTargetLocation()
    {
        return targetLocation;
    }

    /**
     * Get the temporary recharging location.
     * @return The {@link Location} of the next {@link BikeStation} to visit, or null if no recharge is planned.
     */
    public Location getRechargingLocation()
    {
        return rechargingLocation;
    }

    /**
     * Set the required final target location.
     * @param location Where to go. Must not be null.
     * @throws NullPointerException If location is null.
     */
    public void setTargetLocation(Location location)
    {
        if (location==null) {
            throw new NullPointerException("Location cannot be null");
        }
        targetLocation= location;
    }

    /**
     * Calculates the optimal route for the bike. 
     * If there isn't enough battery to reach the target, it attempts to find an intermediate 
     * {@link BikeStation} and sets it as the {@code rechargingLocation}.
     */
    public void calculateRoute()
    {
        rechargingLocation=null;
        if (!enoughBattery(targetLocation)) {
            rechargingLocation=calculateRechargingPosition();
        }
    }

    /**
     * Gets a string representation of the planned route, including the recharging stop if one exists.
     * @return A string showing the route: {@code currentLocation -> [rechargingLocation ->] targetLocation}.
     */
    public String getStringRoute()
    {
        if (rechargingLocation != null) {
            return location + " -> " + rechargingLocation + " -> " + targetLocation;
        }
        return location + " -> " + targetLocation;
    }

    /**
     * Checks if the current battery level is sufficient to cover a given distance.
     * @param target Destination location to check.
     * @return true if batteryLevel >= distance *EBCompany.MOVINGCOST, false otherwise.
     */
    public boolean enoughBattery(Location target)
    {
        boolean hasEnough=false;
        if (target!= null) {
            int requiredBattery=location.distance(target)*EBCompany.MOVINGCOST;
            if (batteryLevel>=requiredBattery){
                hasEnough= true;
            }
        }
        return hasEnough;
    }

    protected boolean isBetterStation(Location candidateLocation, Dock candidateDock,
    Location bestLocation, Dock bestDock)
    {
        double candidateDist = location.distance(candidateLocation)
            + candidateLocation.distance(targetLocation);
        double bestDist = location.distance(bestLocation)
            + bestLocation.distance(targetLocation);
        return candidateDist < bestDist;
    }

    protected Dock selectCandidateDock(BikeStation station)
    {
        Dock selected = null;
        if (station != null) {
            selected = station.getFreeDock(this);
        }
        return selected;
    }

    /**
     * Determines the optimal intermediate {@link BikeStation} to visit for recharging
     * if the bike cannot reach the final target directly.
     * Sets {@code rechargingLocation} to the chosen station's location.
     */

    protected Location calculateRechargingPosition()
    {
        Location bestLocation = null;
        Dock bestDock = null;

        Iterator<BikeStation> it = company.getStations().iterator();
        while (it.hasNext()) {
            BikeStation station = it.next();
            Location stationLocation = station.getLocation();
            if (!stationLocation.equals(location) && enoughBattery(stationLocation)) {
                Dock candidateDock = selectCandidateDock(station);
                if (candidateDock != null && (bestDock == null
                    || isBetterStation(stationLocation, candidateDock, bestLocation, bestDock))) {
                    bestLocation = stationLocation;
                    bestDock = candidateDock;
                }
            }
        }
        return bestLocation;
    }

    /**
     * Get the Manhattan-like distance to the final target location from the current location.
     * @return The distance to the target location.
     */
    public int distanceToTheTargetLocation()
    {
        return location.distance(targetLocation);
    }

    /**
     * Hook indicating whether this bike type should notify the company after a recharge.
     * @return true if the company must be notified, false otherwise
     */
    protected boolean shouldNotifyCompany()
    {
        return true;
    }

    /**
     * Simulates the recharging process when the bike arrives at a {@code rechargingLocation}.
     * The battery is charged to full capacity, the cost is calculated, and the route is recalculated.
     * Updates the battery level and total cost and recalculates the route
     */
    public void recharge()
    {
        BikeStation station = this.company.getBikeStation(this.location);
        if (station != null) {
            Dock freeDock = selectCandidateDock(station);
            if (freeDock!=null) {
                int neededWh= batteryCapacity-batteryLevel;
                double cost= freeDock.recharge(this);

                batteryLevel=batteryCapacity;
                wsCharged= wsCharged+neededWh;
                incrementCharges();
                incrementChargesCost(cost);
                docksUsed.add(freeDock);

                if (shouldNotifyCompany()) {
                    company.notifyCharge(freeDock, this);
                }
                calculateRoute();
            }
        }
    } 

    /**
     * Increments the count of recharges performed by this bike.
     */
    public void incrementCharges()
    {
        chargesCount++;
    }

    /**
     * Adds a cost amount to the total charges cost.
     * @param cost The cost of the recharge to add
     */
    public void incrementChargesCost(double cost)
    {
        chargesCost=Math.round((chargesCost + cost) * 100.0) / 100.0;
    }   

    /**
     * Carries out a single step of the bike's actions.
     * Moves one step towards the target (recharging or final) or stays idle.
     * Recharges if it arrives at a station or stays idle if it cannot move
     */
    public void act()
    {
        if (location.equals(targetLocation)) {
            idleCount++;
        } else if (rechargingLocation==null && !enoughBattery(targetLocation)) {
            idleCount++;
        } else {
            Location destination=targetLocation;
            if (rechargingLocation!=null) {
                destination= rechargingLocation;
            }
            moveTowards(destination);
            if (location.equals(targetLocation) && arrivingStep == EBikeDemo.MAXSTEPS) {
                arrivingStep = (EBikeDemo.MAXSTEPS - 1) - idleCount;
            }
            if (rechargingLocation!=null && location.equals(rechargingLocation)) {
                recharge();
            }
        }
    }
    //template method para un furuto, si algun tipo de bici altera la 
    //forma de moverse
    protected void moveTowards(Location destination)
    {
        location = location.nextLocation(destination);
        reduceBatteryLevel();
    }

    /**
     * Reduces the battery level by the cost of one movement step (defined in {@link EBCompany#MOVINGCOST}).
     * Ensures the battery level does not go below zero.
     */
    public void reduceBatteryLevel()
    {
        if(batteryLevel-EBCompany.MOVINGCOST >0){
            batteryLevel = batteryLevel-EBCompany.MOVINGCOST;
        }else{
            batteryLevel=0;
        }
    }

    /**
     * Checks if two electric bikes are equal by comparing their id
     * @param obj The object to compare with
     * @return true if both bikes have the same id or false 
     */
    @Override
    public boolean equals(Object obj)
    {
        boolean result=false;
        if (this==obj) {
            result=true;
        } else if (obj!=null && getClass()==obj.getClass()) {
            ElectricBike other=(ElectricBike) obj;
            result=id_eB.equals(other.getId_eB());
        }
        return result;
    }

    /**
     * Returns a hash code consistent with equals
     * @return The hash code of the id of the bike
     */
    @Override
    public int hashCode(){
        return id_eB.hashCode();
    }
}
