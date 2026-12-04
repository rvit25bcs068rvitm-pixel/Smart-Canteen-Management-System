
package com.canteen.dao;

import com.canteen.database.DBConnection;

import javax.swing.table.DefaultTableModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class OrderHistoryDAO {

    public DefaultTableModel getOrderHistory(int userId) {

        DefaultTableModel model = new DefaultTableModel(
            new String[]{
                "Order ID",
                "Order Date",
                "Total Amount",
                "Status"
            }, 0
        );

        String sql =
            "SELECT order_id, order_date, total_amount, order_status " +
            "FROM orders WHERE user_id = ? ORDER BY order_date DESC";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return model;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, userId);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        model.addRow(new Object[]{
                            rs.getInt("order_id"),
                            rs.getTimestamp("order_date"),
                            rs.getDouble("total_amount"),
                            rs.getString("order_status")
                        });
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Order history error: " + e.getMessage());
        }

        return model;
    }
}
