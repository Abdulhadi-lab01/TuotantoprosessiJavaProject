package model.statistics;

import controller.SimulationController;
import model.entity.Part;
import model.simulation.ProcessEngine;
import model.simulation.ProcessingPoint;
import model.simulation.SimulationClock;

import java.util.ArrayList;
import java.util.List;

/**
 * SimulationStats collects and stores overall performance metrics of the model.simulation,
 * including total parts produced, scrap count, average cycle time,
 * queue lengths, and overall system utilization for reporting and analysis.
 */

// TODO: fix SimulationStats.java with correct functionality
public class SimulationStats {

    private final ProcessEngine engine;

    public SimulationStats(ProcessEngine engine) {
        this.engine = engine;
    }

    // Total number of parts produced based on the model.simulation data
    public int getPartsCount() {
        return engine.getAllParts();
    }

    // Number of scrapped parts
    public int getScrapCount() {
        return engine.getScrapSize();
    }

    // Calculate the average total time based on the model.simulation data
    public double getAvgTotalTime() {
        List<Part> allParts = new ArrayList<>();
        allParts.addAll(engine.getAcceptedParts());
        allParts.addAll(engine.getScrappedParts());

        if (allParts.isEmpty()) {
            return 0.0;
        }

        double sum = 0.0;
        for (Part p : allParts) {
            sum += (p.getFinishTime() - p.getStartTime());
        }

        return sum / allParts.size();
    }

    // Calculate efficiency based on the model.simulation data
    public double getEfficiency() {
        List<Part> all = new ArrayList<>();
        all.addAll(engine.getAcceptedParts());
        all.addAll(engine.getScrappedParts());

        if (all.isEmpty()) return 0;

        double idealSum = 0;
        double actualSum = 0;

        for (Part p : all) {
            idealSum += engine.getIdealFlowTime(p);
            actualSum += (p.getFinishTime() - p.getStartTime());
        }

        return idealSum / actualSum;  // 1.0 = 100%
    }


    // In a real implementation, this would return a JSON string representing the station statistics based on the model.simulation data
    public String getStationStatsJson() {
        List<ProcessingPoint> points = engine.getAllProcessingPoints();

        StringBuilder sb = new StringBuilder();
        sb.append("{");

        double totalSimTime = SimulationClock.getInstance().getTime();

        int index = 0;
        for (ProcessingPoint point : points) {

            String name = point.getMachine().getName();
            double utilization = point.getTotalActualTime() / totalSimTime;
            double efficiency = point.getTotalActualTime() == 0 ? 0 :
                    point.getTotalIdealTime() / point.getTotalActualTime();
            int count = point.getProcessedParts();

            sb.append("\"").append(name).append("\": {")
                    .append("\"utilization\": ").append(utilization).append(", ")
                    .append("\"efficiency\": ").append(efficiency).append(", ")
                    .append("\"processedParts\": ").append(count)
                    .append("}");

            if (index < points.size() - 1) {
                sb.append(", ");
            }
            index++;
        }

        sb.append("}");
        return sb.toString();
    }

    public ProcessEngine getEngine() {
        return engine;
    }

}