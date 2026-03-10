package model.dao;

import model.entity.Part;
import java.sql.*;
import model.datasource.DatabaseConnection;
import java.util.*;

/**
 * Data Access Object (DAO) for managing Part entities.
 * Provides database operations for retrieving part information from the details table.
 */
public class PartDao {

    /**
     * Retrieves all parts from the database.
     *
     * @return a list of all Part objects from the details table
     */
    public List<Part> getAllParts() {
        Connection conn = DatabaseConnection.getConnection();
        String sql = "SELECT name, length_mm, diameter_main_mm, num_journals, diff_coef, num_holes, hardness_hrc FROM details";
        List<Part> parts = new ArrayList<>();

        try {
            Statement s = conn.createStatement();
            ResultSet rs = s.executeQuery(sql);

            while (rs.next()) {
                String name = rs.getString(1);
                int length = rs.getInt(2);
                int diameter = rs.getInt(3);
                int journals = rs.getInt(4);
                double diff = rs.getDouble(5);
                int holes = rs.getInt(6);
                int hardness = rs.getInt(7);

                Part p = new Part(name, length, diameter, journals, diff, holes, hardness);
                parts.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return parts;
    }


    /**
     * Retrieves a specific part by its ID from the database.
     *
     * @param id the unique identifier of the part to retrieve
     * @return the Part object if found, null if not found or if multiple entries exist
     */
    public Part getPart(int id) {
        Connection conn = DatabaseConnection.getConnection();
        String sql = "SELECT name, length_mm, diameter_main_mm, num_journals, diff_coef, num_holes, hardness_hrc FROM details WHERE id=?";

        String name = null;
        int length = 0;
        int diameter = 0;
        int journals = 0;
        double diff = 0.0;
        int holes = 0;
        int hardness = 0;
        int count = 0;

        try {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                count++;
                name = rs.getString(1);
                length = rs.getInt(2);
                diameter = rs.getInt(3);
                journals = rs.getInt(4);
                diff = rs.getDouble(5);
                holes = rs.getInt(6);
                hardness = rs.getInt(7);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        if (count==1) {
            return new Part(name, length, diameter, journals, diff, holes, hardness);
        }
        else {
            return null;
        }
    }
}