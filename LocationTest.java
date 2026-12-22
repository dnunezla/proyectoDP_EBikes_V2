import static org.junit.Assert.*;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Test implementation of the {@link Location} class.
 * Provides unit tests for methods like {@code distance()} and {@code nextLocation()}.
 * @author David J. Barnes and Michael Kölling
 * @version 2016.02.29
 * @version 2026.10.13 DP classes (adaptado a Java 8+)
 */
public class LocationTest
{
    private Location p0;
    private Location p1;
    private Location p2;
    private Location p3;

    /**
     * Default constructor for test class LocationTest.
     */
    public LocationTest()
    {
    }
    /**
     * Sets up the test fixture.
     * Called before every test case method.
     */
    @Before
    public void setUp()
    {
        p0=new Location(0, 0);
        p1=new Location(1, 5);
        p2= new Location(6, 6);
        p3= new Location(5, 2);
    }
    /**
     * Tears down the test fixture.
     * Called after every test case method.
     */
    @After
    public void tearDown()
    {
    }
    @Test
    public void testConstructor()
    {
        assertEquals(1, p1.getX());
        assertEquals(5, p1.getY());
        Location limit= new Location(EBikeDemo.MAXX-1, EBikeDemo.MAXY-1);
        assertEquals(19, limit.getX());
        assertEquals(19, limit.getY());
    }
    /**
     * Test the {@code distance} method of the {@link Location} class.
     * Checks distances from a central location to surrounding points.
     */
    @Test
    public void testDistance()
    {
        assertEquals(5, p0.distance(p1));
        assertEquals(4, p2.distance(p3));
        assertEquals(5, p1.distance(p0));
        assertEquals(4, p3.distance(p2));
        assertEquals(0, p0.distance(p0));
    }
    /**
     * Test the {@code nextLocation} method when the destination is adjacent 
     * (one step away in any direction).
     */
    @Test
    public void testAdjacentLocations()
    {
        assertEquals(new Location(1, 1), p0.nextLocation(new Location(1, 1)));
        assertEquals(new Location(0, 1), p0.nextLocation(new Location(0, 1)));
        assertEquals(new Location(1, 0), p0.nextLocation(new Location(1, 0)));
    }
    /**
     * Test the {@code nextLocation} method when the destination is not adjacent 
     * (more than one step away).
     */
    @Test
    public void testNonAdjacentLocations()
    {
       assertEquals(new Location(1, 1), p0.nextLocation(p1));
        assertEquals(new Location(5, 5), p2.nextLocation(p3));
    }
    @Test
    public void testEquals()
    {
        assertTrue(p1.equals(p1));
        assertTrue(p1.equals(new Location(1, 5)));
        assertFalse(p1.equals(new Location(5, 1)));
        assertFalse(p1.equals(p0));
        assertFalse(p1.equals(null));
        assertFalse(p1.equals("1-5"));
    }
    @Test
    public void testHashCode()
    {
        assertEquals(p1.hashCode(),new Location(1, 5).hashCode());
        assertEquals((5 << 16)+1, p1.hashCode());
    }
    @Test
    public void testToString()
    {
        assertEquals("0-0", p0.toString());
        assertEquals("1-5", p1.toString());
        assertEquals("6-6", p2.toString());
    }
}