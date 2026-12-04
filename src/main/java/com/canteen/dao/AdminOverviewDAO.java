
package com.canteen.dao;

import com.canteen.database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AdminOverviewDAO {

    public Object[] getOverview() {

        Object[] data = new Object[7];

        String sql =
            "SELECT " +
            "(SELECT COUNT(*) FROM users) AS customers, " +
            "(SELECT COUNT(*) FROM orders) AS total_orders, " +
            "(SELECT COALESCE(SUM(total_amount), 0) FROM orders) AS revenue, " +
            "(SELECT COUNT(*) FROM orders " +
            " WHERE LOWER(order_status) = 'pending') AS pending_orders, " +
            "(SELECT COUNT(*) FROM orders " +
            " WHERE LOWER(order_status) = 'completed') AS completed_orders, " +
            "(SELECT COUNT(*) FROM food_items " +
            " WHERE availability = TRUE AND stock_quantity > 0) AS available_food, " +
            "(SELECT COUNT(*) FROM food_items " +
            " WHERE stock_quantity <= 5) AS low_stock";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                data[0] = rs.getInt("customers");
                data[1] = rs.getInt("total_orders");
                data[2] = rs.getDouble("revenue");
                data[3] = rs.getInt("pending_orders");
                data[4] = rs.getInt("completed_orders");
                data[5] = rs.getInt("available_food");
                data[6] = rs.getInt("low_stock");
            }

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

        return data;
    }
}
