
package com.canteen.dao;

import com.canteen.database.DBConnection;

import javax.swing.table.DefaultTableModel;
import java.sql.*;

public class AdminFeedbackDAO {

    public DefaultTableModel getAllFeedback() {

        DefaultTableModel model = new DefaultTableModel(
            new String[]{
                "Feedback ID", "Customer", "Food Item",
                "Rating", "Comment", "Date"
            },
            0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        String sql =
            "SELECT ff.feedback_id, u.name, f.food_name, " +
            "ff.rating, ff.comment, ff.feedback_date " +
            "FROM food_feedback ff " +
            "JOIN users u ON ff.user_id = u.user_id " +
            "JOIN food_items f ON ff.food_id = f.food_id " +
            "ORDER BY ff.feedback_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("feedback_id"),
                    rs.getString("name"),
                    rs.getString("food_name"),
                    rs.getInt("rating") + "/5",
                    rs.getString("comment"),
                    rs.getTimestamp("feedback_date")
                });
            }

        } catch (Exception e) {
            System.out.println("Admin feedback error: " + e.getMessage());
        }

        return model;
    }

    public DefaultTableModel getFoodRatings() {

        DefaultTableModel model = new DefaultTableModel(
            new String[]{
                "Food Item", "Average Rating", "Total Reviews"
            },
            0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        String sql =
            "SELECT f.food_name, ROUND(AVG(ff.rating), 2) AS average_rating, " +
            "COUNT(ff.feedback_id) AS total_reviews " +
            "FROM food_items f " +
            "LEFT JOIN food_feedback ff ON f.food_id = ff.food_id " +
            "GROUP BY f.food_id, f.food_name " +
            "ORDER BY average_rating DESC, total_reviews DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Object average = rs.getObject("average_rating");

                model.addRow(new Object[]{
                    rs.getString("food_name"),
                    average == null ? "No ratings" : average + "/5",
                    rs.getInt("total_reviews")
                });
            }

        } catch (Exception e) {
            System.out.println("Food ratings error: " + e.getMessage());
        }

        return model;
    }
}
