package controller.calculations;

import model.entity.Machine;
import model.entity.Part;

public class CalculationService {
    public TimeRange calculate(Part part, Machine eq) {
        ProcessingStrategy strategy = getStrategy(eq.getType());
        return strategy.calculate(part, eq);
    }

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
}