package model.simulation.processor;

import model.entity.Part;
import model.simulation.ProcessingPoint;
import model.simulation.queue.MillingDrillingQueueManager;
import model.simulation.queue.HeatTreatmentQueueManager;

public class MillingProcessor implements MachineHandler {

    private final MillingDrillingQueueManager mdQueue;
    private final HeatTreatmentQueueManager heatQueue;

    public MillingProcessor(MillingDrillingQueueManager mdQueue,
                            HeatTreatmentQueueManager heatQueue) {
        this.mdQueue = mdQueue;
        this.heatQueue = heatQueue;
    }

    @Override
    public void handleFinish(ProcessingPoint point, Part part) {

        part.setMillingDone();

        // Если Drilling уже было → Heating
        if (part.isDrillingDone()) {
            heatQueue.enqueue(part);
        } else {
            // Drilling ещё не было → отправляем в очередь Drilling
            mdQueue.enqueueForDrilling(part);
        }
    }

    public void tryStartMilling(ProcessingPoint point) {
        if (!point.isReserved() && mdQueue.hasForMilling()) {
            Part next = mdQueue.nextForMilling();
            point.addQueue(next);
            point.beginService();
        }
    }
}