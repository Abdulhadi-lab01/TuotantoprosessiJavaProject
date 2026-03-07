package model.simulation;

import controller.MainController;
import model.calculations.CalculationService;
import model.dao.MachineDao;
import model.dao.PartDao;
import model.entity.Machine;
import model.entity.Part;
import model.simulation.processor.*;
import model.simulation.queue.*;
import model.util.random.AcceptingRate;

import java.util.*;

//import static model.simulation.EventType.HEAT_TIMEOUT;

public class ProcessEngine extends Engine {
    private static ProcessEngine instance;

    private final int TOTAL_PARTS = controller.getPartAmount();

    private List<Part> parts;
    private List<Machine> machines;
    //private int scrapSize = 0;

    // Heating stage
    private final int HEAT_BATCH_SIZE = 5;
    private final double HEAT_MAX_WAIT = 60.0;
    //private Double heatQueueStartTime = null;
    //private int heatProcessed = 0;
    //private List<Part> currentHeatBatch = new ArrayList<>();

    // Quality Control stage queues
    private List<Part> acceptedParts = new ArrayList<>();
    private List<Part> scrappedParts = new ArrayList<>();
    private List<Part> recycledParts = new ArrayList<>();
    private AcceptingRate acceptingRate = new AcceptingRate();

    private List<ProcessingPoint> allProcessingPoints = new ArrayList<>();

    // Добавляем функциональность для создания очередей
    private LatheQueueManager latheQueue = new LatheQueueManager();
    private MillingDrillingQueueManager mdQueue = new MillingDrillingQueueManager();
    private HeatTreatmentQueueManager heatQueue = new HeatTreatmentQueueManager();
    private GrindingQueueManager grindingQueue = new GrindingQueueManager();
    private QualityControlQueueManager qcQueue = new QualityControlQueueManager();

    // Add all processors
    private LatheProcessor latheProcessor;
    private MillingProcessor millingProcessor;
    private DrillingProcessor drillingProcessor;
    private HeatTreatmentProcessor heatProcessor;
    private GrindingProcessor grindingProcessor;
    private QualityControlProcessor qcProcessor;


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

        Part template = partDao.getPart(1);
        template.setRouteTypes(List.of(
                "Lathe",
                "HeatTreatment",
                "Grinding",
                "QualityControl"
        ));


        parts = new ArrayList<>();
        for (int i = 0; i < TOTAL_PARTS; i++) {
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

    public static ProcessEngine getInstance(MainController controller) {
        if (instance == null) {
            instance = new ProcessEngine(controller);
        }
        return instance;
    }


    @Override
    protected void initialization() {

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

                System.out.println("MACHINE STATS: " + currentPoint.getMachine().getName() + " actual=" + actual + " ideal=" + ideal);

                String type = currentPoint.getMachine().getType();

                // --- LATHE ---
                if (type.equals("Lathe")) {
                    latheProcessor.handleFinish(currentPoint, finishedPart);
                    break;
                }

                // --- MILLING ---
                if (type.equals("Milling")) {
                    millingProcessor.handleFinish(currentPoint, finishedPart);
                    break;
                }

                // --- DRILLING ---
                if (type.equals("Drilling")) {
                    drillingProcessor.handleFinish(currentPoint, finishedPart);
                    break;
                }

                // --- HEAT TREATMENT ---
                if (type.equals("HeatTreatment")) {
                    heatProcessor.handleFinish(currentPoint, finishedPart);
                    break;
                }

                // --- GRINDING ---
                if (type.equals("Grinding")) {
                    grindingProcessor.handleFinish(currentPoint, finishedPart);
                    break;
                }

                // --- QUALITY CONTROL ---
                if (type.equals("QualityControl")) {
                    qcProcessor.handleFinish(currentPoint, finishedPart);
                    break;
                }

                // --- ERROR ---
                throw new RuntimeException("Unexpected machine type in FINISH: " + type);
        }
    }

