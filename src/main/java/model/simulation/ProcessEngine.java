package model.simulation;

import controller.IControllerMtoV;
import controller.IControllerVtoM;
import controller.SimulationController;
import model.calculations.CalculationService;
import model.dao.MachineDao;
import model.dao.PartDao;
import model.dao.StatisticsDao;
import model.entity.Machine;
import model.entity.Part;
import model.simulation.processor.*;
import model.simulation.queue.*;
import model.statistics.SimulationStats;
import model.util.random.AcceptingRate;

import java.util.*;

/**
 * Main simulation engine for the manufacturing process.
 * Implements discrete-event simulation of a production system with:
 * - Multiple processing stages (Lathe, Milling, Drilling, Heat Treatment, Grinding, Quality Control)
 * - Batch processing for heat treatment
 * - Quality control with acceptance/rejection/recycling logic
 * - Statistics collection and reporting
 * Implements the Singleton pattern.
 */
public class ProcessEngine extends Engine {

    private static ProcessEngine instance;

    // Two parts of the controller
    private final IControllerVtoM input;   // parameters from UI
    private final IControllerMtoV output;  // output results

    private int TOTAL_PARTS;

    private List<Part> parts;
    private List<Machine> machines;

    private final int HEAT_BATCH_SIZE = 5;
    private final double HEAT_MAX_WAIT = 60.0;

    private Part partTemplate;

    private List<Part> acceptedParts = new ArrayList<>();
    private List<Part> scrappedParts = new ArrayList<>();
    private List<Part> recycledParts = new ArrayList<>();
    private AcceptingRate acceptingRate = new AcceptingRate();

    private List<ProcessingPoint> allProcessingPoints = new ArrayList<>();
    private final List<SimulationListener> listeners = new ArrayList<>();

    private LatheQueueManager latheQueue = new LatheQueueManager(listeners);
    private MillingDrillingQueueManager mdQueue = new MillingDrillingQueueManager(listeners, this);
    private HeatTreatmentQueueManager heatQueue = new HeatTreatmentQueueManager(listeners);
    private GrindingQueueManager grindingQueue = new GrindingQueueManager(listeners);
    private QualityControlQueueManager qcQueue = new QualityControlQueueManager(listeners);

    private LatheProcessor latheProcessor;
    private MillingProcessor millingProcessor;
    private DrillingProcessor drillingProcessor;
    private HeatTreatmentProcessor heatProcessor;
    private GrindingProcessor grindingProcessor;
    private QualityControlProcessor qcProcessor;

    /**
     * Private constructor to enforce singleton pattern.
     * Initializes all processors, queues, and processing points based on machine configuration.
     *
     * @param input controller for receiving UI parameters
     * @param output controller for sending results to UI
     */
    private ProcessEngine(IControllerVtoM input, IControllerMtoV output) {
        super(output);        // Engine receives output part
        this.input = input;   // ProcessEngine receives input part
        this.output = output;

        this.TOTAL_PARTS = input.getPartAmount();

        PartDao partDao = new PartDao();
        MachineDao machineDao = new MachineDao();
        machines = machineDao.getAllMachines();

        for (Machine m : machines) {

            int count = input.getMachineCountForType(m.getType());

            for (int i = 1; i <= count; i++) {

                Machine copy = new Machine(
                        m.getName() + " #" + i,
                        m.getType(),
                        m.getSpeed(),
                        m.getFeed(),
                        m.getDepth(),
                        m.getPower(),
                        m.getEfficiency()
                );

                ProcessingPoint point = new ProcessingPoint(null, copy, eventList, EventType.FINISH);

                processingPointsByType
                        .computeIfAbsent(m.getType(), t -> new ArrayList<>())
                        .add(point);

                allProcessingPoints.add(point);
            }
        }

        latheProcessor = new LatheProcessor(latheQueue, mdQueue, this);
        millingProcessor = new MillingProcessor(mdQueue, heatQueue);
        drillingProcessor = new DrillingProcessor(mdQueue, heatQueue);
        heatProcessor = new HeatTreatmentProcessor(
                heatQueue,
                HEAT_BATCH_SIZE,
                HEAT_MAX_WAIT,
                TOTAL_PARTS,
                grindingQueue
        );
        qcProcessor = new QualityControlProcessor(
                acceptingRate,
                acceptedParts,
                scrappedParts,
                recycledParts,
                grindingQueue
        );
        grindingProcessor = new GrindingProcessor(grindingQueue, qcQueue);
    }

