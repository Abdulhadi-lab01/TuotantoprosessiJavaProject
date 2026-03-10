package model.simulation.processor;

import model.entity.Part;
import model.simulation.ProcessEngine;
import model.simulation.ProcessingPoint;
import model.simulation.queue.LatheQueueManager;
import model.simulation.queue.MillingDrillingQueueManager;

/**
 * Processor for handling lathe operations on parts.
 * Manages the workflow from lathe to milling/drilling stages.
 */
public class LatheProcessor implements MachineHandler {

    private final LatheQueueManager latheQueue;
    private final MillingDrillingQueueManager mdQueue;
    private final ProcessEngine engine;

    /**
     * Constructs a new LatheProcessor.
     *
     * @param latheQueue the lathe queue manager
     * @param mdQueue the milling/drilling queue manager
     * @param engine the process engine
     */
    public LatheProcessor(LatheQueueManager latheQueue,
                          MillingDrillingQueueManager mdQueue,
                          ProcessEngine engine) {
        this.latheQueue = latheQueue;
        this.mdQueue = mdQueue;
        this.engine = engine;
    }

    /**
     * Handles the completion of lathe operation.
     * Sends the part to milling/drilling queue.
     *
     * @param point the processing point where lathe operation finished
     * @param part the part that finished lathe processing
     */
    @Override
    public void handleFinish(ProcessingPoint point, Part part) {
        mdQueue.enqueueAfterLathe(part);
    }

    /**
     * Attempts to start lathe operation if a processing point is available and parts are waiting.
     *
     * @param point the lathe processing point
     */
    public void tryStartLathe(ProcessingPoint point) {
        if (!point.isReserved() && !latheQueue.isEmpty()) {
            Part next = latheQueue.dequeue();
            point.addQueue(next);
            point.beginService();
        }
    }

}
