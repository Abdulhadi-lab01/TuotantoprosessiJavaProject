package model.simulation.processor;

import model.entity.Part;
import model.simulation.ProcessEngine;
import model.simulation.ProcessingPoint;
import model.simulation.queue.LatheQueueManager;
import model.simulation.queue.MillingDrillingQueueManager;

public class LatheProcessor implements MachineHandler {

    private final LatheQueueManager latheQueue;
    private final MillingDrillingQueueManager mdQueue;
    private final ProcessEngine engine;

    public LatheProcessor(LatheQueueManager latheQueue,
                          MillingDrillingQueueManager mdQueue,
                          ProcessEngine engine) {
        this.latheQueue = latheQueue;
        this.mdQueue = mdQueue;
        this.engine = engine;
    }

    @Override
    public void handleFinish(ProcessingPoint point, Part part) {
        boolean millingFree = engine.isAnyMillingFree();
        mdQueue.enqueueAfterLathe(part, millingFree);
    }



    public void tryStartLathe(ProcessingPoint point) {
        if (!point.isReserved() && !latheQueue.isEmpty()) {
            Part next = latheQueue.dequeue();
            point.addQueue(next);
            point.beginService();
        }
    }

}
