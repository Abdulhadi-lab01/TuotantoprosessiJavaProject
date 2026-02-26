package controller.calculations;

import model.entity.Machine;
import model.entity.Part;

public class QualityControlStrategy implements ProcessingStrategy {

    /*
     * Quality control in mass production focuses on:
     *   – runout (radial and face)
     *   – sampled roughness
     *   – visual inspection
     *
     * Full geometry is NOT checked for every shaft.
     *
     * Model with human factor and handling time:
     *      baseTime     = 4.5 minutes (setup + runout + visual)
     *      perJournal   = 0.45 minutes
     *      handlingTime = 3 minutes (transportation + mounting + removal)
     *
     * Efficiency affects only the upper bound.
     */

    @Override
    public TimeRange calculate(Part part, Machine machine) {

        double journals = part.getJournals();
        double eff = machine.getEfficiency();

        double baseTime = 4.5;        // minutes
        double perJournal = 0.45;     // minutes per journal
        double handlingTime = 3.0;    // minutes (transport + setup + removal)

        double tNominal = baseTime + journals * perJournal + handlingTime;

        double tMin = tNominal;
        double tMax = tNominal / eff;

        return new TimeRange(tMin, tMax);
    }
}
