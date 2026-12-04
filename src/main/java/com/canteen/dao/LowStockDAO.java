
package com.canteen.dao;

import com.canteen.database.DBConnection;

import javax.swing.table.DefaultTableModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LowStockDAO {

    public DefaultTableModel getLowStockItems() {

        String[] columns = {
            "Food ID",
            "Food Name",
            "Category",
            "Stock Quantity",
            "Alert"
        };

        DefaultTableModel model =
            new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

        String sql =
            "SELECT food_id, food_name, category, stock_quantity " +
            "FROM food_items " +
            "WHERE stock_quantity <= 5 " +
            "ORDER BY stock_quantity ASC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                int stock = rs.getInt("stock_quantity");

                String alert = stock == 0
                    ? "OUT OF STOCK"
                    : "LOW STOCK";

                model.addRow(new Object[]{
                    rs.getInt("food_id"),
                    rs.getString("food_name"),
                    rs.getString("category"),
                    stock,
                    alert
                });
            }

        } catch (Exception e) {
            System.out.println(
                "Low stock error: " + e.getMessage()
            );
        }

        return model;
    }
}