    /**
     * Gets the singleton instance of the ProcessEngine.
     * Creates a new instance if one doesn't exist.
     *
     * @param input controller for receiving UI parameters
     * @param output controller for sending results to UI
     * @return the ProcessEngine instance
     */
    public static ProcessEngine getInstance(IControllerVtoM input, IControllerMtoV output) {
        if (instance == null) {
            instance = new ProcessEngine(input, output);
        }
        return instance;
    }

    /**
     * Initializes the list of parts based on the template.
     * Creates the specified number of parts with properties from the template.
     */
    private void initParts() {

        Part template = this.partTemplate;

        template.setRouteTypes(List.of(
                "Lathe",
                "HeatTreatment",
                "Grinding",
                "QualityControl"
        ));

        parts = new ArrayList<>();
        Part.resetCounter();

        for (int i = 0; i < TOTAL_PARTS; i++) {
            Part p = new Part(
                    template.getName(),
                    template.getLength(),
                    template.getDiameter(),
                    template.getJournals(),
                    template.getDiff(),
                    template.getHoles(),
                    template.getHardness()
            );
            p.setRouteTypes(template.getRouteTypes());
            parts.add(p);
        }
    }


    /**
     * Initializes the simulation by creating parts and scheduling the first arrival event.
     */
    @Override
    protected void initialization() {
        initParts();

        System.out.println("=== MACHINE CONFIGURATION ===");
        for (String type : processingPointsByType.keySet()) {
            List<ProcessingPoint> list = processingPointsByType.get(type);
            System.out.println(type + ": " + list.size() + " machines");
            for (ProcessingPoint p : list) {
                System.out.println(" - " + p.getMachine().getName());
            }
        }
        System.out.println("=============================");

        eventList.add(new Event(EventType.ARRIVAL, 0, null));
    }

    /**
     * Processes a single simulation event.
     * Handles ARRIVAL events (new parts entering system) and FINISH events (parts completing processing).
     *
     * @param e the event to process
     */
    @Override
    protected void runEvent(Event e) {
        switch ((EventType) e.getType()) {
            case ARRIVAL:
                Part arrivingPart = getNextPart();
                if (arrivingPart != null) {

                    // Notify UI
                    for (SimulationListener l : listeners) {
                        l.onPartArrived(arrivingPart, null, SimulationClock.getInstance().getTime());
                    }

                    arrivingPart.setStartTime(SimulationClock.getInstance().getTime());

                    latheQueue.enqueue(arrivingPart);
                    for (ProcessingPoint p : processingPointsByType.get("Lathe")) {
                        latheProcessor.tryStartLathe(p);
                    }

                    eventList.add(new Event(EventType.ARRIVAL,
                            SimulationClock.getInstance().getTime() + 1, null));
                }
                break;
            case FINISH:
                ProcessingPoint currentPoint = e.getPoint();
                Part finishedPart = currentPoint.finishService();

                double now = SimulationClock.getInstance().getTime();
                double actual = now - currentPoint.getLastStartTime();
                currentPoint.addBusyTime(actual);

                CalculationService calc = new CalculationService();
                double ideal = calc.calculateIdealProcessingTime(finishedPart, currentPoint.getMachine());
                currentPoint.addIdealTime(ideal);
                currentPoint.incrementProcessedParts();

                String type = currentPoint.getMachine().getType();

                switch (type) {

                    case "Lathe" -> {
                        latheProcessor.handleFinish(currentPoint, finishedPart);
                    }

                    case "Milling" -> {
                        millingProcessor.handleFinish(currentPoint, finishedPart);
                    }

                    case "Drilling" -> {
                        drillingProcessor.handleFinish(currentPoint, finishedPart);
                    }

                    case "HeatTreatment" -> {
                        heatProcessor.handleFinish(currentPoint, finishedPart);
                    }

                    case "Grinding" -> {
                        grindingProcessor.handleFinish(currentPoint, finishedPart);
                    }

                    case "QualityControl" -> {
                        qcProcessor.handleFinish(currentPoint, finishedPart);
                    }

                    default -> throw new RuntimeException(
                            "Unexpected machine type in FINISH: " + type
                    );
                }
                // Notify UI
                for (SimulationListener l : listeners) {
                    l.onPartFinished(finishedPart, currentPoint.getMachine(), SimulationClock.getInstance().getTime());
                }
                break;
        }
    }

