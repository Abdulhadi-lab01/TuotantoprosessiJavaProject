package controller.calculations;

import model.entity.Machine;
import model.entity.Part;

public class GrindingStrategy implements ProcessingStrategy {

    @Override
    public TimeRange calculate(Part part, Machine machine) {
        double L = part.getLength();
        double feed = machine.getFeed();
        double eff = machine.getEfficiency();

        double tMax = L / feed;
        double tMin = L / (feed * eff);

        return new TimeRange(tMin, tMax);
    }
}
