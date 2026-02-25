package controller.calculations;

import model.entity.Machine;
import model.entity.Part;

public class GrindingStrategy implements ProcessingStrategy {

    /*
     * Simplified grinding time estimation.
     *
     * Grinding focuses on bearing journals only. Shaft length or geometry
     * does not significantly affect the operation.
     *
     * Modern CNC grinding typically takes ~2–4 minutes per journal,
     * including:
     *   – positioning
     *   – rough pass
     *   – finish pass
     *   – spark‑out
     *   – wheel approach/withdrawal
     *
     * For simulation purposes we assume:
     *      timePerJournal = 3 minutes
     *
     *      T_nominal = num_journals * 3
     *      T_min = T_nominal
     *      T_max = T_nominal / efficiency
     */

    @Override
    public TimeRange calculate(Part part, Machine machine) {

        double journals = part.getJournals();
        double eff = machine.getEfficiency();

        // Time per journal in minutes
        double timePerJournal = 3.0;

        double tNominal = journals * timePerJournal;

        double tMin = tNominal;
        double tMax = tNominal / eff;

        return new TimeRange(tMin, tMax);
    }
}
