
package com.canteen.dao;

import com.canteen.database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class OrderTrackingDAO {

    public String getOrderStatus(int orderId, int userId) {

        String sql = "SELECT order_status FROM orders "
                   + "WHERE order_id = ? AND user_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return null;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, orderId);
                ps.setInt(2, userId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        return rs.getString("order_status");
                    }
                }
            }

        } catch (Exception e) {
            System.out.println(
                    "Order tracking error: " + e.getMessage()
            );
        }

        return null;
    }
}
