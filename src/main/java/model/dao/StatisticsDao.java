package model.dao;

import model.statistics.SimulationStats;

import java.sql.Connection;
import java.sql.PreparedStatement;
import model.datasource.DatabaseConnection;
import java.sql.SQLException;

/**
 * Data Access Object (DAO) for managing simulation statistics.
 * Provides database operations for saving simulation statistics to the statistics table.
 */
public class StatisticsDao {

    /**
     * Saves the simulation statistics to the database.
     *
     * @param stats the simulation statistics object containing all statistical data to be saved
     */
    public void save(SimulationStats stats) {
        String sql = "INSERT INTO statistics (parts_count, scrap_count, avg_total_time, efficiency, equipment_stats) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, stats.getPartsCount());
            stmt.setInt(2, stats.getScrapCount());
            stmt.setDouble(3, stats.getAvgTotalTime());
            stmt.setDouble(4, stats.getEfficiency());
            stmt.setString(5, stats.getStationStatsJson());

            stmt.executeUpdate();
            System.out.println("Simulation statistics saved to database.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
