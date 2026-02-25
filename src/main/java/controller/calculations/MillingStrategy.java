package controller.calculations;

import model.entity.Machine;
import model.entity.Part;

public class MillingStrategy implements ProcessingStrategy {

  /*
  * Milling time follows the general formula:
  *    T = L / (fz * z * N)
  *
  * Camshaft lobes and similar profiles require multi-pass machining,
  * complex toolpaths and several tool changes. Instead of calculating
  * exact feed per tooth and spindle speed, the simulator uses a realistic
  * range of 10–25 minutes, which corresponds to typical machining time
  * for cam profiles on a 5-axis milling machine.
  */

    @Override
    public TimeRange calculate(Part part, Machine machine) {
        // For milling, we assume speed, feed, depth and efficiency affect the time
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