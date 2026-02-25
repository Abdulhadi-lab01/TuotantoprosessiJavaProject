package controller.calculations;
import model.entity.Machine;
import model.entity.Part;

public class MillingStrategy implements ProcessingStrategy {

    @Override
    public TimeRange calculate(Part part, Machine machine) {
        double L = part.getLength();
        double v = machine.getSpeed();
        double f = machine.getFeed();
        double depth = machine.getDepth();
        double eff = machine.getEfficiency();

        double tMax = L / (v * f * depth);
        double tMin = L / (v * f * depth * eff);

        return new TimeRange(tMin, tMax);
    }
}