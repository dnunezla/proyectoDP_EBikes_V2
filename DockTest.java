import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The test class DockTest.
 *
 * @author  (your name)
 * @version (a version number or a date)
 */
public class DockTest
{
    private EBCompany company;
    private Dock standardDock;
    private Dock priorityDock;
    private Dock solarDock;
    private Dock ultraFastDock;

    private ElectricBike commonBike;
    private ElectricBike urbanBike;
    private ElectricBike priorityBike;
    private ElectricBike premiumBike;
    private ElectricBike fullBatteryBike;
    /**
     * Default constructor for test class DockTest
     */
    public DockTest() {
    }

    /**
     * Sets up the test fixture.
     *
     * Called before every test case method.
     */
    @BeforeEach
    public void setUp(){
        EBCompany.resetCompanyForTests();
        company = EBCompany.getInstance("TestCompany");
        standardDock = new StandardDock("CC00_00", 80, 0.8);
        priorityDock = new PriorityDock("CC00_01", 60, 0.6);
        solarDock = new SolarDock("CC00_02", 40, 0.2);
        ultraFastDock = new UltraFastDock("CC00_03", 80, 0.8);

        Location start = new Location(3, 3);
        Location target = new Location(7, 7);
        commonBike = new CommonEB(company, start, target, "EBCC00", 30);
        urbanBike = new UrbanEB(company, start, target, "EBCC01", 30);
        priorityBike = new PriorityEB(company, start, target, "EBCC02", 30);
        premiumBike = new PremiumEB(company, start, target, "EBCC03", 30);
        fullBatteryBike = new CommonEB(company, start, target, "EBCC04", 30);
    }

    /**
     * Tears down the test fixture.
     *
     * Called after every test case method.
     */
    @AfterEach
    public void tearDown(){
    }

    @Test
    public void testConstructor(){
        assertEquals("CC00_03", ultraFastDock.getIdDock());
        assertEquals(80, ultraFastDock.getChargingSpeed());
        assertEquals(0.8, ultraFastDock.getChargingFee(), 0.001);
        assertEquals(0, ultraFastDock.getNumberEBRecharged());
        assertEquals(0.0, ultraFastDock.getAmountCollected(), 0.001);
        assertTrue(ultraFastDock.isFree());
    }

    @Test
    public void testToString(){
        assertEquals("(Dock: CC00_00, 80wh, 0.8€, 0, 0.0€)", standardDock.toString());

        commonBike.act();
        commonBike.act();
        standardDock.recharge(commonBike);
        assertEquals("(Dock: CC00_00, 80wh, 0.8€, 1, 8.0€)", standardDock.toString());
    }

    @Test
    public void testRechargeCompatibilityAndCosts(){
        // Incompatible bikes should not be recharged
        assertEquals(0.0, priorityDock.recharge(commonBike), 0.001);
        assertEquals(0, priorityDock.getNumberEBRecharged());

        assertEquals(0.0, ultraFastDock.recharge(commonBike), 0.001);
        assertEquals(0, ultraFastDock.getNumberEBRecharged());

        // SolarDock applies 10% discount for UrbanEB (10wh * 0.2 * 0.9 = 1.8)
        urbanBike.act();
        urbanBike.act();
        double solarCost = solarDock.recharge(urbanBike);
        assertEquals(1.8, solarCost, 0.001);

        // UltraFastDock applies 10% surcharge for PremiumEB (10wh * 0.8 * 1.1 = 8.8)
        premiumBike.act();
        premiumBike.act();
        double ultraCost = ultraFastDock.recharge(premiumBike);
        assertEquals(8.8, ultraCost, 0.001);

        // PriorityDock accepts PriorityEB
        priorityBike.act();
        priorityBike.act();
        double priorityCost = priorityDock.recharge(priorityBike);
        assertTrue(priorityCost > 0.0);
    }

    @Test
    public void testRechargeFullBattery(){
        double cost = standardDock.recharge(fullBatteryBike);
        assertEquals(0.0, cost, 0.001);
        assertEquals(0, standardDock.getNumberEBRecharged());
        assertEquals(0.0, standardDock.getAmountCollected(), 0.001);
    }

    @Test
    public void testAddBikeRecharged(){
        standardDock.addBikeRecharged(commonBike);
        assertEquals(1, standardDock.getNumberEBRecharged());
        assertTrue(standardDock.getBikesRecharged().contains(commonBike));

        standardDock.addBikeRecharged(commonBike);
        assertEquals(1, standardDock.getNumberEBRecharged());

        standardDock.addBikeRecharged(fullBatteryBike);
        assertEquals(2, standardDock.getNumberEBRecharged());

        standardDock.addBikeRecharged(null);
        assertEquals(2, standardDock.getNumberEBRecharged());
    }

    @Test
    public void testGetNumberEBRecharged(){
        assertEquals(0, standardDock.getNumberEBRecharged());
        standardDock.addBikeRecharged(commonBike);
        assertEquals(1, standardDock.getNumberEBRecharged());
        standardDock.addBikeRecharged(fullBatteryBike);
        assertEquals(2, standardDock.getNumberEBRecharged());
    }

    @Test
    public void testUpdateAmountCollected(){
        standardDock.updateAmountCollected(5.0);
        assertEquals(5.0, standardDock.getAmountCollected(), 0.001);
        standardDock.updateAmountCollected(2.5);
        assertEquals(7.5, standardDock.getAmountCollected(), 0.001);
    }

    @Test
    public void testEquals(){
        assertTrue(ultraFastDock.equals(ultraFastDock));
        assertTrue(ultraFastDock.equals(new UltraFastDock("CC00_03", 20, 0.2)));
        assertFalse(ultraFastDock.equals(new UltraFastDock("CC00_02", 80, 0.8)));
        assertFalse(ultraFastDock.equals(null));
        assertFalse(ultraFastDock.equals("CC00_03"));
    }
}