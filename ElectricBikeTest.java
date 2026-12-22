

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The test class ElectricBikeTest.
 *
 * @author  (your name)
 * @version (a version number or a date)
 */
public class ElectricBikeTest
{
    private EBCompany company;
    private BikeStation station0;
    private BikeStation station1;
    private Dock dock0;
    private Dock dock1;
    private ElectricBike bike;
    private ElectricBike bike2;
    /**
     * Default constructor for test class ElectricBikeTest
     */
    public ElectricBikeTest()
    {
    }
    /**
     * Sets up the test fixture.
     *
     * Called before every test case method.
     */
    @BeforeEach
    public void setUp()
    {
        company= new EBCompany("Test Company");
        station0= new BikeStation("CC00", new Location(10, 5));
        dock0= new Dock("CC00_03", 80, 0.8);
        station0.addDock(dock0);
        station1= new BikeStation("CC01", new Location(10, 11));
        dock1= new Dock("CC01_03", 80, 0.8);
        station1.addDock(dock1);
        company.addBikeStation(station0);
        company.addBikeStation(station1);
        bike= new ElectricBike(company, new Location(10, 13), new Location(1, 1), "EBCC00", 15);
        bike2= new ElectricBike(company, new Location(1, 1), new Location(3, 3), "EBCC01", 30);
    }
    /**
     * Tears down the test fixture.
     *
     * Called after every test case method.
     */
    @AfterEach
    public void tearDown()
    {
    }
    @Test
    public void testCreation()
    {
        assertEquals("EBCC00", bike.getId_eB());
        assertEquals(company, bike.getCompany());
        assertEquals(new Location(10, 13), bike.getLocation());
        assertEquals(new Location(1, 1), bike.getTargetLocation());
        assertEquals(null, bike.getRechargingLocation());
        assertEquals(15, bike.getBatteryCapacity());
        assertEquals(15, bike.getBatteryLevel());
        assertEquals(0, bike.getIdleCount());
        assertEquals(0, bike.getWsCharged());
        assertEquals(0, bike.getChargesCount());
        assertEquals(0.0, bike.getChargesCost(), 0.001);
        assertEquals(0, bike.getDocksUsed().size());
    }
    @Test
    public void testEnoughBattery()
    {
        assertTrue(bike.enoughBattery(new Location(10, 11)));
        assertTrue(bike.enoughBattery(new Location(10, 10)));
        assertFalse(bike.enoughBattery(new Location(1, 1)));
        assertFalse(bike.enoughBattery(null));
        assertTrue(bike2.enoughBattery(new Location(3, 3)));
    }
    @Test
    public void testCalculateRoute()
    {
        bike2.calculateRoute();
        assertEquals(null, bike2.getRechargingLocation());
        bike.calculateRoute();
        assertEquals(new Location(10, 11), bike.getRechargingLocation());
    }
    @Test
    public void testCalculateRechargingPosition()
    {
        bike.calculateRechargingPosition();
        assertEquals(new Location(10, 11), bike.getRechargingLocation());
        ElectricBike b = new ElectricBike(company, new Location(0, 0), new Location(19, 19), "EBCC02", 10);
        b.calculateRechargingPosition();
        assertEquals(null, b.getRechargingLocation());
    }
    @Test
    public void testRecharge()
    {
        bike.setLocation(new Location(10, 11));
        bike.reduceBatteryLevel();
        bike.reduceBatteryLevel();
        assertEquals(5, bike.getBatteryLevel());
        bike.recharge();
        assertEquals(15, bike.getBatteryLevel());
        assertEquals(10, bike.getWsCharged());
        assertEquals(1, bike.getChargesCount());
        assertEquals(8.0, bike.getChargesCost(), 0.001);
        assertEquals(1, bike.getDocksUsed().size());
        assertTrue(bike.getDocksUsed().contains(dock1));
        assertTrue(dock1.getBikesRecharged().contains(bike));
    }
    @Test
    public void testAct()
    {
        bike.calculateRoute();
        bike.act();
        assertEquals(new Location(10, 12), bike.getLocation());
        assertEquals(10, bike.getBatteryLevel());
        assertEquals(0, bike.getChargesCount());
        bike.act();
        assertEquals(new Location(10, 11), bike.getLocation());
        assertEquals(15, bike.getBatteryLevel());
        assertEquals(1, bike.getChargesCount());
        bike.act();
        assertEquals(new Location(10, 11), bike.getLocation());
        assertEquals(1, bike.getIdleCount());
        bike2.calculateRoute();
        bike2.act();
        assertEquals(new Location(2, 2), bike2.getLocation());
        bike2.act();
        assertEquals(new Location(3, 3), bike2.getLocation());
        assertEquals(0, bike2.getIdleCount());
        bike2.act();
        assertEquals(new Location(3, 3), bike2.getLocation());
        assertEquals(1, bike2.getIdleCount());
    }
    @Test
    public void testToString()
    {
        assertEquals("ElectricBike: EBCC00, 15wh, 15wh, 0, 0.0€, 0, 10-13, 1-1", bike.toString());
        bike.calculateRoute();
        assertEquals("ElectricBike: EBCC00, 15wh, 15wh, 0, 0.0€, 0, 10-13, 10-11, 1-1", bike.toString());
    }
    @Test
    public void testLocationToString()
    {
        assertEquals("10-13, 1-1", bike.locationToString());
        bike.calculateRoute();
        assertEquals("10-13, 10-11, 1-1", bike.locationToString());
    }
    @Test
    public void testGetStringRoute()
    {
        assertEquals("10-13 -> 1-1", bike.getStringRoute());
        assertEquals("1-1 -> 3-3", bike2.getStringRoute());
    }
    @Test
    public void testGetArrivingStep()
    {
       int step= bike2.getArrivingStep();
       assertEquals(50, step);
       bike2.act();
       bike2.act();
       step= bike2.getArrivingStep();
       assertEquals(49, step);
       bike2.act();
       step= bike2.getArrivingStep();
       assertEquals(48, step);
    }
    @Test
    public void testIncrementCharges()
    {
        assertEquals(0, bike.getChargesCount());
        bike.incrementCharges();
        assertEquals(1, bike.getChargesCount());
        bike.incrementCharges();
        assertEquals(2, bike.getChargesCount());
    }
    @Test
    public void testIncrementChargesCost()
    {
        assertEquals(0.0, bike.getChargesCost(),0.001);
        bike.incrementChargesCost(8.0);
        assertEquals(8.0, bike.getChargesCost(), 0.001);
        bike.incrementChargesCost(4.5);
        assertEquals(12.5,bike.getChargesCost(), 0.001);
    }
    @Test
    public void testReduceBatteryLevel()
    {
        assertEquals(15, bike.getBatteryLevel());
        bike.reduceBatteryLevel();
        assertEquals(10, bike.getBatteryLevel());
        bike.reduceBatteryLevel();
        assertEquals(5, bike.getBatteryLevel());
        bike.reduceBatteryLevel();
        assertEquals(0,bike.getBatteryLevel());
        bike.reduceBatteryLevel();
        assertEquals(0, bike.getBatteryLevel());
    }
    @Test
    public void testDistanceToTheTargetLocation()
    {
        assertEquals(12, bike.distanceToTheTargetLocation());
        assertEquals(2, bike2.distanceToTheTargetLocation());
    }
    @Test
    public void testEquals()
    {
        assertTrue(bike.equals(bike));
        assertTrue(bike.equals(new ElectricBike(company, new Location(0, 0), new Location(2, 2), "EBCC00", 40)));
        assertFalse(bike.equals(bike2));
        assertFalse(bike.equals(null));
        assertFalse(bike.equals("EBCC00"));
    }
}