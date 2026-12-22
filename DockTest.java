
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
    private Dock dock;
    private ElectricBike bike;
    private ElectricBike fullBattery;
    /**
     * Default constructor for test class DockTest
     */
    public DockTest()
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
        company=new EBCompany("Test Company");
        dock= new Dock("CC00_03", 80, 0.8);
        bike= new ElectricBike(company, new Location(3, 3), new Location(7, 7), "EBCC00", 30);
        fullBattery= new ElectricBike(company, new Location(3, 3), new Location(7, 7), "EBCC01", 30);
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
    public void testConstructor()
    {
        assertEquals("CC00_03", dock.getIdDock());
        assertEquals(80, dock.getChargingSpeed());
        assertEquals(0.8, dock.getChargingFee(), 0.001);
        assertEquals(0, dock.getNumberEBRecharged());
        assertEquals(0.0, dock.getAmountCollected(), 0.001);
        assertTrue(dock.isFree());
    }
    @Test
    public void testToString()
    {
        assertEquals("(Dock: CC00_03, 80wh, 0.8€, 0, 0.0€)", dock.toString());
        bike.act();
        bike.act();
        dock.recharge(bike);
        assertEquals("(Dock: CC00_03, 80wh, 0.8€, 1, 8.0€)", dock.toString());
    }
    @Test
    public void testRecharge()
    {
        bike.act();
        bike.act();
        assertEquals(20, bike.getBatteryLevel());
        double cost= dock.recharge(bike);
        assertEquals(8.0, cost, 0.001);
        assertEquals(1, dock.getNumberEBRecharged());
        assertTrue(dock.getBikesRecharged().contains(bike));
        assertEquals(8.0, dock.getAmountCollected(), 0.001);
        assertTrue(dock.isFree());
    }
    @Test
    public void testRechargeFullBattery()
    {
        double cost= dock.recharge(fullBattery);
        assertEquals(0.0, cost, 0.001);
        assertEquals(0, dock.getNumberEBRecharged());
        assertEquals(0.0, dock.getAmountCollected(), 0.001);
    }
    @Test
    public void testAddBikeRecharged()
    {
        dock.addBikeRecharged(bike);
        assertEquals(1, dock.getNumberEBRecharged());
        assertTrue(dock.getBikesRecharged().contains(bike));
        dock.addBikeRecharged(bike);
        assertEquals(1, dock.getNumberEBRecharged());
        dock.addBikeRecharged(fullBattery);
        assertEquals(2, dock.getNumberEBRecharged());
        dock.addBikeRecharged(null);
        assertEquals(2, dock.getNumberEBRecharged());
    }
    @Test
    public void testGetNumberEBRecharged()
    {
        assertEquals(0, dock.getNumberEBRecharged());
        dock.addBikeRecharged(bike);
        assertEquals(1, dock.getNumberEBRecharged());
        dock.addBikeRecharged(fullBattery);
        assertEquals(2, dock.getNumberEBRecharged());
    }
    @Test
    public void testUpdateAmountCollected()
    {
        dock.updateAmountCollected(5.0);
        assertEquals(5.0, dock.getAmountCollected(), 0.001);
        dock.updateAmountCollected(2.5);
        assertEquals(7.5, dock.getAmountCollected(), 0.001);
    }
    @Test
    public void testEquals()
    {
        assertTrue(dock.equals(dock));
        assertTrue(dock.equals(new Dock("CC00_03", 20, 0.2)));
        assertFalse(dock.equals(new Dock("CC00_02", 80, 0.8)));
        assertFalse(dock.equals(null));
        assertFalse(dock.equals("CC00_03"));
    }
}