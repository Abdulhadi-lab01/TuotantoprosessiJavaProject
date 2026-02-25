package controller.calculations;
import model.entity.Machine;
import model.entity.Part;

public class LatheStrategy implements ProcessingStrategy{

    @Override
    public TimeRange calculate(Part part, Machine machine) {
        double L = part.getLength();
        double v = machine.getSpeed();
        double f = machine.getFeed();
        double eff = machine.getEfficiency();

        double tMax = L / (v * f);
        double tMin = L / (v * f * eff);

        return new TimeRange(tMin, tMax);
    }
}