    /**
     * Main simulation loop.
     * Processes events in time order, handles pause/stop control,
     * and attempts to start machines at each time step.
     */
    @Override
    protected void simulate() {

        SimulationClock clock = SimulationClock.getInstance();
        System.out.println("[ENGINE] Simulation thread started");

        while (true) {

            // === STOP CHECK ===
            if (!isRunning()) {
                return;
            }

            // === PAUSE CHECK ===
            synchronized (getPauseLock()) {
                while (isPaused()) {
                    try {
                        getPauseLock().wait();
                    } catch (InterruptedException e) {
                        System.out.println("[ENGINE] Interrupted while PAUSED → exiting");
                        return; // thread interrupted → exit
                    }
                }
            }

            // === TERMINATION CONDITIONS ===
            if (eventList.isEmpty() && !anyQueueNotEmpty() && !anyMachineBusy()) {
                return;
            }

            if (eventList.isEmpty()) {
                return;
            }

            // === NEXT EVENT TIME ===
            Double nextTime = eventList.getNextTime();
            if (nextTime == null) return;

            clock.setTime(nextTime);

            // === PROCESS ALL EVENTS AT THIS TIME ===
            while (!eventList.isEmpty() && nextTime.equals(eventList.getNextTime())) {

                // Stop check
                if (!isRunning()) {
                    return;
                }

                // Pause check
                synchronized (getPauseLock()) {
                    while (isPaused()) {
                        try {
                            getPauseLock().wait();
                        } catch (InterruptedException e) {
                            System.out.println("[ENGINE] Interrupted during SLEEP → exiting");
                            return;
                        }
                    }
                }

                Event e = eventList.poll();
                if (e == null) continue;

                runEvent(e);
            }

            // === DELAY FOR ANIMATION ===
            if (getDelay() > 0) {
                try {
                    Thread.sleep(getDelay());
                } catch (InterruptedException e) {
                    return; // thread interrupted → exit
                }
            }

            // === START MACHINES ===

            // 1. Lathe
            for (ProcessingPoint p : processingPointsByType.get("Lathe")) {
                latheProcessor.tryStartLathe(p);
            }

            // 2. Milling and Drilling process their queues first
            for (ProcessingPoint p : processingPointsByType.get("Milling")) {
                millingProcessor.tryStartMilling(p);
            }
            for (ProcessingPoint p : processingPointsByType.get("Drilling")) {
                drillingProcessor.tryStartDrilling(p);
            }

            // 3. Now try to dispatch from Queue2
            mdQueue.tryDispatch();

            // 4. Remaining stages
            tryStartHeatTreatment();

            for (ProcessingPoint p : processingPointsByType.get("Grinding")) {
                grindingProcessor.tryStartGrinding(p);
            }
            for (ProcessingPoint p : processingPointsByType.get("QualityControl")) {
                qcProcessor.tryStartQC(p, qcQueue);
            }

        }
    }

    /**
     * Displays and saves simulation results.
     * Shows summary statistics and saves them to the database.
     */
    @Override
    public void results() {
        output.showEndTime(SimulationClock.getInstance().getTime());

        System.out.println("=== QUALITY CONTROL SUMMARY ===");
        System.out.println("Accepted parts: " + acceptedParts.size());
        System.out.println("Rejected (trash): " + scrappedParts.size());
        System.out.println("Recycled (reworked): " + recycledParts.size());

        // NEW: save statistics
        SimulationStats stats = new SimulationStats(this);
        new StatisticsDao().save(stats);
    }

    /**
     * Sets the template part for creating simulation parts.
     *
     * @param template the template part
     */
    public void setPartTemplate(Part template) {
        this.partTemplate = template;
    }

    /**
     * Gets the next part from the queue.
     *
     * @return the next part, or null if no more parts
     */
    private Part getNextPart() {
        if (parts.isEmpty()) return null;
        return parts.remove(0);
    }

    /**
     * Chooses a processing point of the specified type with shortest queue.
     *
     * @param type the machine type
     * @return the best available processing point
     */
    private ProcessingPoint chooseProcessingPoint(String type) {
        List<ProcessingPoint> list = processingPointsByType.get(type);

        if (list == null || list.isEmpty()) {
            throw new RuntimeException("No machines found for type: " + type);
        }

        ProcessingPoint best = list.get(0);

        for (ProcessingPoint p : list) {
            if (!p.isReserved()) return p;
            if (p.getQueueSize() < best.getQueueSize()) best = p;
        }

        return best;
    }

    /**
     * Attempts to start heat treatment processing.
     */
    private void tryStartHeatTreatment() {
        ProcessingPoint heatPoint = chooseProcessingPoint("HeatTreatment");
        heatProcessor.tryStartHeatTreatment(heatPoint);
    }

