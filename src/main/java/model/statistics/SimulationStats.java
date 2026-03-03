package model.statistics;
/**
 * SimulationStats collects and stores overall performance metrics of the model.simulation,
 * including total parts produced, scrap count, average cycle time,
 * queue lengths, and overall system utilization for reporting and analysis.
 */

// TODO: fix SimulationStats.java with correct functionality
public class SimulationStats {
    // In a real implementation, this would return the total number of parts produced based on the model.simulation data
    public int getPartsCount() {
        return 100;
    }

    // In a real implementation, this would calculate the average total time based on the model.simulation data
    public double getAvgTotalTime() {
        return 10.0;
    }

    // In a real implementation, this would calculate efficiency based on the model.simulation data
    public double getEfficiency() {
        return 0.70;
    }

    // In a real implementation, this would return a JSON string representing the station statistics based on the model.simulation data
    public String getStationStatsJson() {
        return "{\"Station1\": {\"utilization\": 0.8, \"avgCycleTime\": 5.0}, \"Station2\": {\"utilization\": 0.6, \"avgCycleTime\": 7.0}}";
    }
}