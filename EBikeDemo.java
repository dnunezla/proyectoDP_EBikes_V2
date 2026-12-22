import java.util.*;
/**
 * Provides a simple demonstration and simulation environment for the 
 * Electric Bike (EB) and Bike Station model.
 * It sets up the environment and runs the simulation for a fixed number of steps.
 *
 * Scenarios: 
 * <ul>
 * <li>Demo SIMPLE (demo=DemoType.SIMPLE): Two bikes are created.</li>
 * <li>Demo MEDIUM (demo=DemoType.MEDIUM): Five bikes are created.</li>
 * <li>Demo ADVANCED(demo=DemoType.ADVANCED): Eight bikes are created.</li>
 * </ul>
 * * @author DP Clasess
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
    private static final DemoType DEMO=DemoType.ADVANCED;
    
        
    /**
     * Constructor for objects of class EBikeDemo.
     * Initializes the company, bikes, and stations lists, and sets the number of 
     * bikes based on the {@code DEMO} constant before calling {@code reset()}.
     */
    public EBikeDemo()
    {
        this.company=new EBCompany("Compañía EBBike Cáceres");
        this.bikes=new ArrayList<ElectricBike>();
        this.stations=new ArrayList<BikeStation>();
        reset();
    }
    /**
     * Run the demo for a fixed number of steps (50 steps).
     * In each step, all bikes perform their action.
     */
    public void run()
    {        
        //Ejecutamos un número de pasos la simulación.
        //En cada paso, cada persona de reparto realiza su acción
        for(int step = 0; step < MAXSTEPS; step++) {
            step(step);
        }
        showFinalInfo();
    }
     /**
     * Run the demo for one step by requesting all bikes to act.
     * @param step The current step number of the simulation.
     */
    public void step(int step)
    {
        for (ElectricBike bike : bikes)
        {
            int beforeCharges = bike.getChargesCount();
            int beforeWs = bike.getWsCharged();
            double beforeCost = bike.getChargesCost();

            bike.act();

            if (bike.getChargesCount() > beforeCharges)
            {
                Dock dock = bike.getDocksUsed().get(bike.getChargesCount() - 1);
                System.out.println("(step: " +step+ " - ElectricBike: " +bike.getId_eB()+ " recharges: " 
                 + (bike.getWsCharged()-beforeWs)+"wh at dock: "+dock.getIdDock() 
                + " with cost: "+ (bike.getChargesCost()-beforeCost)+ "€ ********)");
            } else if (bike.getLocation().equals(bike.getTargetLocation()) && bike.getIdleCount() == 0) {
                System.out.println("(step: "+ step +" - ElectricBike: "+bike.getId_eB()
                +" at target destination ********)");
            }
            System.out.println("(step: "+step +" - "+bike +")");
        }
    }
    /**
     * Reset the demo to a starting point.
     * Clears existing bikes and stations, resets the company, and re-creates
     * the initial setup.
     */
    public void reset()
    {
        bikes.clear();
        stations.clear();
        company.reset();
        createElectricBikes();
        createStations(); 
        createDocks();
        configureRoutes();
        showInitialInfo();
    }
    /**
     * Creates the {@link ElectricBike}s based on {@code numBikesCreated}, assigns them
     * starting and target {@link Location}s, and adds them to the company.
     * The bikes list is sorted by plate using {@link ComparatorEBPlate}.
     */
    private void createElectricBikes() 
    {
        Location [] locations = {new Location(10,13), new Location(8,4), new Location(8,4), new Location(15,10), 
                                new Location(1,1), new Location(2,2), new Location(11,13), new Location(14,16)};
        Location [] targetLocations = {new Location(1,1), new Location(19,19), new Location(12,17), new Location(4,4), 
                                        new Location(1,10), new Location(5,5), new Location(8,7), new Location(19,19)};
                                        
        //createLocations(locations,targetLocations);
        ElectricBike eb=null;
        String idBike="";
        for (int i=0;i < DEMO.getNumBikesToCreate();i++){
            if(i<10){
                idBike="EBCC0"+i;
            }else{
                idBike="EBCC"+i;
            }
            eb = new ElectricBike(company, locations[i],targetLocations[i],idBike,(i+1)*15);
            bikes.add(eb);
            company.addElectricBike(eb);
        }
        bikes.sort(new ComparatorEBIdBike());

    }
    /**
     * Creates predefined {@link BikeStation}s and adds them to the company.
     * The stations list is sorted by ID using {@link ComparatorBikeStationId}.
     */
    private void createStations() 
    {  
        Location [] locations = {new Location(10,5), new Location(10,11), new Location(14,16), new Location(8,4)};
                          
        for (int i=0;i<DEMO.getNumStationsToCreate();i++){
            company.addBikeStation(new BikeStation("CC0" + i,locations[i]));
            stations.add(company.getBikeStation("CC0" + i));
        }
        stations.sort(new ComparatorBikeStationId());
    }
    /**
     * Creates a fixed number of {@link Dock} units for each {@link BikeStation}
     * and orders the Docks within each station.
     */
    private void createDocks() 
    {  
        Dock dock=null;
        String idDock="";
        for (BikeStation station : stations){
            for (int i=0;i<DEMO.getNumDocksToCreate();i++){
                if(i<10){
                idDock=station.getId()+"_0"+i;
            }else{
                idDock=station.getId()+"_"+i;
            }
                // Creates Docks with varying speed and fee based on index 'i'.
                dock= new Dock(idDock,((i+1)*20),(((i+1)*2)/10.0));//lo cambiamos para mayor facilidad
                station.addDock(dock);                             //al ponerlo double y no float, porque con las f's
            }                                                      //no parecio menos intuitvo
            station.getDocks().sort(new ComparatorDocks());
        }    
    }
    /**
      * Instructs each {@link ElectricBike} to calculate its initial route.
      * This determines if an intermediate recharging stop is necessary.
      */
     private void configureRoutes() {
        for (ElectricBike bike : bikes){
            bike.calculateRoute();
        }

     }
    /**
     * Displays the initial information for the simulation, including 
     * the details of all {@link ElectricBike}s and {@link BikeStation}s.
     */
    private void showInitialInfo() {
        System.out.println("( " +company.getName()+ " )");
        System.out.println("(-------------------)");
        System.out.println("( Electric Bikes )");
        System.out.println("(-------------------)");

        bikes.sort(new ComparatorEBIdBike());
        for(ElectricBike bike: bikes){
             System.out.println("("+bike+")");
        }

        System.out.println("(-------------------)");
        System.out.println("( Bike Stations )");
        System.out.println("(-------------------)");
       
        stations.sort(new ComparatorBikeStationId());
        for(BikeStation station: stations){
             System.out.println(station);
        }

        System.out.println("(------------------)");
        System.out.println("( Simulation start )");
        System.out.println("(------------------)");
    }
    /**
     * Displays the final information after the simulation has run.
     * bikes are sorted by arrival step using {@link ComparatorEBArrivingStep}.
     * Stations are sorted by the number of recharges using {@link ComparatorBikeStationNumerRecharged}.
     */
    private void showFinalInfo() {
 
        System.out.println("(-------------------)");
        System.out.println("( Final information )");        
        System.out.println("(-------------------)");
        
        System.out.println("(-------------------)");
        System.out.println("( Electric Bikes )");
        System.out.println("(-------------------)");
        
        bikes.sort(new ComparatorEBArrivingStep());
        for (ElectricBike bike: bikes){
            System.out.println("("+bike+")");
            for (Dock dock : bike.getDocksUsed()) {
                System.out.println("(Dock: " + dock.getIdDock() + ")");
            }
        }
        
        System.out.println("(-------------------)");
        System.out.println("( Bike Stations )");
        System.out.println("(-------------------)");
        
        stations.sort(new ComparatorBikeStationNumberRecharged());
        for (BikeStation station: stations){
            System.out.println(station);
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
