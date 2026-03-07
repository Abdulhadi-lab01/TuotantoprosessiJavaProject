package model.simulation.processor;

import model.entity.Part;
import model.simulation.ProcessingPoint;
import model.simulation.queue.HeatTreatmentQueueManager;
import model.simulation.queue.MillingDrillingQueueManager;

public class DrillingProcessor implements MachineHandler {

    private final MillingDrillingQueueManager mdQueue;
    private final HeatTreatmentQueueManager heatQueue;

    public DrillingProcessor(MillingDrillingQueueManager mdQueue,
                             HeatTreatmentQueueManager heatQueue) {
        this.mdQueue = mdQueue;
        this.heatQueue = heatQueue;
    }

    @Override
    public void handleFinish(ProcessingPoint point, Part part) {

        part.setDrillingDone(true);

        if (!part.isMillingDone()) {
            mdQueue.enqueueNeedMilling(part);
        } else {
            heatQueue.enqueue(part);
        }
    }

    public void tryStartDrilling(ProcessingPoint point) {
        if (!point.isReserved() && mdQueue.hasForDrilling()) {
            Part next = mdQueue.nextForDrilling();
            point.addQueue(next);
            point.beginService();
        }
    }
}