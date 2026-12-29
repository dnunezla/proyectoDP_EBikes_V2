

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The test class EBCompanyTest.
 *
 * @author  (your name)
 * @version (a version number or a date)
 */
public class EBCompanyTest
{
    private EBCompany company;
    private BikeStation station0;
    private BikeStation station1;
    private ElectricBike bike0;
    private ElectricBike bike1;

    /**
     * Default constructor for test class EBCompanyTest
     */
    public EBCompanyTest()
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
        station0 = new BikeStation("CC00", new Location(10, 5));
        station1 = new BikeStation("CC01", new Location(10, 11));
        company.addBikeStation(station0);
        company.addBikeStation(station1);
        bike0 = new ElectricBike(company, new Location(10, 13), new Location(1, 1), "EBCC00", 15);
        bike1 = new ElectricBike(company, new Location(8, 4), new Location(19, 19), "EBCC01", 30);
        company.addElectricBike(bike0);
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
    public void testGetBikeStationById()
    {
        assertEquals(station0, company.getBikeStation("CC00"));
        assertEquals(station1, company.getBikeStation("CC01"));
        assertEquals(null, company.getBikeStation("CC99"));
    }
    @Test
    public void testGetBikeStationByLocation()
    {
        assertEquals(station0, company.getBikeStation(new Location(10, 5)));
        assertEquals(station1, company.getBikeStation(new Location(10, 11)));
        assertEquals(null, company.getBikeStation(new Location(0, 0)));
    }
    @Test
    public void testAddBikeStation()
    {
        assertEquals(2, company.getNumberOfStations());
        company.addBikeStation(station0);
        company.addBikeStation(new BikeStation("CC00", new Location(10, 5)));
        assertEquals(2, company.getNumberOfStations());
        BikeStation station2= new BikeStation("CC02", new Location(14, 16));
        company.addBikeStation(station2);
        assertEquals(3, company.getNumberOfStations());
        assertEquals(station2, company.getBikeStation("CC02"));
    }
    @Test
    public void testAddElectricBike()
    {
        company.addElectricBike(bike0);
        company.addElectricBike(bike1);
        assertEquals(company, bike0.getCompany());
        assertEquals(company, bike1.getCompany());
    }
    @Test
    public void testGetNumberOfStations()
    {
        assertEquals(2, company.getNumberOfStations());
        company.addBikeStation(new BikeStation("CC02", new Location(14, 16)));
        assertEquals(3, company.getNumberOfStations());
    }
    @Test
    public void testReset()
    {
        assertEquals(2, company.getNumberOfStations());
        company.reset();
        assertEquals(0, company.getNumberOfStations());
        assertEquals(null, company.getBikeStation("CC00"));
    }
}