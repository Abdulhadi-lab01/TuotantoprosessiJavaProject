package model.simulation.processor;

import model.entity.Part;
import model.simulation.ProcessingPoint;
import model.simulation.queue.LatheQueueManager;
import model.simulation.queue.MillingDrillingQueueManager;

public class LatheProcessor implements MachineHandler {

    private final LatheQueueManager latheQueue;
    private final MillingDrillingQueueManager mdQueue;

    public LatheProcessor(LatheQueueManager latheQueue,
                          MillingDrillingQueueManager mdQueue) {
        this.latheQueue = latheQueue;
        this.mdQueue = mdQueue;
    }

    @Override
    public void handleFinish(ProcessingPoint point, Part part) {
        mdQueue.enqueueFromLathe(part);
    }

    public void tryStartLathe(ProcessingPoint point) {
        if (!point.isReserved() && !latheQueue.isEmpty()) {
            Part next = latheQueue.dequeue();
            point.addQueue(next);
            point.beginService();
        }
    }
}
