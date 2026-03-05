package model.simulation;

import controller.MainController;
import model.calculations.CalculationService;
import model.dao.MachineDao;
import model.dao.PartDao;
import model.entity.Machine;
import model.entity.Part;
import model.util.random.AcceptingRate;
import model.util.random.PartState;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

import static model.simulation.EventType.HEAT_TIMEOUT;

public class ProcessEngine extends Engine {
    private static ProcessEngine instance;

    private List<Part> parts;
    private List<Machine> machines;
    private int scrapSize = 0;

    // Queues for Milling and Drilling
    private Queue<Part> commonQueue = new LinkedList<>();     // Queue2
    private Queue<Part> needMillingQueue = new LinkedList<>();    // Queue3
    private Queue<Part> needDrillingQueue = new LinkedList<>();   // Queue4

    // Heating stage queues
    private Queue<Part> heatQueue = new LinkedList<>();
    private final int HEAT_BATCH_SIZE = 5;
    private final double HEAT_MAX_WAIT = 60.0;
    private Double heatQueueStartTime = null;
    private List<Part> currentHeatBatch = new ArrayList<>();

    // Quality Control stage queues
    private List<Part> acceptedParts = new ArrayList<>();
    private List<Part> scrappedParts = new ArrayList<>();
    private List<Part> recycledParts = new ArrayList<>();
    private AcceptingRate acceptingRate = new AcceptingRate();

    private List<ProcessingPoint> allProcessingPoints = new ArrayList<>();


