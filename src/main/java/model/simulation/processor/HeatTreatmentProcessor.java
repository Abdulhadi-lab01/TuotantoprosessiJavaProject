package model.simulation.processor;

import model.entity.Part;
import model.simulation.ProcessingPoint;
import model.simulation.SimulationClock;
import model.simulation.queue.GrindingQueueManager;
import model.simulation.queue.HeatTreatmentQueueManager;

import java.util.ArrayList;
import java.util.List;

public class HeatTreatmentProcessor implements MachineHandler {

    private final HeatTreatmentQueueManager heatQueue;

    private final int batchSize;
    private final double maxWait;
    private final int totalParts;

    private double heatQueueStartTime = -1;
    private int heatProcessed = 0;

    private final List<Part> currentBatch = new ArrayList<>();
    private final GrindingQueueManager grindingQueue;


    public HeatTreatmentProcessor(
            HeatTreatmentQueueManager heatQueue,
            int batchSize,
            double maxWait,
            int totalParts,
            GrindingQueueManager grindingQueue
    ) {
        this.heatQueue = heatQueue;
        this.batchSize = batchSize;
        this.maxWait = maxWait;
        this.totalParts = totalParts;
        this.grindingQueue = grindingQueue;
    }


    /** Добавление детали в очередь печи */
    public boolean enqueue(Part part) {
        boolean first = heatQueue.isEmpty();

        heatQueue.enqueue(part);

        if (first) {
            heatQueueStartTime = SimulationClock.getInstance().getTime();
        }

        return first;
    }

    /** Попытка запуска печи */
    public void tryStartHeatTreatment(ProcessingPoint heatPoint) {

        if (heatPoint.isReserved()) return;

        double now = SimulationClock.getInstance().getTime();
        int queueSize = heatQueue.size();
        int remaining = totalParts - heatProcessed;

        // 1. Обычный режим: осталось >= размера партии
        if (remaining >= batchSize) {

            if (queueSize >= batchSize) {
                startBatch(heatPoint);
                return;
            }

            if (heatQueueStartTime > 0 &&
                    now - heatQueueStartTime >= maxWait &&
                    queueSize > 0) {
                startBatch(heatPoint);
                return;
            }

            return;
        }

        // 2. Конец симуляции: осталось < размера партии
        if (remaining > 0 && queueSize == remaining) {
            startBatch(heatPoint);
            return;
        }

        if (heatQueueStartTime > 0 &&
                now - heatQueueStartTime >= maxWait &&
                queueSize > 0) {
            startBatch(heatPoint);
        }
    }

    private void startBatch(ProcessingPoint heatPoint) {

        currentBatch.clear();

        while (!heatQueue.isEmpty() && currentBatch.size() < batchSize) {
            currentBatch.add(heatQueue.dequeue());
        }

        heatQueueStartTime = -1;

        System.out.print("HEAT BATCH START at time "
                + SimulationClock.getInstance().getTime()
                + ": parts ");
        for (Part p : currentBatch) {
            System.out.print(p.getId() + " ");
        }
        System.out.println();

        Part leader = currentBatch.get(0);
        heatPoint.addQueue(leader);

        if (!heatPoint.isReserved()) {
            heatPoint.beginService();
        }
    }

    /** Завершение партии */
    @Override
    public void handleFinish(ProcessingPoint point, Part part) {
        for (Part p : currentBatch) {
            p.advanceStage();
            grindingQueue.enqueue(p);
        }


        heatProcessed += currentBatch.size();
    }

    public List<Part> getCurrentBatch() {
        return currentBatch;
    }
}
