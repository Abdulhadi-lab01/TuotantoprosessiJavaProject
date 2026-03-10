package model.simulation.processor;

import model.entity.Part;
import model.simulation.ProcessingPoint;
import model.simulation.queue.GrindingQueueManager;
import model.simulation.queue.QualityControlQueueManager;

/**
 * Processor for handling grinding operations on parts.
 * Manages the workflow between grinding and quality control stages.
 */
public class GrindingProcessor implements MachineHandler {

    private final GrindingQueueManager grindingQueue;
    private final QualityControlQueueManager qcQueue;

    /**
     * Constructs a new GrindingProcessor.
     *
     * @param grindingQueue the grinding queue manager
     * @param qcQueue the quality control queue manager
     */
    public GrindingProcessor(GrindingQueueManager grindingQueue,
                             QualityControlQueueManager qcQueue) {
        this.grindingQueue = grindingQueue;
        this.qcQueue = qcQueue;
    }

    /**
     * Handles the completion of grinding operation.
     * Sends the part to quality control queue.
     *
     * @param point the processing point where grinding finished
     * @param part the part that finished grinding
     */
    @Override
    public void handleFinish(ProcessingPoint point, Part part) {
        // Route is not advanced here
        qcQueue.enqueue(part);
    }

    /**
     * Attempts to start grinding operation if a processing point is available and parts are waiting.
     *
     * @param point the grinding processing point
     */
    public void tryStartGrinding(ProcessingPoint point) {
        if (!point.isReserved() && !grindingQueue.isEmpty()) {
            Part next = grindingQueue.dequeue();
            point.addQueue(next);
            point.beginService();
        }
    }
}
