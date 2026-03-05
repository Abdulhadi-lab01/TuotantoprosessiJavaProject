package model.calculations;

import model.entity.Machine;
import model.entity.Part;
import model.util.random.TimeRandomizing;

/*
 * Processing time in this simulator is based on an engineering-style
 * approximation rather than strict industrial norms. The model relies on
 * classical machining time formulas used in manufacturing technology:
 *
 *    Turning:      T = (π * D * L) / (f * N)
 *    Milling:      T = L / (fz * z * N)
 *    Drilling:     T = L / (f * N)
 *    Grinding:     T = L / (feed * N)
 *
 * These formulas describe how machining time depends on cutting length,
 * feed rate and spindle speed. However, real workshop conditions also
 * include tool approach/withdrawal, tool changes, repositioning, setup
 * time, allowances, accuracy requirements and operator actions.
 *
 * Because of this, the simulator uses realistic MIN/MAX time ranges
 * calibrated for camshafts and similar shaft-type parts. The goal is not
 * to calculate exact norms, but to reproduce believable processing times
 * and relative operation complexity.
 */

public class CalculationService {
    // This method calculates the processing time range for a given part and machine
    public TimeRange calculate(Part part, Machine machine) {
        ProcessingStrategy strategy = getStrategy(machine.getType());
        return strategy.calculate(part, machine);
    }

    // This method selects the appropriate processing strategy based on the machine type
    private ProcessingStrategy getStrategy(String type) {
        return switch (type) {
            case "Lathe" -> new LatheStrategy();
            case "Milling" -> new MillingStrategy();
            case "Drilling" -> new DrillingStrategy();
            case "Grinding" -> new GrindingStrategy();
            case "HeatTreatment" -> new HeatingStrategy();
            case "QualityControl" -> new QualityControlStrategy();
            default -> throw new IllegalArgumentException("Unknown equipment type: " + type);
        };
    }

    public double calculateProcessingTime(Part part, Machine machine) {
        TimeRange range = calculate(part, machine);

        double min = range.getMinTime();
        double max = range.getMaxTime();

        TimeRandomizing random = new TimeRandomizing(min, max);
        return random.getBinominal();
    }

    public double calculateIdealProcessingTime(Part part, Machine machine) {
        TimeRange range = calculate(part, machine);
        return (range.getMinTime() + range.getMaxTime()) / 2.0;
    }


}