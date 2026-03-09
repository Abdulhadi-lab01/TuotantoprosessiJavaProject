package model.simulation.processor;

import model.entity.Part;
import model.simulation.ProcessingPoint;
import model.simulation.queue.MillingDrillingQueueManager;
import model.simulation.queue.HeatTreatmentQueueManager;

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

        part.setDrillingDone();

        // Если Milling уже было → Heating
        if (part.isMillingDone()) {
            heatQueue.enqueue(part);
        } else {
            // Milling ещё не было → отправляем в очередь Milling
            mdQueue.enqueueForMilling(part);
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