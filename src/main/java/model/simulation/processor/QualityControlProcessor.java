package model.simulation.processor;

import model.entity.Part;
import model.simulation.ProcessingPoint;
import model.simulation.SimulationClock;
import model.simulation.queue.GrindingQueueManager;
import model.simulation.queue.QualityControlQueueManager;
import model.util.random.AcceptingRate;
import model.util.random.PartState;

import java.util.List;

/**
 * Processor for handling quality control operations on parts.
 * Determines part acceptance, rejection, or recycling based on quality checks.
 * Manages lists of accepted, scrapped, and recycled parts.
 */
public class QualityControlProcessor implements MachineHandler {

    private final AcceptingRate acceptingRate;
    private final List<Part> accepted;
    private final List<Part> scrapped;
    private final List<Part> recycled;
    private final GrindingQueueManager grindingQueue;

    /**
     * Constructs a new QualityControlProcessor.
     *
     * @param acceptingRate the acceptance rate calculator for determining part quality
     * @param accepted list to store accepted parts
     * @param scrapped list to store scrapped/rejected parts
     * @param recycled list to store recycled parts
     * @param grindingQueue the grinding queue manager for recycled parts
     */
    public QualityControlProcessor(
            AcceptingRate acceptingRate,
            List<Part> accepted,
            List<Part> scrapped,
            List<Part> recycled,
            GrindingQueueManager grindingQueue
    ) {
        this.acceptingRate = acceptingRate;
        this.accepted = accepted;
        this.scrapped = scrapped;
        this.recycled = recycled;
        this.grindingQueue = grindingQueue;
    }

    /**
     * Handles the completion of quality control operation.
     * Determines if the part is accepted, scrapped, or recycled.
     * Parts that were already recycled cannot be recycled again and are automatically accepted.
     *
     * @param point the processing point where quality control finished
     * @param part the part that finished quality control
     */
    @Override
    public void handleFinish(ProcessingPoint point, Part part) {

        PartState state = acceptingRate.getPartState();

        if (part.wasRecycled() && state == PartState.Recycle) {
            state = PartState.Accepting;
        }

        switch (state) {

            case Accepting -> {
                part.advanceStage();
                part.markCompleted();
                accepted.add(part);
                part.setFinishTime(SimulationClock.getInstance().getTime());
                part.reportResults();
            }

            case ToTrash -> {
                part.advanceStage();
                part.markCompleted();
                scrapped.add(part);
                part.setFinishTime(SimulationClock.getInstance().getTime());
                part.reportResults();
            }

            case Recycle -> {
                recycled.add(part);
                part.setRecycled(true);
                grindingQueue.enqueue(part);
            }
        }
    }

    /**
     * Attempts to start quality control operation if a processing point is available and parts are waiting.
     *
     * @param point the quality control processing point
     * @param qcQueue the quality control queue manager
     */
    public void tryStartQC(ProcessingPoint point, QualityControlQueueManager qcQueue) {
        if (!point.isReserved() && !qcQueue.isEmpty()) {
            Part next = qcQueue.dequeue();
            point.addQueue(next);
            point.beginService();
        }
    }

}
