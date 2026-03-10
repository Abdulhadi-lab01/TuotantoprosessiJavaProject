package model.dao;

import model.entity.Machine;
import java.sql.*;
import model.datasource.DatabaseConnection;
import java.util.*;

/**
 * Data Access Object (DAO) for managing Machine entities.
 * Provides database operations for retrieving machine information from the equipment table.
 */
public class MachineDao {

    /**
     * Retrieves all machines from the database.
     *
     * @return a list of all Machine objects from the equipment table
     */
    public List<Machine> getAllMachines() {
        Connection conn = DatabaseConnection.getConnection();
        String sql = "SELECT name, type, cutting_speed, feed, depth_of_cut, power_of_cut, efficiency FROM equipment";
        List<Machine> machines = new ArrayList<>();

        try {
            Statement s = conn.createStatement();
            ResultSet rs = s.executeQuery(sql);

            while (rs.next()) {
                String name = rs.getString(1);
                String type = rs.getString(2);
                double speed = rs.getDouble(3);
                double feed = rs.getDouble(4);
                double depth = rs.getDouble(5);
                double power = rs.getDouble(6);
                double efficiency = rs.getDouble(7);

                Machine m = new Machine(name, type, speed, feed, depth, power, efficiency);
                machines.add(m);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return machines;
    }


    /**
     * Retrieves a specific machine by its ID from the database.
     *
     * @param id the unique identifier of the machine to retrieve
     * @return the Machine object if found, null if not found or if multiple entries exist
     */
    public Machine getMachine(int id) {
        Connection conn = DatabaseConnection.getConnection();
        String sql = "SELECT name, type, cutting_speed, feed, depth_of_cut, power_of_cut, efficiency FROM equipment WHERE id=?";

        String name = null;
        String type = null;
        double speed = 0.0;
        double feed = 0.0;
        double depth = 0.0;
        double power = 0.0;
        double efficiency = 0.0;
        int count = 0;

        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                count++;
                name = rs.getString(1);
                type = rs.getString(2);
                speed = rs.getDouble(3);
                feed = rs.getDouble(4);
                depth = rs.getDouble(5);
                power = rs.getDouble(6);
                efficiency = rs.getDouble(7);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        if (count==1) {
            return new Machine(name, type, speed, feed, depth, power, efficiency);
        }
        else {
            return null;
        }
    }
}