package model.simulation.processor;

import model.entity.Part;
import model.simulation.ProcessingPoint;
import model.simulation.SimulationClock;
import model.simulation.queue.GrindingQueueManager;
import model.simulation.queue.QualityControlQueueManager;
import model.util.random.AcceptingRate;
import model.util.random.PartState;

import java.util.List;

public class QualityControlProcessor implements MachineHandler {

    private final AcceptingRate acceptingRate;
    private final List<Part> accepted;
    private final List<Part> scrapped;
    private final List<Part> recycled;
    private final GrindingQueueManager grindingQueue;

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

    public void tryStartQC(ProcessingPoint point, QualityControlQueueManager qcQueue) {
        if (!point.isReserved() && !qcQueue.isEmpty()) {
            Part next = qcQueue.dequeue();
            point.addQueue(next);
            point.beginService();
        }
    }

}
