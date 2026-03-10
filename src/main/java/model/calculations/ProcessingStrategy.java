package model.calculations;
import model.entity.Machine;
import model.entity.Part;

/**
 * Defines a strategy for calculating processing time ranges per machine type.
 */
public interface ProcessingStrategy {
    // This method calculates the processing time range for a given part and machine
    /**
     * Calculates the processing time range for a given part and machine.
     *
     * @param part the part to process
     * @param machine the machine used for processing
     * @return the minimum/maximum processing time range
     */
    TimeRange calculate(Part part, Machine machine);
}