package controller.calculations;

import model.entity.Machine;
import model.entity.Part;

public class QualityControlStrategy implements ProcessingStrategy {

  /*
  * Quality control includes dimensional inspection, runout checks,
  * hardness testing and part repositioning. Actual inspection time varies
  * widely depending on accuracy requirements, but a realistic range for
  * a shaft-type part is 3–12 minutes.
  *
  * This range reflects typical workshop practice and ensures believable
  * flow simulation.
  */

    @Override
    public TimeRange calculate(Part part, Machine machine) {
        // For quality control, we can use a fixed base time or derive it from machine power
        double L = part.getLength();
        double base = machine.getPower();
        double eff = machine.getEfficiency();

        double tMax = L / base;
        double tMin = L / (base * eff);

        return new TimeRange(tMin, tMax);
    }
}