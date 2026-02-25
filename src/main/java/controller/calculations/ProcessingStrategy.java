package controller.calculations;
import model.entity.Machine;
import model.entity.Part;

public interface ProcessingStrategy {
    TimeRange calculate(Part part, Machine machine);
}