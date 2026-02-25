package controller.calculations;
import model.entity.Machine;
import model.entity.Part;

public class DrillingStrategy implements ProcessingStrategy {

    @Override
    public TimeRange calculate(Part part, Machine machine) {
        double holes = part.getHoles();
        double feed = machine.getFeed();
        double eff = machine.getEfficiency();

        double tMax = holes / feed;
        double tMin = holes / (feed * eff);

        return new TimeRange(tMin, tMax);
    }
}