    private ProcessEngine(MainController controller) {
        super(controller);

        PartDao partDao = new PartDao();
        MachineDao machineDao = new MachineDao();
        machines = machineDao.getAllMachines();
        for (Machine m : machines) {

            int count = controller.getMachineCountForType(m.getType());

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


        /*List<Machine> expanded = new ArrayList<>();

        for (Machine m : machines) {
            if (m.getType().equals("Lathe")) {
                expanded.add(new Machine(m.getName() + " #1", m.getType(), m.getSpeed(), m.getFeed(), m.getDepth(), m.getPower(), m.getEfficiency()));
                expanded.add(new Machine(m.getName() + " #2", m.getType(), m.getSpeed(), m.getFeed(), m.getDepth(), m.getPower(), m.getEfficiency()));
            } else if (m.getType().equals("Milling")) {
                expanded.add(new Machine(m.getName() + " #1", m.getType(), m.getSpeed(), m.getFeed(), m.getDepth(), m.getPower(), m.getEfficiency()));
                expanded.add(new Machine(m.getName() + " #2", m.getType(), m.getSpeed(), m.getFeed(), m.getDepth(), m.getPower(), m.getEfficiency()));
            } else {
                expanded.add(m);
            }
        }

        machines = expanded;*/

        Part template = partDao.getPart(1);
        template.setRouteTypes(List.of(
                "Lathe",
                "Milling",
                "Drilling",
                "HeatTreatment",
                "Grinding",
                "QualityControl"
        ));


        parts = new ArrayList<>();
        for (int i = 0; i < controller.getPartAmount(); i++) {
            Part p = new Part(
                    template.getName(),
                    template.getLength(),
                    template.getDiameter(),
                    template.getJournals(),
                    template.getDiff(),
                    template.getHoles(),
                    template.getHardness() );

            p.setRouteTypes(template.getRouteTypes());
            parts.add(p);
        }
    }

    public static ProcessEngine getInstance(MainController controller) {
        if (instance == null) {
            instance = new ProcessEngine(controller);
        }
        return instance;
    }


    @Override
    protected void initialization() {
        /*for (Machine m : machines) {
            ProcessingPoint point = new ProcessingPoint(null, m, eventList, EventType.FINISH);
            processingPointsByType .computeIfAbsent(
                    m.getType(), t -> new ArrayList<>())
                    .add(point);

            allProcessingPoints.add(point);
        }*/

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

    @Override
    protected void runEvent(Event e) {
        switch ((EventType) e.getType()) {
            case ARRIVAL:

                Part arrivingPart = getNextPart();
                if (arrivingPart != null) {
                    arrivingPart.setStartTime(SimulationClock.getInstance().getTime());

                    ProcessingPoint firstPoint = chooseProcessingPoint("Lathe");
                    firstPoint.addQueue(arrivingPart);

                    if (!firstPoint.isReserved()) {
                        firstPoint.beginService();
                    }

                    eventList.add(new Event(EventType.ARRIVAL,
                            SimulationClock.getInstance().getTime() + 1, null));
                }
                break;
            case FINISH:
                ProcessingPoint currentPoint = e.getPoint();
                Part finishedPart = currentPoint.removeQueue();

                double now = SimulationClock.getInstance().getTime();
                double actual = now - currentPoint.getLastStartTime();
                currentPoint.addBusyTime(actual);

                CalculationService calc = new CalculationService();
                double ideal = calc.calculateIdealProcessingTime(finishedPart, currentPoint.getMachine());
                currentPoint.addIdealTime(ideal);
                currentPoint.incrementProcessedParts();

                System.out.println("MACHINE STATS: " + currentPoint.getMachine().getName() + " actual=" + actual + " ideal=" + ideal);

                String type = currentPoint.getMachine().getType();

                // --- LATHE ---
                if (type.equals("Lathe")) {
                    commonQueue.add(finishedPart);
                    tryStartMillingOrDrilling();
                    break;
                }

                // --- MILLING ---
                if (type.equals("Milling")) {
                    finishedPart.setMillingDone(true);

                    System.out.println("AFTER MILLING: part " + finishedPart.getId() + " millingDone=" + finishedPart.isMillingDone() + " drillingDone=" + finishedPart.isDrillingDone());

                    if (!finishedPart.isDrillingDone()) {
                        needDrillingQueue.add(finishedPart);
                        tryStartMillingOrDrilling();
                    } else {
                        enqueueHeat(finishedPart);
                        tryStartMillingOrDrilling();
                    }
                    break;
                }

                // --- DRILLING ---
                if (type.equals("Drilling")) {
                    finishedPart.setDrillingDone(true);

                    System.out.println("AFTER DRILLING: part " + finishedPart.getId() + " millingDone=" + finishedPart.isMillingDone() + " drillingDone=" + finishedPart.isDrillingDone());

                    if (!finishedPart.isMillingDone()) {
                        needMillingQueue.add(finishedPart);
                        tryStartMillingOrDrilling();
                    } else {
                        enqueueHeat(finishedPart);
                        tryStartMillingOrDrilling();
                    }
                    break;
                }

                // --- HEAT TREATMENT ---
                if (type.equals("HeatTreatment")) {

                    if (currentHeatBatch.isEmpty()) {
                        throw new RuntimeException("HeatTreatment finished but currentHeatBatch is empty");
                    }

                    System.out.print("HEAT BATCH COMPLETE at time "
                            + SimulationClock.getInstance().getTime()
                            + ": parts ");
                    for (Part p : currentHeatBatch) {
                        System.out.print(p.getId() + " ");
                    }
                    System.out.println();

                    for (Part p : currentHeatBatch) {
                        sendToNextStage(p, "Grinding");
                    }

                    currentHeatBatch.clear();
                    tryStartHeatTreatment();
                    break;
                }


                // --- GRINDING ---
                if (type.equals("Grinding")) {
                    sendToNextStage(finishedPart, "QualityControl");
                    break;
                }

                // --- QUALITY CONTROL ---
                if (type.equals("QualityControl")) {

                    PartState state;

                    if (finishedPart.wasRecycled()) {
                        state = acceptingRate.getPartState();
                        if (state == PartState.Recycle) {
                            state = PartState.Accepting;
                        }
                    } else {
                        state = acceptingRate.getPartState();
                    }

                    switch (state) {

                        case Accepting:
                            acceptedParts.add(finishedPart);
                            System.out.println("QC RESULT: Part " + finishedPart.getId() + " ACCEPTED");
                            finishedPart.setFinishTime(SimulationClock.getInstance().getTime());
                            finishedPart.reportResults();
                            break;

                        case ToTrash:
                            scrappedParts.add(finishedPart);
                            System.out.println("QC RESULT: Part " + finishedPart.getId() + " REJECTED (TRASH)");
                            finishedPart.setFinishTime(SimulationClock.getInstance().getTime());
                            finishedPart.reportResults();
                            break;

                        case Recycle:
                            recycledParts.add(finishedPart);
                            finishedPart.setRecycled(true); // помечаем, что деталь уже переработана
                            System.out.println("QC RESULT: Part " + finishedPart.getId() + " SENT TO REWORK");

                            sendToNextStage(finishedPart, "Grinding");
                            break;
                    }
                    double actualStat = finishedPart.getFinishTime() - finishedPart.getStartTime();
                    double idealStat = getIdealFlowTime(finishedPart);

                    System.out.println("=== PART FINISHED ===");
                    System.out.println("Start: " + finishedPart.getStartTime());
                    System.out.println("Finish: " + finishedPart.getFinishTime());
                    System.out.println("Actual time: " + actualStat);
                    System.out.println("Ideal time: " + idealStat);
                    System.out.println("Ratio (ideal/actual): " + (ideal / actual));
                    System.out.println("======================");


                    break;
                }

                // --- ERROR ---
                throw new RuntimeException("Unexpected machine type in FINISH: " + type);

            case HEAT_TIMEOUT:

                ProcessingPoint heatPoint = chooseProcessingPoint("HeatTreatment");

                if (!heatQueue.isEmpty() && !heatPoint.isReserved()) {
                    startHeatBatch(heatPoint);
                }
                break;
        }
    }

    @Override
    public void results() {
        controller.showEndTime(SimulationClock.getInstance().getTime());
        System.out.println("=== QUALITY CONTROL SUMMARY ===");
        System.out.println("Accepted parts: " + acceptedParts.size());
        System.out.println("Rejected (trash): " + scrappedParts.size());
        System.out.println("Recycled (reworked): " + recycledParts.size());

    }

    private Part getNextPart() {
        if (parts.isEmpty()) return null;
        return parts.remove(0);
    }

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

    private void tryStartMillingOrDrilling() {

        startIfFree("Milling");
        startIfFree("Drilling");
    }

    // REPLACED startIfFree
    private void startIfFree(String type) {
        List<ProcessingPoint> list = processingPointsByType.get(type);
        if (list == null) return;

        for (ProcessingPoint p : list) {
            if (!p.isReserved()) {

                Part next = null;

                if (type.equals("Milling")) {
                    if (!needMillingQueue.isEmpty()) {
                        next = needMillingQueue.poll();
                    } else if (!commonQueue.isEmpty()) {
                        next = commonQueue.poll();
                    }
                } else if (type.equals("Drilling")) {
                    if (!needDrillingQueue.isEmpty()) {
                        next = needDrillingQueue.poll();
                    } else if (!commonQueue.isEmpty()) {
                        next = commonQueue.poll();
                    }
                }

                if (next != null) {
                    p.addQueue(next);
                    p.beginService();
                }
            }
        }
    }


    private void sendToNextStage(Part part, String nextType) {
        ProcessingPoint nextPoint = chooseProcessingPoint(nextType);
        nextPoint.addQueue(part);

        if (!nextPoint.isReserved()) {
            nextPoint.beginService();
        }
    }

    private void enqueueHeat(Part part) {

        if (heatQueue.isEmpty()) {
            heatQueueStartTime = SimulationClock.getInstance().getTime();

            eventList.add(new Event(
                    HEAT_TIMEOUT,
                    heatQueueStartTime + HEAT_MAX_WAIT,
                    null
            ));
        }

        heatQueue.add(part);

        tryStartHeatTreatment();
    }


    private void tryStartHeatTreatment() {

        ProcessingPoint heatPoint = chooseProcessingPoint("HeatTreatment");

        if (heatPoint.isReserved()) return;

        double now = SimulationClock.getInstance().getTime();

        if (heatQueue.size() >= HEAT_BATCH_SIZE) {
            startHeatBatch(heatPoint);
            return;
        }
        if (heatQueueStartTime != null && now - heatQueueStartTime >= HEAT_MAX_WAIT) {
            startHeatBatch(heatPoint);
        }
    }

    private void startHeatBatch(ProcessingPoint heatPoint) {

        currentHeatBatch.clear();

        while (!heatQueue.isEmpty() && currentHeatBatch.size() < HEAT_BATCH_SIZE) {
            currentHeatBatch.add(heatQueue.poll());
        }

        heatQueueStartTime = null;

        System.out.print("HEAT BATCH START at time "
                + SimulationClock.getInstance().getTime()
                + ": parts ");
        for (Part p : currentHeatBatch) {
            System.out.print(p.getId() + " ");
        }
        System.out.println();

        Part leader = currentHeatBatch.get(0);
        heatPoint.addQueue(leader);

        if (!heatPoint.isReserved()) {
            heatPoint.beginService();
        }
    }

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

        return sum;
    }

    public int getScrapSize() {
        return scrappedParts.size();
    }

    public int getAllParts() {
        return controller.getPartAmount();
    }

    public List<Part> getAcceptedParts() {
        return acceptedParts;
    }

    public List<Part> getScrappedParts() {
        return scrappedParts;
    }

    public List<ProcessingPoint> getAllProcessingPoints() {
        return allProcessingPoints;
    }

}
