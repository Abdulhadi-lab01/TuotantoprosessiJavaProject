package controller.calculations;

import model.entity.Machine;
import model.entity.Part;

public class LatheStrategy implements ProcessingStrategy{

  /*
  * Turning time is conceptually based on the classical formula:
  *    T = (π * D * L) / (f * N)
  *
  * In practice, actual time depends on the number of passes, allowance,
  * required surface finish and possible re-clamping. For shaft-type parts
  * of this size, a realistic processing range is 3–8 minutes. This range
  * reflects typical roughing + finishing operations under normal workshop
  * conditions.
  */

    @Override
    public TimeRange calculate(Part part, Machine machine) {
        // For lathe processing, we assume speed and feed are the main factors, and efficiency affects it
        double L = part.getLength();
        double v = machine.getSpeed();
        double f = machine.getFeed();
        double eff = machine.getEfficiency();

        double tMax = L / (v * f);
        double tMin = L / (v * f * eff);

        return new TimeRange(tMin, tMax);
    }
}