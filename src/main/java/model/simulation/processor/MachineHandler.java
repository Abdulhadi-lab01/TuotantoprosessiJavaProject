package model.simulation.processor;

import model.entity.Part;
import model.simulation.ProcessingPoint;

public interface MachineHandler {
    void handleFinish(ProcessingPoint point, Part part);
}