    /**
     * Calculates the ideal flow time for a part through the entire process.
     *
     * @param part the part to calculate for
     * @return the ideal total processing time
     */
    public double getIdealFlowTime(Part part) {
        CalculationService calc = new CalculationService();
        double sum = 0.0;

        for (String type : part.getRouteTypes()) {
            Machine machine = processingPointsByType
                    .get(type)
                    .get(0)
                    .getMachine();

            sum += calc.calculateIdealProcessingTime(part, machine);
        }
        if (processingPointsByType.containsKey("Milling")) {
            sum += calc.calculateIdealProcessingTime(part, processingPointsByType.get("Milling").get(0).getMachine());
        }
        if (processingPointsByType.containsKey("Drilling")) {
            sum += calc.calculateIdealProcessingTime(part, processingPointsByType.get("Drilling").get(0).getMachine());
        }

        return sum;
    }

    /**
     * Gets the number of scrapped parts.
     *
     * @return the scrap count
     */
    public int getScrapSize() {
        return scrappedParts.size();
    }

    /**
     * Gets the total number of parts in the simulation.
     *
     * @return the total parts count
     */
    public int getAllParts() {
        return input.getPartAmount();
    }

    /**
     * Gets the list of accepted parts.
     *
     * @return list of accepted parts
     */
    public List<Part> getAcceptedParts() {
        return acceptedParts;
    }

    /**
     * Gets the list of scrapped parts.
     *
     * @return list of scrapped parts
     */
    public List<Part> getScrappedParts() {
        return scrappedParts;
    }

    /**
     * Gets all processing points in the simulation.
     *
     * @return list of all processing points
     */
    public List<ProcessingPoint> getAllProcessingPoints() {
        return allProcessingPoints;
    }

    /**
     * Checks if any queue has parts waiting.
     *
     * @return true if any queue is not empty
     */
    private boolean anyQueueNotEmpty() {
        if (!latheQueue.isEmpty()) return true;
        if (!mdQueue.isEmpty()) return true;
        if (!heatQueue.isEmpty()) return true;
        if (!grindingQueue.isEmpty()) return true;
        if (!qcQueue.isEmpty()) return true;
        return false;
    }


    /**
     * Checks if any machine is currently processing a part.
     *
     * @return true if any machine is busy
     */
    private boolean anyMachineBusy() {
        for (ProcessingPoint p : allProcessingPoints) {
            if (p.isReserved()) return true;
        }
        return false;
    }

    /**
     * Checks if any milling machine is free.
     *
     * @return true if at least one milling machine is available
     */
    public boolean isAnyMillingFree() {
        for (ProcessingPoint p : processingPointsByType.get("Milling")) {
            if (!p.isReserved()) return true;
        }
        return false;
    }

    /**
     * Checks if any drilling machine is free.
     *
     * @return true if at least one drilling machine is available
     */
    public boolean isAnyDrillingFree() {
        for (ProcessingPoint p : processingPointsByType.get("Drilling")) {
            if (!p.isReserved()) return true;
        }
        return false;
    }

    /**
     * Checks if the event list is empty.
     *
     * @return true if no events are scheduled
     */
    public boolean isEmpty() {
        return eventList.isEmpty();
    }

    /**
     * Adds a simulation listener.
     *
     * @param l the listener to add
     */
    public void addListener(SimulationListener l) {
        listeners.add(l);
    }

    /**
     * Starts the simulation.
     */
    @Override
    public void startSimulation() {
        super.start();
    }

    /**
     * Gets all machines in the simulation.
     *
     * @return list of all machines
     */
    public List<Machine> getAllMachines() {
        List<Machine> list = new ArrayList<>();
        for (ProcessingPoint p : allProcessingPoints) {
            list.add(p.getMachine());
        }
        return list;
    }

    /**
     * Resets the simulation engine.
     * Stops the current simulation and clears the singleton instance.
     */
    public static void reset() {
        if (instance != null) {
            instance.stopSimulation();
            SimulationClock.getInstance().reset();
        }
        instance = null;
    }


    /**
     * Checks if a part was accepted.
     *
     * @param p the part to check
     * @return true if the part is in the accepted list
     */
    public boolean isAccepted(Part p) {
        return acceptedParts.contains(p);
    }

    /**
     * Checks if a part was scrapped.
     *
     * @param p the part to check
     * @return true if the part is in the scrapped list
     */
    public boolean isScrapped(Part p) {
        return scrappedParts.contains(p);
    }

    /**
     * Checks if a part was recycled.
     *
     * @param p the part to check
     * @return true if the part is in the recycled list
     */
    public boolean isRecycled(Part p) {
        return recycledParts.contains(p);
    }
}




