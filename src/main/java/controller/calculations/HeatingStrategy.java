package controller.calculations;

import model.entity.Machine;
import model.entity.Part;

public class HeatingStrategy implements ProcessingStrategy {

    /*
     * Induction hardening is performed in batches, not per individual part.
     *
     * Typical industrial practice:
     *   – batch size: ~10 shafts
     *   – full cycle (loading, positioning, heating, quenching, unloading):
     *       12–20 minutes depending on equipment
     *
     * For simulation we assume:
     *      batchSize = 10
     *      baseCycleTime = 15 minutes per batch
     *
     * Efficiency affects only the upper bound.
     */

    @Override
    public TimeRange calculate(Part part, Machine machine) {

        double eff = machine.getEfficiency();

        // Fixed cycle time for a batch of 10 parts
        double baseCycleTime = 15.0; // minutes

        double tMin = baseCycleTime;
        double tMax = baseCycleTime / eff;

        return new TimeRange(tMin, tMax);
    }
}


