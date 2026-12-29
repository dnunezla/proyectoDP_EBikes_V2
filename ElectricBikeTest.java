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
    private Dock ultraFastDock1;
    private Dock priorityDock1;

    private ElectricBike commonBike;
    private ElectricBike urbanBike;
    private ElectricBike priorityBike;
    private ElectricBike premiumBike;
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
        EBCompany.resetCompanyForTests();
        company = EBCompany.getInstance("TestCompany");

        BikeStation station0 = new BikeStation("CC00", new Location(10, 5));
        station0.addDock(new StandardDock("CC00_03", 80, 0.8));

        BikeStation station1 = new BikeStation("CC01", new Location(10, 11));
        ultraFastDock1 = new UltraFastDock("CC01_03", 80, 0.8);
        priorityDock1 = new PriorityDock("CC01_02", 60, 0.6);
        station1.addDock(new StandardDock("CC01_01", 80, 0.8));
        station1.addDock(new SolarDock("CC01_00", 40, 0.2));
        station1.addDock(ultraFastDock1);
        station1.addDock(priorityDock1);

        company.addBikeStation(station0);
        company.addBikeStation(station1);

        Location start = new Location(10, 13);
        Location target = new Location(1, 1);
        commonBike = new CommonEB(company, start, target, "EBCC00", 15);
        urbanBike = new UrbanEB(company, start, target, "EBCC01", 30);
        priorityBike = new PriorityEB(company, start, target, "EBCC02", 30);
        premiumBike = new PremiumEB(company, start, target, "EBCC03", 30);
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
        assertEquals("EBCC00", commonBike.getId_eB());
        assertEquals(company, commonBike.getCompany());
        assertEquals(new Location(10, 13), commonBike.getLocation());
        assertEquals(new Location(1, 1), commonBike.getTargetLocation());
        assertNull(commonBike.getRechargingLocation());
        assertEquals(15, commonBike.getBatteryCapacity());
        assertEquals(15, commonBike.getBatteryLevel());
        assertEquals(0, commonBike.getIdleCount());
        assertEquals(0, commonBike.getWsCharged());
        assertEquals(0, commonBike.getChargesCount());
        assertEquals(0.0, commonBike.getChargesCost(), 0.001);
        assertEquals(0, commonBike.getDocksUsed().size());

        assertTrue(urbanBike instanceof UrbanEB);
        assertTrue(priorityBike instanceof PriorityEB);
        assertTrue(premiumBike instanceof PremiumEB);
    }
    @Test
    public void testEnoughBattery()
    {
        assertTrue(commonBike.enoughBattery(new Location(10, 11)));
        assertTrue(commonBike.enoughBattery(new Location(10, 10)));
        assertFalse(commonBike.enoughBattery(new Location(1, 1)));
        assertFalse(commonBike.enoughBattery(null));
        assertTrue(urbanBike.enoughBattery(new Location(12, 13)));
    }
    @Test
    public void testCalculateRoute()
    {
        ElectricBike b = new UrbanEB(company, new Location(1, 1), new Location(3, 3), "EBCC10", 30);
        b.calculateRoute();
        assertNull(b.getRechargingLocation());

        premiumBike.calculateRoute();
        assertEquals(new Location(10, 11), premiumBike.getRechargingLocation());
    }
    @Test
    public void testRechargeBySubclass()
    {
        premiumBike.setLocation(new Location(10, 11));
        premiumBike.reduceBatteryLevel();
        premiumBike.reduceBatteryLevel();
        premiumBike.recharge();

        assertEquals(1, premiumBike.getChargesCount());
        assertTrue(premiumBike.getDocksUsed().contains(ultraFastDock1));
        assertTrue(ultraFastDock1.getBikesRecharged().contains(premiumBike));

        priorityBike.setLocation(new Location(10, 11));
        priorityBike.reduceBatteryLevel();
        priorityBike.recharge();

        assertEquals(1, priorityBike.getChargesCount());
        assertTrue(priorityBike.getDocksUsed().contains(priorityDock1));
        assertTrue(priorityDock1.getBikesRecharged().contains(priorityBike));
    }
    @Test
    public void testAct(){
        commonBike.calculateRoute();
        assertEquals(new Location(10, 11), commonBike.getRechargingLocation());
        commonBike.act();
        assertEquals(new Location(10, 12), commonBike.getLocation());
        assertEquals(10, commonBike.getBatteryLevel());
        assertEquals(0, commonBike.getChargesCount());

        ElectricBike b = new CommonEB(company, new Location(1, 1), new Location(3, 3), "EBCC20", 30);
        b.calculateRoute();
        b.act();
        assertEquals(new Location(2, 2), b.getLocation());
        b.act();
        assertEquals(new Location(3, 3), b.getLocation());
        assertEquals(0, b.getIdleCount());
        b.act();
        assertEquals(1, b.getIdleCount());
    }
    @Test
    public void testToString(){
        assertEquals("CommonEB: EBCC00, 15wh, 15wh, 0, 0.0€, 0, 10-13, 1-1", commonBike.toString());
        assertEquals("PriorityEB: EBCC02, 30wh, 30wh, 0, 0.0€, 0, 10-13, 1-1", priorityBike.toString());
    }
    @Test
    public void testDistanceToTheTargetLocation(){
        assertEquals(12, commonBike.distanceToTheTargetLocation());
        ElectricBike b = new UrbanEB(company, new Location(1, 1), new Location(3, 3), "EBCC21", 30);
        assertEquals(2, b.distanceToTheTargetLocation());
    }
    @Test
    public void testGetStringRoute()
    {
        assertEquals("10-13 -> 1-1", commonBike.getStringRoute());
        assertEquals("10-13 -> 1-1", urbanBike.getStringRoute());
    }
    @Test
    public void testGetArrivingStep(){
        assertEquals(EBikeDemo.MAXSTEPS, urbanBike.getArrivingStep());
        urbanBike.act();
        urbanBike.act();
        assertEquals(EBikeDemo.MAXSTEPS, urbanBike.getArrivingStep());

        ElectricBike b=new UrbanEB(company, new Location(1, 1), new Location(2, 2), "EBCC30", 30);
        b.calculateRoute();
        b.act();
        assertEquals(EBikeDemo.MAXSTEPS-1, b.getArrivingStep());
        b.act();
        assertEquals(EBikeDemo.MAXSTEPS-1, b.getArrivingStep());
    }
    @Test
    public void testIncrementCharges()
    {
        assertEquals(0, commonBike.getChargesCount());
        commonBike.incrementCharges();
        assertEquals(1, commonBike.getChargesCount());
        commonBike.incrementCharges();
        assertEquals(2, commonBike.getChargesCount());
    }
    @Test
    public void testIncrementChargesCost()
    {
        assertEquals(0.0, commonBike.getChargesCost(), 0.001);
        commonBike.incrementChargesCost(8.0);
        assertEquals(8.0, commonBike.getChargesCost(), 0.001);
        commonBike.incrementChargesCost(4.5);
        assertEquals(12.5, commonBike.getChargesCost(), 0.001);
    }
    @Test
    public void testReduceBatteryLevel()
    {
       assertEquals(15, commonBike.getBatteryLevel());
        commonBike.reduceBatteryLevel();
        assertEquals(10, commonBike.getBatteryLevel());
        commonBike.reduceBatteryLevel();
        assertEquals(5, commonBike.getBatteryLevel());
        commonBike.reduceBatteryLevel();
        assertEquals(0, commonBike.getBatteryLevel());
        commonBike.reduceBatteryLevel();
        assertEquals(0, commonBike.getBatteryLevel());
    }
    @Test
    public void testEquals()
    {
        assertTrue(commonBike.equals(commonBike));
        assertTrue(commonBike.equals(new CommonEB(company, new Location(0, 0), new Location(2, 2), "EBCC00", 40)));
        assertFalse(commonBike.equals(urbanBike));
        assertFalse(commonBike.equals(null));
        assertFalse(commonBike.equals("EBCC00"));
    }
}