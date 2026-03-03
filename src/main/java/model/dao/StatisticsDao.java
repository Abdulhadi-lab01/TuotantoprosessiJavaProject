package model.dao;

import controller.statistics.SimulationStats;

import java.sql.Connection;
import java.sql.PreparedStatement;
import model.datasource.DatabaseConnection;
import java.sql.SQLException;

public class StatisticsDao {

    // Saves the simulation statistics to the database
    public void save(SimulationStats stats) {
        String sql = "INSERT INTO statistics (parts_count, avg_total_time, efficiency, equipment_stats) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, stats.getPartsCount());
            stmt.setDouble(2, stats.getAvgTotalTime());
            stmt.setDouble(3, stats.getEfficiency());
            stmt.setString(4, stats.getStationStatsJson());

            stmt.executeUpdate();
            System.out.println("Simulation statistics saved to database.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
