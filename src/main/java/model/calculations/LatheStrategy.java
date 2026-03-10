package model.calculations;

import model.entity.Machine;
import model.entity.Part;

/**
 * Implements turning-time calculations for lathe operations.
 */
public class LatheStrategy implements ProcessingStrategy {

    /*
     * Simplified turning time estimation for shaft-type parts.
     *
     * The model uses feed-per-minute as a base and applies a bounded
     * complexity factor based on the number of journals, part diameter
     * and material hardness. Cams and holes are intentionally ignored,
     * as they are not machined on a lathe.
     */

    /**
     * Calculates the turning time range for the given part on a lathe machine.
     *
     * @param part the part to process
     * @param machine the machine used for processing
     * @return the minimum/maximum processing time range
     */
    @Override
    public TimeRange calculate(Part part, Machine machine) {

        // Cutting length, mm
        double L = part.getLength();

        // Spindle speed, rev/min
        double n = machine.getSpeed();

        // Feed per revolution, mm/rev
        double f = machine.getFeed();

        // Machine efficiency, 0 < eff ≤ 1
        double eff = machine.getEfficiency();

        // Base feed rate, mm/min
        double feedPerMinute = f * n;

        // Ideal single-pass turning time, minutes
        double tNominal = L / feedPerMinute;

        // --- Complexity factor for turning ---

        // Journals: more shoulders → more passes and transitions
        int journals = part.getJournals();

        // Diameter: larger diameters usually require lower cutting speed / more passes
        int diameter = part.getDiameter();

        // Hardness: harder material → lower feed/speed in reality
        int hardness = part.getHardness();

        double complexity =
                1.0
                        + 0.03 * journals                    // +3% per journal
                        + 0.01 * Math.max(0, (diameter - 40) / 10.0) // +1% per 10 mm above 40 mm
                        + 0.01 * Math.max(0, (hardness - 200) / 50.0); // +1% per 50 HB above 200

        // Cap complexity to avoid unrealistic explosion
        complexity = Math.min(complexity, 1.5);

        double tComplex = tNominal * complexity;

        // Time range: ideal vs. realistic
        double tMin = tComplex;        // ideal conditions
        double tMax = tComplex / eff;  // with efficiency losses

        return new TimeRange(tMin, tMax);
    }
}