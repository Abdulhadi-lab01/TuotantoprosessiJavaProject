package model.simulation.processor;

import model.entity.Part;
import model.simulation.ProcessingPoint;
import model.simulation.queue.GrindingQueueManager;
import model.simulation.queue.QualityControlQueueManager;

public class GrindingProcessor implements MachineHandler {

    private final GrindingQueueManager grindingQueue;
    private final QualityControlQueueManager qcQueue;

    public GrindingProcessor(GrindingQueueManager grindingQueue,
                             QualityControlQueueManager qcQueue) {
        this.grindingQueue = grindingQueue;
        this.qcQueue = qcQueue;
    }

    @Override
    public void handleFinish(ProcessingPoint point, Part part) {
        // Маршрут здесь не двигаем и не спрашиваем
        qcQueue.enqueue(part);
    }

    public void tryStartGrinding(ProcessingPoint point) {
        if (!point.isReserved() && !grindingQueue.isEmpty()) {
            Part next = grindingQueue.dequeue();
            point.addQueue(next);
            point.beginService();
        }
    }
}
