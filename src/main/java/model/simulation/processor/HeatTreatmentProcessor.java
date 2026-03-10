package model.simulation.processor;

import model.entity.Part;
import model.simulation.ProcessingPoint;
import model.simulation.SimulationClock;
import model.simulation.queue.GrindingQueueManager;
import model.simulation.queue.HeatTreatmentQueueManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Processor for handling batch heat treatment operations on parts.
 * Manages batch processing where multiple parts are treated together.
 * Implements batch formation logic based on batch size and maximum wait time.
 */
public class HeatTreatmentProcessor implements MachineHandler {

    private final HeatTreatmentQueueManager heatQueue;

    private final int batchSize;
    private final double maxWait;
    private final int totalParts;

    private double heatQueueStartTime = -1;
    private int heatProcessed = 0;

    private final List<Part> currentBatch = new ArrayList<>();
    private final GrindingQueueManager grindingQueue;


    /**
     * Constructs a new HeatTreatmentProcessor.
     *
     * @param heatQueue the heat treatment queue manager
     * @param batchSize the maximum number of parts in a batch
     * @param maxWait the maximum wait time for batch formation
     * @param totalParts the total number of parts in the simulation
     * @param grindingQueue the grinding queue manager for processed parts
     */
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


    /**
     * Adds a part to the heat treatment queue.
     * Records the start time when the first part is added.
     *
     * @param part the part to add to the queue
     * @return true if this is the first part in the queue, false otherwise
     */
    public boolean enqueue(Part part) {
        boolean first = heatQueue.isEmpty();

        heatQueue.enqueue(part);

        if (first) {
            heatQueueStartTime = SimulationClock.getInstance().getTime();
        }

        return first;
    }

    /**
     * Attempts to start heat treatment batch processing.
     * Batch is started if:
     * - Enough parts are waiting (batchSize reached), OR
     * - Maximum wait time exceeded and at least one part is waiting, OR
     * - End of simulation and all remaining parts are waiting
     *
     * @param heatPoint the heat treatment processing point
     */
    public void tryStartHeatTreatment(ProcessingPoint heatPoint) {

        if (heatPoint.isReserved()) return;

        double now = SimulationClock.getInstance().getTime();
        int queueSize = heatQueue.size();
        int remaining = totalParts - heatProcessed;

        // 1. Normal mode: remaining parts >= batch size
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

        // 2. End of simulation: remaining parts < batch size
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

    /**
     * Starts a new batch of parts for heat treatment.
     * Dequeues parts up to batch size and begins service with the batch leader.
     *
     * @param heatPoint the heat treatment processing point
     */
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

    /**
     * Handles the completion of batch heat treatment.
     * Advances all parts in the batch to the next stage and sends them to grinding queue.
     *
     * @param point the processing point where heat treatment finished
     * @param part the leader part of the batch (other batch parts are in currentBatch)
     */
    @Override
    public void handleFinish(ProcessingPoint point, Part part) {
        for (Part p : currentBatch) {
            p.advanceStage();
            grindingQueue.enqueue(p);
        }


        heatProcessed += currentBatch.size();
    }

    /**
     * Gets the current batch of parts being heat treated.
     *
     * @return the list of parts in the current batch
     */
    public List<Part> getCurrentBatch() {
        return currentBatch;
    }
}
