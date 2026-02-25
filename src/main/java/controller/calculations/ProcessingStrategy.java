package controller.calculations;
import model.entity.Machine;
import model.entity.Part;

public interface ProcessingStrategy {
    // This method calculates the processing time range for a given part and machine
    TimeRange calculate(Part part, Machine machine);
}