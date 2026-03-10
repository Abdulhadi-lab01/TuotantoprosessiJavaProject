package model.calculations;

import model.entity.Machine;
import model.entity.Part;

/**
 * Implements heat-treatment time calculations for batch induction hardening.
 */
public class HeatingStrategy implements ProcessingStrategy {

    /*
     * Induction hardening is performed in batches, not per individual part.
     *
     * Typical industrial practice:
     *   – batch size: ~10 shafts
     *   – full cycle (loading, positioning, heating, quenching, unloading):
     *       12–20 minutes depending on equipment
     *
     * For model.simulation we assume:
     *      batchSize = 10
     *      baseCycleTime = 15 minutes per batch
     *
     * Efficiency affects only the upper bound.
     */

    /**
     * Calculates the heat-treatment time range for the given part batch cycle.
     *
     * @param part the part to process
     * @param machine the machine used for processing
     * @return the minimum/maximum processing time range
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
