import java.util.ArrayList;
import java.util.List;
/**
 * Model a dock unit within a {@link BikeStation}.
 * It tracks its charging capabilities, fee, and the electric bikes it has recharged.
 * @author David J. Barnes and Michael Kölling
 * @author DP classes 
 * @version 2026.10.13
 */
public abstract class Dock
{
    // instance variables - replace the example below with your own
    private String idDock;
    private int chargingSpeed;
    private double chargingFee;
    private List<ElectricBike> bikesRecharged;
    private double amountCollected;
    private boolean free;

    /**
     * Constructor for objects of class Dock
     * Creates a new dock with its id, charging speed, and fee
     * @param id The dock identifier (must have 7 characters)
     * @param speed The charging speed in wh
     * @param fee The price per wh charged
     * @throws IllegalArgumentException If the id is null, has not 7 characters, or if speed or fee are negative
     */
    public Dock(String id, int speed, double fee){
        if(id==null || id.length()>8){
            throw new IllegalArgumentException("THe idDock has not 7 or 8 characters or it points at null");
        }
        if (speed < 0) {
            throw new IllegalArgumentException("Charging speed cannot be negative");
        }
        if (fee < 0) {
            throw new IllegalArgumentException("Charging fee cannot be negative");
        }
        this.idDock= id;
        this.chargingSpeed= speed;
        this.chargingFee = Math.round(fee * 100.0) / 100.0;
        this.bikesRecharged = new ArrayList<ElectricBike>();
        this.amountCollected = 0;
        this.free=true;
    }

    /**
     * Checks whether this dock is compatible with the given bike.
     * @param bike The bike to check
     * @return true if the bike can be recharged here
     */
    public abstract boolean isCompatible(ElectricBike bike);

    /**
     * Returns a string representation of the dock, including its ID, speed, fee, and the number of EVs recharged.
     * @return A string representation of the dock
     */
    @Override
    public String toString(){
        String result="(" + getClass().getSimpleName()+ ": " + idDock + ", " + chargingSpeed + "wh, " + 
            chargingFee + "€, " +getNumberEBRecharged()+ ", "+ getAmountCollected()+"€)";
        return result;
    }    

    /**
     * @return The total number of {@link ElectricBike}s that have been recharged by this dock
     */
    public int getNumberEBRecharged(){
        int result=0;
        if (bikesRecharged!= null){
            result=bikesRecharged.size();
        }
        return result;
    }

    /**
     * Simulates the charging process for an {@link ElectricBike}
     * Increases the amount collected and registers the bike as recharged
     * @return The cost of the recharge.
     * @param bike The electric bike to recharge
     */
    public final double recharge(ElectricBike bike){
        if (bike == null || bike.getBatteryLevel() >= bike.getBatteryCapacity()) {
            return 0.0;
        }
        if (!isCompatible(bike)) {
            return 0.0;
        }

        int whToCharge = bike.getBatteryCapacity() - bike.getBatteryLevel();
        double cost = calculateCost(whToCharge);

        addBikeRecharged(bike);
        updateAmountCollected(cost);
        return cost;
    }

    /**
     * Calculates the recharge cost for the given energy amount.
     * Subclasses may override this hook to apply discounts or surcharges
     * without altering {@link #getChargingFee()}.
     *
     * @param whToCharge energy to supply in Wh
     * @return recharge cost in EUR
     */
    protected double calculateCost(int whToCharge) {
        return whToCharge * getChargingFee();
    }

    /**
     * @return The identifier of the dock
     */
    public String getIdDock() {
        return this.idDock;
    }

    /**
     * @return The charging speed of the dock
     */
    public int getChargingSpeed() {
        return this.chargingSpeed;
    }

    /**
     * @return The fee for recharging
     */
    public double getChargingFee() {
        return this.chargingFee;
    }

    /**
     * @return The list of recharged bikes
     */
    public List<ElectricBike> getBikesRecharged() {
        return this.bikesRecharged;
    }

    /**
     * @return The total amount collected
     */
    public double getAmountCollected() {
        return amountCollected;
    }

    /**
     * Checks if the dock is free
     * @return true if free, if not false
     */
    public boolean isFree() {
        return this.free;
    }

    /**
     * Sets the availability status of the dock
     * @param free The new free status
     */
    public void setFree(boolean free) {
        this.free = free;
    }

    /**
     * Adds an electric bike to the list of recharged bikes if it is not null.
     * @param bike The electric bike to add
     */
    public void addBikeRecharged(ElectricBike bike) {
        if (bike!=null) {
            this.bikesRecharged.add(bike);
        }
    }

    /**
     * Adds the money from a recharge to the total amount collected by the dock
     * @param amount The amount of money to add
     */
    public void updateAmountCollected(double amount) {
        this.amountCollected = Math.round((this.amountCollected + amount) * 100.0) / 100.0;
    }

    /**
     * Checks if two docks are equal by comparing their id
     * @param obj The object to compare with
     * @return true if both docks have the same id, false if not
     */
    public boolean equals(Object obj)
    {
        boolean equal=false;
        if (this==obj) {
            equal=true;
        } else {
            if (obj!=null && getClass()==obj.getClass()) {
                Dock other=(Dock) obj;
                if (idDock.equals(other.idDock)) {
                    equal=true;
                }
            }
        }
        return equal;
    }

    /**
     * Returns a hash code consistent with equals
     * @return The hash code of the id of the dock
     */
    @Override
    public int hashCode(){
        return idDock.hashCode();
    }
}
