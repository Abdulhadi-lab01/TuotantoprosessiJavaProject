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

        if (!part.isDrillingDone()) {
            // Drilling ещё не было → обязательно туда
            mdQueue.enqueueAfterMilling(part);
        } else {
            // Обе операции выполнены → Heating
            heatQueue.enqueue(part);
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
