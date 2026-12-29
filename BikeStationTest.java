import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.ArrayList;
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
    private Dock standardDock;
    private Dock priorityDock;
    private Dock solarDock;
    private Dock ultraFastDock;

    private ElectricBike commonBike;
    private ElectricBike urbanBike;
    private ElectricBike priorityBike;
    private ElectricBike premiumBike;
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
        EBCompany.resetCompanyForTests();
        company = EBCompany.getInstance("TestCompany");
        
        station= new BikeStation("CC00", new Location(10, 5));
        
        standardDock = new StandardDock("CC00_00", 20, 0.2);
        priorityDock = new PriorityDock("CC00_01", 40, 0.4);
        solarDock = new SolarDock("CC00_02", 60, 0.6);
        ultraFastDock = new UltraFastDock("CC00_03", 80, 0.8);
        
        station.addDock(priorityDock);
        station.addDock(ultraFastDock);
        station.addDock(standardDock);
        station.addDock(solarDock);
        
        Location start = new Location(3, 3);
        Location target = new Location(7, 7);
        commonBike = new CommonEB(company, start, target, "EB_COM", 30);
        urbanBike = new UrbanEB(company, start, target, "EB_URB", 30);
        priorityBike = new PriorityEB(company, start, target, "EB_PRI", 30);
        premiumBike = new PremiumEB(company, start, target, "EB_PRE", 30);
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
        assertTrue(station.getDocks().contains(standardDock));
        assertTrue(station.getDocks().contains(priorityDock));
        assertTrue(station.getDocks().contains(solarDock));
        assertTrue(station.getDocks().contains(ultraFastDock));
        
        station.addDock(solarDock);
        station.addDock(new SolarDock("CC00_02", 60, 0.6));
        assertEquals(4, station.getDocks().size());
        
        station.addDock(null);
        assertEquals(4, station.getDocks().size());
        
        Dock other = new UltraFastDock("CC00_04", 100, 1.0);
        station.addDock(other);
        assertEquals(5, station.getDocks().size());
        List<Dock> ordered = new ArrayList<>(station.getDocks());
        assertTrue(ordered.contains(other));
    }
    @Test
    public void testGetFreeDock()
    {
        assertNotNull(station.getFreeDock());
        assertEquals(standardDock, station.getFreeDock(commonBike));

        Dock freeUrban = station.getFreeDock(urbanBike);
        assertNotNull(freeUrban);
        assertTrue(freeUrban.isCompatible(urbanBike));

        assertEquals(priorityDock, station.getFreeDock(priorityBike));
        assertEquals(ultraFastDock, station.getFreeDock(premiumBike));

        standardDock.setFree(false);
        assertEquals(solarDock, station.getFreeDock(urbanBike));
        solarDock.setFree(false);
        assertNull(station.getFreeDock(urbanBike));

        assertNull(station.getFreeDock(null));
        assertNull(new BikeStation("CC01", new Location(1, 1)).getFreeDock());
    }
    @Test
    public void testGetNumberEBRecharged()
    {
        commonBike.act();
        commonBike.act();
        assertEquals(standardDock, station.rechargeBike(commonBike));

        urbanBike.act();
        urbanBike.act();
        assertEquals(solarDock, station.rechargeBike(urbanBike));

        priorityBike.act();
        priorityBike.act();
        assertEquals(priorityDock, station.rechargeBike(priorityBike));

        premiumBike.act();
        premiumBike.act();
        assertEquals(ultraFastDock, station.rechargeBike(premiumBike));

        assertEquals(4, station.getNumberEBRecharged());
    }
    @Test
    public void testToString()
    {
        String expectedBefore = "(BikeStation: CC00, 0, 10-5)"
                + "\n" + ultraFastDock
                + "\n" + solarDock
                + "\n" + priorityDock
                + "\n" + standardDock;
        assertEquals(expectedBefore, station.toString());

        commonBike.act();
        commonBike.act();
        Dock usedDock = station.rechargeBike(commonBike);
        assertNotNull(usedDock);

        String expectedAfter = "(BikeStation: CC00, 1, 10-5)"
                + "\n" + ultraFastDock
                + "\n" + solarDock
                + "\n" + priorityDock
                + "\n" + standardDock
                + "\n(" + commonBike + ")";
        assertEquals(expectedAfter, station.toString());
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