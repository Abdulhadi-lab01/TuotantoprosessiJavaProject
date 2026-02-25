package controller.calculations;

import model.entity.Machine;
import model.entity.Part;

public class GrindingStrategy implements ProcessingStrategy {

  /*
  * Grinding uses the same conceptual model as turning, but with much
  * smaller feeds and multiple spark-out passes. Actual time depends on
  * the number of journals, required accuracy, allowance and wheel dressing.
  *
  * A realistic range for grinding several journals on a camshaft is
  * 8–25 minutes. This reflects typical workshop practice rather than
  * theoretical feed/speed calculations.
  */


    @Override
    public TimeRange calculate(Part part, Machine machine) {
        // For grinding, we assume feed rate is the main factor, and efficiency affects it
        double L = part.getLength();
        double feed = machine.getFeed();
        double eff = machine.getEfficiency();

        double tMax = L / feed;
        double tMin = L / (feed * eff);

        return new TimeRange(tMin, tMax);
    }
}
