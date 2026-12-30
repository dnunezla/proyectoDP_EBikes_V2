import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
/**
 * Provides a simple demonstration and simulation environment for the 
 * Electric Bike (EB) and Bike Station model.
 * It sets up the environment and runs the simulation for a fixed number of steps.
 *
 * Scenarios: 
 * <ul>
 * <li>Demo NANO (demo=DemoType.NANO): Two bikes are created.</li>
 * <li>Demo SIMPLE (demo=DemoType.SIMPLE): Four bikes are created.</li>
 * <li>Demo MEDIUM (demo=DemoType.MEDIUM): Seven bikes are created.</li>
 * <li>Demo ADVANCED(demo=DemoType.ADVANCED): Ten bikes are created.</li>
 * </ul>
 * @author DP Clasess
 * @version 2026
 */
public class EBikeDemo
{
    /** The maximum X coordinate for the grid (number of rows). */
    public static final int MAXX = 20; 
    /** The maximum Y coordinate for the grid (number of columns). */
    public static final int MAXY = 20; 

    /** The maximum number of turns. */
    public static final int MAXSTEPS = 50;

    /** The company managing the EBs and Bike stations. */
    private EBCompany company;

    /** * The simulation's bikes; they are the electric bikes of the company. 
     * @see ElectricBike 
     */
    private List<ElectricBike> bikes; 

    /** * The bike stations available in the city. 
     * @see BikeStation 
     */
    private List<BikeStation> stations;

    /** Constant for selecting the demo scenario, using the {@link DemoType} enumeration. */
    private static final DemoType DEMO=DemoType.SIMPLE;

    public EBikeDemo()
    {
        bikes = new ArrayList<ElectricBike>();
        stations = new ArrayList<BikeStation>();
        reset();
    }

    public void reset()
    {
        EBCompany.resetCompanyForTests();
        company = EBCompany.getInstance("EBBike Cáceres");
        bikes.clear();
        stations.clear();

        createElectricBikes();
        createStations();
        createDocks();
        for (ElectricBike bike : bikes) {
            bike.calculateRoute();
        }
    }

    /**
     * Creates the {@link ElectricBike}s based on {@code numBikesCreated}, assigns them
     * starting and target {@link Location}s, and adds them to the company.
     * The bikes list is sorted by id using {@link ComparatorEBIdBike}.
     */
    private void createElectricBikes() {
        Location [] locations = {new Location(1,1), new Location(1,1), new Location(1,19), new Location(1,19), 
                new Location(19,1), new Location(19,1), new Location(10,19), new Location(19,10),
                new Location(10,10), new Location(10,10)};

        Location [] targetLocations = {new Location(20,20), new Location(20,20), new Location(19,1), new Location(19,1), 
                new Location(1,19), new Location(1,19), new Location(19,10), new Location(10,19),
                new Location(10,20), new Location(20,10)};
        //createLocations(locations,targetLocations);
        for (int i=0;i < DEMO.getNumBikesToCreate();i++){
            ElectricBike eb;
            int module = i % BikeTier.numTiers();
            if (BikeTier.values()[module] == BikeTier.PRIORITY) eb = new PriorityEB(company, locations[i], targetLocations[i], ("EBCC"+i),(i+1)*(20-i));
            else if (BikeTier.values()[module] == BikeTier.URBAN) eb = new UrbanEB(company, locations[i], targetLocations[i], ("EBCC"+i), (i+1)*(20-i));
            else if (BikeTier.values()[module] == BikeTier.PREMIUM) eb = new PremiumEB(company, locations[i], targetLocations[i], ("EBCC"+i), (i+1)*(20-i));
            else eb = new CommonEB(company, locations[i], targetLocations[i], ("EBCC"+i), (i+1)*(20-i));
            company.addElectricBike(eb);
            bikes.add(eb);
        }
        bikes.sort(new ComparatorEBIdBike());

    }

    /**
     * Creates predefined {@link BikeStation}s and adds them to the company.
     * The stations list is sorted by ID using {@link ComparatorBikeStationId}.
     */
    private void createStations() {  
        Location [] locations = {new Location(5,5), new Location(15,15), new Location(5,15), new Location(15,5), new Location(10,10)};

        for (int i=0;i<DEMO.getNumStationsToCreate();i++){
            BikeStation station= new BikeStation("CC0" + i, locations[i]);
            company.addBikeStation(station);
            stations.add(station);
        }

        stations.sort(new ComparatorBikeStationId());
    }

