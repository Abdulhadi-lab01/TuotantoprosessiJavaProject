package model.calculations;

import model.entity.Machine;
import model.entity.Part;

/**
 * Implements milling-time calculations using a difficulty coefficient.
 */
public class MillingStrategy implements ProcessingStrategy {

    /*
     * Milling time estimation using an explicit difficulty coefficient.
     *
     * NOTE:
     *   The resulting time is scaled by a factor of 0.5 to reflect the use of
     *   modern high‑performance CNC equipment, optimized toolpaths and
     *   advanced machining technologies. This prevents excessive queue buildup
     *   in the model.simulation while keeping relative complexity realistic.
     */

    /**
     * Calculates the milling time range for the given part on a milling machine.
     *
     * @param part the part to process
     * @param machine the machine used for processing
     * @return the minimum/maximum processing time range
     */
    @Override
    public TimeRange calculate(Part part, Machine machine) {

        double L = part.getLength();      // mm
        double n = machine.getSpeed();    // rev/min
        double f = machine.getFeed();     // mm/rev
        double eff = machine.getEfficiency();

        // Difficulty coefficient (stored in complexity coefficient field)
        double difficulty = part.getDiff(); // temporarily used as the complexity coefficient

        // Base feed rate
        double feedPerMinute = f * n;

        // Ideal machining time
        double tNominal = L / feedPerMinute;

        // Modern equipment speedup factor
        double speedup = 0.5; // processing is accelerated by a factor of 2

        // Apply difficulty and speedup
        double tComplex = tNominal * difficulty * speedup;

        // Time range
        double tMin = tComplex;
        double tMax = tComplex / eff;

        return new TimeRange(tMin, tMax);
    }
}