    @Override
    protected void simulate() {

        SimulationClock clock = SimulationClock.getInstance();

        while (true) {

            // 1. Если нет событий и всё пусто — выходим
            if (eventList.isEmpty() && !anyQueueNotEmpty() && !anyMachineBusy()) {
                break;
            }

            // 2. Если событий нет, но ещё есть очереди/занятые станки —
            //    это странная ситуация, но чтобы не зависнуть, можно тоже выйти
            if (eventList.isEmpty()) {
                break;
            }

            // 3. Берём время следующего события и двигаем часы
            Double nextTime = eventList.getNextTime();
            if (nextTime == null) {
                break;
            }
            clock.setTime(nextTime);

            // 4. Обрабатываем все события с этим временем
            while (!eventList.isEmpty()
                    && nextTime.equals(eventList.getNextTime())) {

                Event e = eventList.poll();
                runEvent(e);
            }

            // 5. После обработки событий пробуем запустить станки
            for (ProcessingPoint p : processingPointsByType.get("Lathe")) {
                latheProcessor.tryStartLathe(p);
            }
            for (ProcessingPoint p : processingPointsByType.get("Milling")) {
                millingProcessor.tryStartMilling(p);
            }
            for (ProcessingPoint p : processingPointsByType.get("Drilling")) {
                drillingProcessor.tryStartDrilling(p);
            }
            tryStartHeatTreatment();
            for (ProcessingPoint p : processingPointsByType.get("Grinding")) {
                grindingProcessor.tryStartGrinding(p);
            }
            for (ProcessingPoint p : processingPointsByType.get("QualityControl")) {
                qcProcessor.tryStartQC(p, qcQueue);
            }

        }
    }

    @Override
    public void results() {
        controller.showEndTime(SimulationClock.getInstance().getTime());
        System.out.println("=== QUALITY CONTROL SUMMARY ===");
        System.out.println("Accepted parts: " + acceptedParts.size());
        System.out.println("Rejected (trash): " + scrappedParts.size());
        System.out.println("Recycled (reworked): " + recycledParts.size());
        printPerPartSummary();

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

    private void tryStartHeatTreatment() {
        ProcessingPoint heatPoint = chooseProcessingPoint("HeatTreatment");
        heatProcessor.tryStartHeatTreatment(heatPoint);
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
        if (processingPointsByType.containsKey("Milling")) {
            sum += calc.calculateIdealProcessingTime(part, processingPointsByType.get("Milling").get(0).getMachine());
        }
        if (processingPointsByType.containsKey("Drilling")) {
            sum += calc.calculateIdealProcessingTime(part, processingPointsByType.get("Drilling").get(0).getMachine());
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

    private boolean anyQueueNotEmpty() {
        if (!latheQueue.isEmpty()) return true;
        if (!mdQueue.isEmpty()) return true;
        if (!heatQueue.isEmpty()) return true;
        if (!grindingQueue.isEmpty()) return true;
        if (!qcQueue.isEmpty()) return true;
        return false;
    }


    private boolean anyMachineBusy() {
        for (ProcessingPoint p : allProcessingPoints) {
            if (p.isReserved()) return true;
        }
        return false;
    }

    public boolean isAnyMillingFree() {
        for (ProcessingPoint p : processingPointsByType.get("Milling")) {
            if (!p.isReserved()) return true;
        }
        return false;
    }

    public boolean isAnyDrillingFree() {
        for (ProcessingPoint p : processingPointsByType.get("Drilling")) {
            if (!p.isReserved()) return true;
        }
        return false;
    }

    public boolean isEmpty() {
        return eventList.isEmpty();
    }

    private void printPerPartSummary() {
        System.out.println("=== PER-PART QC SUMMARY ===");

        // id -> [accepted, scrapped, recycled]
        Map<Integer, int[]> stats = new HashMap<>();

        for (Part p : acceptedParts) {
            stats.computeIfAbsent(p.getId(), id -> new int[3])[0]++;
        }
        for (Part p : scrappedParts) {
            stats.computeIfAbsent(p.getId(), id -> new int[3])[1]++;
        }
        for (Part p : recycledParts) {
            stats.computeIfAbsent(p.getId(), id -> new int[3])[2]++;
        }

        // Отсортируем по id, чтобы было красиво
        List<Integer> ids = new ArrayList<>(stats.keySet());
        Collections.sort(ids);

        for (Integer id : ids) {
            int[] s = stats.get(id);
            System.out.println(
                    "Part " + id +
                            " -> accepted: " + s[0] +
                            ", scrapped: " + s[1] +
                            ", recycled: " + s[2]
            );
        }

        System.out.println("===============================");
    }


}
