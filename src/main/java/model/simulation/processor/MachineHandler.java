package model.simulation.processor;

import model.entity.Part;
import model.simulation.ProcessingPoint;

/**
 * Interface for handling machine processing operations.
 * Defines the contract for finishing part processing at a machine.
 */
public interface MachineHandler {
    /**
     * Handles the completion of part processing at a processing point.
     *
     * @param point the processing point where the part finished
     * @param part the part that finished processing
     */
    void handleFinish(ProcessingPoint point, Part part);
}

