package model.simulation.processor;

import model.entity.Part;
import model.simulation.ProcessingPoint;
import model.simulation.queue.MillingDrillingQueueManager;
import model.simulation.queue.HeatTreatmentQueueManager;

/**
 * Processor for handling drilling operations on parts.
 * Manages the workflow between drilling, milling, and heat treatment stages.
 */
public class DrillingProcessor implements MachineHandler {

    private final MillingDrillingQueueManager mdQueue;
    private final HeatTreatmentQueueManager heatQueue;

    /**
     * Constructs a new DrillingProcessor.
     *
     * @param mdQueue the milling/drilling queue manager
     * @param heatQueue the heat treatment queue manager
     */
    public DrillingProcessor(MillingDrillingQueueManager mdQueue,
                             HeatTreatmentQueueManager heatQueue) {
        this.mdQueue = mdQueue;
        this.heatQueue = heatQueue;
    }

    /**
     * Handles the completion of drilling operation.
     * If milling was already done, sends to heat treatment; otherwise, sends to milling queue.
     *
     * @param point the processing point where drilling finished
     * @param part the part that finished drilling
     */
    @Override
    public void handleFinish(ProcessingPoint point, Part part) {

        part.setDrillingDone();

        // If Milling was already done → Heating
        if (part.isMillingDone()) {
            heatQueue.enqueue(part);
        } else {
            // Milling not done yet → send to Milling queue
            mdQueue.enqueueForMilling(part);
        }
    }

    /**
     * Attempts to start drilling operation if a processing point is available and parts are waiting.
     *
     * @param point the drilling processing point
     */
    public void tryStartDrilling(ProcessingPoint point) {
        if (!point.isReserved() && mdQueue.hasForDrilling()) {
            Part next = mdQueue.nextForDrilling();
            point.addQueue(next);
            point.beginService();
        }
    }
}