    /**
     * Creates a fixed number of {@link Dock} units for each {@link BikeStation}
     * and orders the Docks within each station.
     */
    private void createDocks() {  
        //List<BikeStation> stations = company.getCityStations();
        int j=0;
        for (BikeStation station : stations){
            for (int i=0;i<DEMO.getNumDocksToCreate();i++){
                // Creates Docks with varying speed and fee based on index 'i'.
                Dock dock;
                if (i % DEMO.getNumDocksToCreate() == (j % DEMO.getNumStationsToCreate()-1)) {
                    dock = new SolarDock(station.getId() + "_00" + i, ((i+j+1)*20), ((i+1)*0.20));

                }    
                else if (i % DEMO.getNumDocksToCreate() == (j % DEMO.getNumStationsToCreate())) {
                    dock = new UltraFastDock(station.getId() + "_00" + i, ((i+j+1)*20), ((i+1)*0.20));

                } 
                else if (i % DEMO.getNumDocksToCreate() == (j % DEMO.getNumStationsToCreate())+1) {
                    dock = new PriorityDock(station.getId() + "_00" + i, ((i+j+1)*20), ((i+1)*0.20));

                }    
                else {
                    dock = new StandardDock(station.getId() + "_00" + i, ((i+1)*20), ((i+1)*0.20));

                }  
                station.addDock(dock);
            }
            j++;
        }    
    }

    public void run()
    { 
        showInitialInfo();
        run(MAXSTEPS);
    }

    public void run(int steps)
    {
        for (int currentStep = 0; currentStep < steps; currentStep++) {
            step(currentStep);
        }
        showFinalInfo();
    }

    public void step(int currentStep)
    {

        bikes.sort(new ComparatorEBIdBike());
        for (ElectricBike bike : bikes) {
            int chargesBefore = bike.getChargesCount();
            int wsBefore = bike.getWsCharged();
            double costBefore = bike.getChargesCost();
            boolean arrivedBefore = bike.getLocation().equals(bike.getTargetLocation());

            bike.act();

            if (bike.getChargesCount() > chargesBefore && !bike.getDocksUsed().isEmpty()) {
                Dock lastDock = bike.getDocksUsed().get(bike.getDocksUsed().size() - 1);
                int chargedWh = bike.getWsCharged() - wsBefore;
                double chargeCost = bike.getChargesCost() - costBefore;
                double roundedCost = Math.round(chargeCost * 100.0) / 100.0;
                System.out.println(">>>>(step: " + currentStep + " - " + bike.getClass().getName()
                    + ": " + bike.getId_eB() + " recharges: " + chargedWh
                    + "wh at dock: " + lastDock.getIdDock() + " with cost: "
                    + roundedCost + "€ ********)");
            }
            if (!arrivedBefore && bike.getLocation().equals(bike.getTargetLocation())) {
                bike.setArrivingStep(currentStep);
                System.out.println("(step: " + currentStep + " - " + bike.getClass().getName()
                    + ": " + bike.getId_eB() + " at target destination ********)");
            }
            System.out.println("(step: " + currentStep + " - " + bike + ")");
        }
    }

    public void showInitialInfo()
    {
        System.out.println("( Compañía " + company.getName() + " )");
        System.out.println("(-------------------)");
        System.out.println("( Electric Bikes )");
        System.out.println("(-------------------)");
        for (ElectricBike bike : bikes) {
            System.out.println("(" + bike + ")");
        }
        System.out.println("(-------------------)");
        System.out.println("( Bike Stations )");
        System.out.println("(-------------------)");
        for (BikeStation station : stations) {
            System.out.println(station);
        }
        System.out.println("(------------------)");
        System.out.println("( Simulation start )");
        System.out.println("(------------------)");
    }

    public void showFinalInfo()
    {
        List<ElectricBike> orderedBikes = new ArrayList<ElectricBike>(bikes);
        Collections.sort(orderedBikes, new ComparatorEBArrivingStep());

        System.out.println("(-------------------)");
        System.out.println("( Final information )");
        System.out.println("(-------------------)");
        System.out.println("(-------------------)");
        System.out.println("( Electric Bikes )");
        System.out.println("(-------------------)");
        for (ElectricBike bike : orderedBikes) {
            System.out.println("(" + bike + ")");
            for (Dock dock : bike.getDocksUsed()) {
                System.out.println("(Dock: "+ dock.getIdDock() + ")");
            }
        }

        List<BikeStation> orderedStations = new ArrayList<BikeStation>(stations);
        Collections.sort(orderedStations, new ComparatorBikeStationNumberRecharged());
        System.out.println("(-------------------)");
        System.out.println("( Bike Stations )");
        System.out.println("(-------------------)");
        for (BikeStation station : orderedStations) {
            System.out.println(station);
        }

        System.out.println("(--------------)");
        System.out.println("( Company Info )");
        System.out.println("(--------------)");
        System.out.println("(EBCompany: Compañía " + company.getName() + ")");
        Map<String, List<ElectricBike>> charges = company.getNotifiedCharges();
        for (String dockId : charges.keySet()) {
            for (BikeStation station : stations) {
                for (Dock dock : station.getDocks()) {
                    if (dock.getIdDock().equals(dockId)) {
                        System.out.println(dock);
                    }
                }
            }
            for (ElectricBike bike : charges.get(dockId)) {
                System.out.println("(" + bike + ")");
            }
        }
    }

    /**
     * The main entry point for running the EBikeDemo simulation.
     * Creates an instance of {@code EBikeDemo} and starts the simulation.
     */
    public static void main() {
        EBikeDemo demo = new EBikeDemo();
        demo.run();
    }
}
