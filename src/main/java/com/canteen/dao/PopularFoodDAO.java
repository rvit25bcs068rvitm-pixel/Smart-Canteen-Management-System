
package com.canteen.dao;

import com.canteen.database.DBConnection;
import javax.swing.table.DefaultTableModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class PopularFoodDAO {

    public DefaultTableModel getPopularFood() {

        DefaultTableModel model = new DefaultTableModel(
            new String[]{"Food ID", "Food Name", "Total Quantity", "Total Sales"}, 0
        );

        String sql =
            "SELECT f.food_id, f.food_name, " +
            "SUM(od.quantity) AS total_quantity, " +
            "SUM(od.quantity * od.item_price) AS total_sales " +
            "FROM order_details od " +
            "JOIN food_items f ON od.food_id = f.food_id " +
            "JOIN orders o ON od.order_id = o.order_id " +
            "GROUP BY f.food_id, f.food_name " +
            "ORDER BY total_quantity DESC";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return model;

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    model.addRow(new Object[]{
                        rs.getInt("food_id"),
                        rs.getString("food_name"),
                        rs.getInt("total_quantity"),
                        rs.getDouble("total_sales")
                    });
                }
            }

        } catch (Exception e) {
            System.out.println("Popular food error: " + e.getMessage());
        }

        return model;
    }
}
