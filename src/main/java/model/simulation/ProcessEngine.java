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

public class ProcessEngine extends Engine {

    private static ProcessEngine instance;

    // Две части контроллера
    private final IControllerVtoM input;   // параметры от UI
    private final IControllerMtoV output;  // вывод результатов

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

    // ✔ Правильный конструктор
    private ProcessEngine(IControllerVtoM input, IControllerMtoV output) {
        super(output);        // Engine получает выводную часть
        this.input = input;   // ProcessEngine получает вводную часть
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

    // ✔ Исправленный getInstance
    public static ProcessEngine getInstance(IControllerVtoM input, IControllerMtoV output) {
        if (instance == null) {
            instance = new ProcessEngine(input, output);
        }
        return instance;
    }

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

    @Override
    protected void runEvent(Event e) {
        switch ((EventType) e.getType()) {
            case ARRIVAL:
                Part arrivingPart = getNextPart();
                if (arrivingPart != null) {

                    // 🔵 УВЕДОМЛЯЕМ UI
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
                // 🟢 УВЕДОМЛЯЕМ UI
                for (SimulationListener l : listeners) {
                    l.onPartFinished(finishedPart, currentPoint.getMachine(), SimulationClock.getInstance().getTime());
                }
                break;
        }
    }

    @Override
    protected void simulate() {

        SimulationClock clock = SimulationClock.getInstance();
        System.out.println("[ENGINE] Simulation thread started");

        while (true) {

            // === ОСТАНОВКА ===
            if (!isRunning()) {
                return;
            }

            // === ПАУЗА ===
            synchronized (getPauseLock()) {
                while (isPaused()) {
                    try {
                        getPauseLock().wait();
                    } catch (InterruptedException e) {
                        System.out.println("[ENGINE] Interrupted while PAUSED → exiting");
                        return; // поток прерван → выходим
                    }
                }
            }

            // === УСЛОВИЯ ЗАВЕРШЕНИЯ ===
            if (eventList.isEmpty() && !anyQueueNotEmpty() && !anyMachineBusy()) {
                return;
            }

            if (eventList.isEmpty()) {
                return;
            }

            // === ВРЕМЯ СЛЕДУЮЩЕГО СОБЫТИЯ ===
            Double nextTime = eventList.getNextTime();
            if (nextTime == null) return;

            clock.setTime(nextTime);

            // === ОБРАБОТКА ВСЕХ СОБЫТИЙ С ЭТИМ ВРЕМЕНЕМ ===
            while (!eventList.isEmpty() && nextTime.equals(eventList.getNextTime())) {

                // Остановка
                if (!isRunning()) {
                    return;
                }

                // Пауза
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

            // === ЗАДЕРЖКА ДЛЯ АНИМАЦИИ ===
            if (getDelay() > 0) {
                try {
                    Thread.sleep(getDelay());
                } catch (InterruptedException e) {
                    return; // поток прерван → выходим
                }
            }

            // === ЗАПУСК СТАНКОВ ===

            // 1. Lathe
            for (ProcessingPoint p : processingPointsByType.get("Lathe")) {
                latheProcessor.tryStartLathe(p);
            }

            // 2. Milling и Drilling сначала обрабатывают свои очереди
            for (ProcessingPoint p : processingPointsByType.get("Milling")) {
                millingProcessor.tryStartMilling(p);
            }
            for (ProcessingPoint p : processingPointsByType.get("Drilling")) {
                drillingProcessor.tryStartDrilling(p);
            }

            // 3. Теперь можно попытаться отправить из Queue2
            mdQueue.tryDispatch();

            // 4. Остальные этапы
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
        output.showEndTime(SimulationClock.getInstance().getTime());

        System.out.println("=== QUALITY CONTROL SUMMARY ===");
        System.out.println("Accepted parts: " + acceptedParts.size());
        System.out.println("Rejected (trash): " + scrappedParts.size());
        System.out.println("Recycled (reworked): " + recycledParts.size());

        // NEW: save statistics
        SimulationStats stats = new SimulationStats(this);
        new StatisticsDao().save(stats);
    }

    public void setPartTemplate(Part template) {
        this.partTemplate = template;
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
        return input.getPartAmount();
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

    public void addListener(SimulationListener l) {
        listeners.add(l);
    }

    @Override
    public void startSimulation() {
        super.start();
    }

    public List<Machine> getAllMachines() {
        List<Machine> list = new ArrayList<>();
        for (ProcessingPoint p : allProcessingPoints) {
            list.add(p.getMachine());
        }
        return list;
    }

    public static void reset() {
        if (instance != null) {
            instance.stopSimulation();
            SimulationClock.getInstance().reset();
        }
        instance = null;
    }


    public boolean isAccepted(Part p) {
        return acceptedParts.contains(p);
    }

    public boolean isScrapped(Part p) {
        return scrappedParts.contains(p);
    }

    public boolean isRecycled(Part p) {
        return recycledParts.contains(p);
    }
}