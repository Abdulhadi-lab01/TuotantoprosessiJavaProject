package controller.calculations;

import model.entity.Machine;
import model.entity.Part;

public class HeatingStrategy implements ProcessingStrategy {

    @Override
    public TimeRange calculate(Part part, Machine machine) {
        double base = machine.getPower(); // условная мощность
        double eff = machine.getEfficiency();

        double tMax = part.getLength() / base;
        double tMin = part.getLength() / (base * eff);

        return new TimeRange(tMin, tMax);
    }
}
