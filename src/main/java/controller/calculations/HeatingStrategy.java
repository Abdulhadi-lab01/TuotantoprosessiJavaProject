package controller.calculations;

import model.entity.Machine;
import model.entity.Part;

public class HeatingStrategy implements ProcessingStrategy {

  /*
  * Induction hardening heats each zone of the shaft within seconds, but
  * the full cycle includes positioning, rotation, zone-by-zone heating,
  * quenching and handling. For a camshaft-sized part, the total cycle
  * typically falls within 1–4 minutes.
  *
  * The simulator uses this realistic range instead of calculating exact
  * heating rates, since the goal is to model production flow rather than
  * metallurgical parameters.
  */

    @Override
    public TimeRange calculate(Part part, Machine machine) {
        // For heating, we assume power is the main factor, and efficiency affects it
        double base = machine.getPower();
        double eff = machine.getEfficiency();

        double tMax = part.getLength() / base;
        double tMin = part.getLength() / (base * eff);

        return new TimeRange(tMin, tMax);
    }
}
