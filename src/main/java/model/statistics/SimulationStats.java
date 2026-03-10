package model.statistics;

import model.entity.Part;
import model.simulation.ProcessEngine;
import model.simulation.ProcessingPoint;
import model.simulation.SimulationClock;

import java.util.ArrayList;
import java.util.List;

/**
 * Collects and stores overall performance metrics of the simulation.
 * Provides comprehensive statistics including:
 * - Total parts produced and scrap count
 * - Average cycle time across all parts
 * - System efficiency (ideal vs actual processing time)
 * - Individual machine utilization and efficiency
 * Used for reporting, analysis, and database storage.
 */
public class SimulationStats {

    private final ProcessEngine engine;

    /**
     * Constructs a new SimulationStats collector.
     *
     * @param engine the process engine containing simulation data
     */
    public SimulationStats(ProcessEngine engine) {
        this.engine = engine;
    }

    /**
     * Gets the total number of parts in the simulation.
     *
     * @return the total parts count
     */
    public int getPartsCount() {
        return engine.getAllParts();
    }

    /**
     * Gets the number of scrapped/rejected parts.
     *
     * @return the scrap count
     */
    public int getScrapCount() {
        return engine.getScrapSize();
    }

    /**
     * Calculates the average total time (cycle time) for all parts.
     * Includes both accepted and scrapped parts.
     * Total time is measured from part arrival to completion/rejection.
     *
     * @return the average total time, or 0.0 if no parts were processed
     */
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

    /**
     * Calculates the overall system efficiency.
     * Efficiency is the ratio of ideal processing time to actual processing time.
     * A value of 1.0 (100%) means the system performed at ideal speed.
     * Lower values indicate time lost to queuing, setup, or other delays.
     *
     * @return the efficiency ratio (0.0 to 1.0+), or 0 if no parts were processed
     */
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


    /**
     * Generates a JSON string representing detailed statistics for each processing station.
     * For each machine, includes:
     * - utilization: proportion of total simulation time the machine was busy
     * - efficiency: ratio of ideal to actual processing time for this machine
     * - processedParts: number of parts processed by this machine
     *
     * @return JSON string with station statistics
     */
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

    /**
     * Gets the process engine associated with these statistics.
     *
     * @return the process engine
     */
    public ProcessEngine getEngine() {
        return engine;
    }

}