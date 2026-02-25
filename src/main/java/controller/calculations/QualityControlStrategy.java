package controller.calculations;

import model.entity.Machine;
import model.entity.Part;

public class QualityControlStrategy implements ProcessingStrategy {

    @Override
    public TimeRange calculate(Part part, Machine machine) {
        double L = part.getLength();
        double base = machine.getPower();
        double eff = machine.getEfficiency();

        double tMax = L / base;
        double tMin = L / (base * eff);

        return new TimeRange(tMin, tMax);
    }
}