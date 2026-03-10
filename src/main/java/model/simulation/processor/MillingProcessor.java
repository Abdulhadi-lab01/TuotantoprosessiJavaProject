package model.simulation.processor;

import model.entity.Part;
import model.simulation.ProcessingPoint;
import model.simulation.queue.MillingDrillingQueueManager;
import model.simulation.queue.HeatTreatmentQueueManager;

/**
 * Processor for handling milling operations on parts.
 * Manages the workflow between milling, drilling, and heat treatment stages.
 */
public class MillingProcessor implements MachineHandler {

    private final MillingDrillingQueueManager mdQueue;
    private final HeatTreatmentQueueManager heatQueue;

    /**
     * Constructs a new MillingProcessor.
     *
     * @param mdQueue the milling/drilling queue manager
     * @param heatQueue the heat treatment queue manager
     */
    public MillingProcessor(MillingDrillingQueueManager mdQueue,
                            HeatTreatmentQueueManager heatQueue) {
        this.mdQueue = mdQueue;
        this.heatQueue = heatQueue;
    }

    /**
     * Handles the completion of milling operation.
     * If drilling was already done, sends to heat treatment; otherwise, sends to drilling queue.
     *
     * @param point the processing point where milling finished
     * @param part the part that finished milling
     */
    @Override
    public void handleFinish(ProcessingPoint point, Part part) {

        part.setMillingDone();

        // If Drilling was already done → Heating
        if (part.isDrillingDone()) {
            heatQueue.enqueue(part);
        } else {
            // Drilling not done yet → send to Drilling queue
            mdQueue.enqueueForDrilling(part);
        }
    }

    /**
     * Attempts to start milling operation if a processing point is available and parts are waiting.
     *
     * @param point the milling processing point
     */
    public void tryStartMilling(ProcessingPoint point) {
        if (!point.isReserved() && mdQueue.hasForMilling()) {
            Part next = mdQueue.nextForMilling();
            point.addQueue(next);
            point.beginService();
        }
    }
}