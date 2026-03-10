package model.calculations;

import model.entity.Machine;
import model.entity.Part;

/**
 * Implements drilling-time calculations based on average time per hole.
 */
public class DrillingStrategy implements ProcessingStrategy {

    /*
     * Simplified drilling time estimation.
     *
     * Even with fixtures and modern CNC equipment, drilling includes:
     *   – positioning and clamping
     *   – tool approach and withdrawal
     *   – chip evacuation
     *   – possible retraction cycles
     *   – operator actions (setup, repositioning)
     *
     * For model.simulation purposes we assume ~2.5 minutes per hole.
     *
     *      T_nominal = holes * 2.5 minutes
     *
     * Machine efficiency affects only the upper bound:
     *
     *      T_min = T_nominal
     *      T_max = T_nominal / efficiency
     */

    /**
     * Calculates the drilling time range for the given part.
     *
     * @param part the part to process
     * @param machine the machine used for processing
     * @return the minimum/maximum processing time range
     */
    @Override
    public TimeRange calculate(Part part, Machine machine) {

        double holes = part.getHoles();
        double eff = machine.getEfficiency();

        // Average drilling time per hole (minutes)
        double timePerHole = 2.5;

        // Nominal drilling time
        double tNominal = holes * timePerHole;

        double tMin = tNominal;        // ideal conditions
        double tMax = tNominal / eff;  // real-world losses

        return new TimeRange(tMin, tMax);
    }
}