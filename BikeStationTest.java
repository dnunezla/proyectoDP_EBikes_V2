

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The test class BikeStationTest.
 *
 * @author  (your name)
 * @version (a version number or a date)
 */
public class BikeStationTest
{
    private EBCompany company;
    private BikeStation station;
    private Dock dock0;
    private Dock dock1;
    private Dock dock2;
    private Dock dock3;
    private ElectricBike bike;

    /**
     * Default constructor for test class BikeStationTest
     */
    public BikeStationTest()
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
        company= new EBCompany("test");
        station= new BikeStation("CC00", new Location(10, 5));
        dock0= new Dock("CC00_00", 20, 0.2f);
        dock1= new Dock("CC00_01", 40, 0.4f);
        dock2= new Dock("CC00_02", 60, 0.6f);
        dock3= new Dock("CC00_03", 80, 0.8f);
        station.addDock(dock1);
        station.addDock(dock3);
        station.addDock(dock0);
        station.addDock(dock2);
        bike = new ElectricBike(company, new Location(3, 3), new Location(7, 7), "EBCC00", 30);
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
        assertEquals("CC00", station.getId());
        assertEquals(new Location(10, 5), station.getLocation());
        assertEquals(0, new BikeStation("CC01", new Location(1, 1)).getDocks().size());
    }
    @Test
    public void testAddDock()
    {
        assertEquals(4, station.getDocks().size());
        assertEquals(dock3, station.getDocks().get(0));
        assertEquals(dock2, station.getDocks().get(1));
        assertEquals(dock1, station.getDocks().get(2));
        assertEquals(dock0, station.getDocks().get(3));
        station.addDock(dock2);
        station.addDock(new Dock("CC00_02", 60, 0.6));
        assertEquals(4, station.getDocks().size());
        station.addDock(null);
        assertEquals(4, station.getDocks().size());
        Dock other= new Dock("CC00_04", 100, 1.0);
        station.addDock(other);
        assertEquals(5, station.getDocks().size());
        assertEquals(other, station.getDocks().get(0));
    }
    @Test
    public void testGetFreeDock()
    {
        assertEquals(dock3, station.getFreeDock());
        dock3.setFree(false);
        assertEquals(dock2, station.getFreeDock());
        dock2.setFree(false);
        dock1.setFree(false);
        assertEquals(dock0, station.getFreeDock());
        dock0.setFree(false);
        assertEquals(null, station.getFreeDock());
        assertEquals(null, new BikeStation("CC01", new Location(1, 1)).getFreeDock());
    }
    @Test
    public void testGetNumberEBRecharged()
    {
        assertEquals(0,station.getNumberEBRecharged());
        bike.act();
        bike.act();
        dock3.recharge(bike);
        assertEquals(1, station.getNumberEBRecharged());
        ElectricBike other= new ElectricBike(company, new Location(3, 3), new Location(7, 7), "EBCC01", 30);
        other.act();
        dock1.recharge(other);
        assertEquals(2, station.getNumberEBRecharged());
    }
    @Test
    public void testToString()
    {
        String other= "(BikeStation: CC00, 0, 10-5)"+ "\n" +dock3 + "\n" +dock2 + "\n" + dock1 + "\n" +dock0;
        assertEquals(other, station.toString());
        
        bike.act();
        dock3.recharge(bike);
        other= "(BikeStation: CC00, 1, 10-5)"+ "\n"+ dock3 + "\n(" +bike+ ")\n" +dock2 + "\n" +dock1 + "\n" + dock0;
        assertEquals(other, station.toString());
    }
    @Test
    public void testEquals()
    {
        assertTrue(station.equals(station));
        assertTrue(station.equals(new BikeStation("CC00", new Location(10, 5))));
        assertFalse(station.equals(new BikeStation("CC00",new Location(1, 1))));
        assertFalse(station.equals(new BikeStation("CC01", new Location(10, 5))));
        assertFalse(station.equals(null));
        assertFalse(station.equals("CC00"));
    }
}