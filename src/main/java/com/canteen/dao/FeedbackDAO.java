
package com.canteen.dao;

import com.canteen.database.DBConnection;

import javax.swing.table.DefaultTableModel;
import java.sql.*;

public class FeedbackDAO {

    public DefaultTableModel getReviewableItems(int userId) {

        DefaultTableModel model = new DefaultTableModel(
            new String[]{"Order ID", "Food ID", "Food Item", "Status"},
            0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        String sql =
            "SELECT DISTINCT o.order_id, f.food_id, f.food_name, " +
            "o.order_status " +
            "FROM orders o " +
            "JOIN order_details od ON o.order_id = od.order_id " +
            "JOIN food_items f ON od.food_id = f.food_id " +
            "LEFT JOIN food_feedback ff ON " +
            "ff.order_id = o.order_id AND " +
            "ff.food_id = f.food_id AND ff.user_id = o.user_id " +
            "WHERE o.user_id = ? " +
            "AND LOWER(o.order_status) = 'completed' " +
            "AND ff.feedback_id IS NULL " +
            "ORDER BY o.order_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("order_id"),
                        rs.getInt("food_id"),
                        rs.getString("food_name"),
                        rs.getString("order_status")
                    });
                }
            }

        } catch (Exception e) {
            System.out.println("Reviewable items error: " + e.getMessage());
        }

        return model;
    }

    public boolean submitFeedback(
            int userId,
            int orderId,
            int foodId,
            int rating,
            String comment) {

        if (rating < 1 || rating > 5) {
            return false;
        }

        String sql =
            "INSERT INTO food_feedback " +
            "(user_id, order_id, food_id, rating, comment) " +
            "SELECT ?, o.order_id, od.food_id, ?, ? " +
            "FROM orders o " +
            "JOIN order_details od ON o.order_id = od.order_id " +
            "WHERE o.order_id = ? " +
            "AND o.user_id = ? " +
            "AND od.food_id = ? " +
            "AND LOWER(o.order_status) = 'completed'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, rating);
            ps.setString(3, comment);
            ps.setInt(4, orderId);
            ps.setInt(5, userId);
            ps.setInt(6, foodId);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            System.out.println("Feedback submission error: " + e.getMessage());
            return false;
        }
    }

    public DefaultTableModel getMyFeedback(int userId) {

        DefaultTableModel model = new DefaultTableModel(
            new String[]{
                "Food Item", "Rating", "Comment", "Feedback Date"
            },
            0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        String sql =
            "SELECT f.food_name, ff.rating, ff.comment, ff.feedback_date " +
            "FROM food_feedback ff " +
            "JOIN food_items f ON ff.food_id = f.food_id " +
            "WHERE ff.user_id = ? " +
            "ORDER BY ff.feedback_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getString("food_name"),
                        rs.getInt("rating") + "/5",
                        rs.getString("comment"),
                        rs.getTimestamp("feedback_date")
                    });
                }
            }

        } catch (Exception e) {
            System.out.println("My feedback error: " + e.getMessage());
        }

        return model;
    }
}
