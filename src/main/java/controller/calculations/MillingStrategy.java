package controller.calculations;

import model.entity.Machine;
import model.entity.Part;

public class MillingStrategy implements ProcessingStrategy {

    /*
     * Milling time estimation using an explicit difficulty coefficient.
     *
     * NOTE:
     *   The resulting time is scaled by a factor of 0.5 to reflect the use of
     *   modern high‑performance CNC equipment, optimized toolpaths and
     *   advanced machining technologies. This prevents excessive queue buildup
     *   in the simulation while keeping relative complexity realistic.
     */

    @Override
    public TimeRange calculate(Part part, Machine machine) {

        double L = part.getLength();      // mm
        double n = machine.getSpeed();    // rev/min
        double f = machine.getFeed();     // mm/rev
        double eff = machine.getEfficiency();

        // Difficulty coefficient (stored in coef_сложности)
        double difficulty = part.getDiff(); // временно используем как коэффициент

        // Base feed rate
        double feedPerMinute = f * n;

        // Ideal machining time
        double tNominal = L / feedPerMinute;

        // Modern equipment speedup factor
        double speedup = 0.5; // ускорение обработки в 2 раза

        // Apply difficulty and speedup
        double tComplex = tNominal * difficulty * speedup;

        // Time range
        double tMin = tComplex;
        double tMax = tComplex / eff;

        return new TimeRange(tMin, tMax);
    }
}
