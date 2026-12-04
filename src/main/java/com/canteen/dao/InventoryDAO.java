
package com.canteen.dao;

import com.canteen.database.DBConnection;
import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class InventoryDAO {

    public DefaultTableModel getInventory() {
        String[] columns = {
            "Food ID", "Food Name", "Category",
            "Price", "Stock Quantity", "Stock Status"
        };

        DefaultTableModel model =
                new DefaultTableModel(columns, 0) {
                    @Override
                    public boolean isCellEditable(int row, int column) {
                        return false;
                    }
                };

        String sql = """
            SELECT food_id, food_name, category, price, stock_quantity
            FROM food_items
            ORDER BY food_id
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int stock = rs.getInt("stock_quantity");

                String status;
                if (stock == 0) {
                    status = "OUT OF STOCK";
                } else if (stock <= 5) {
                    status = "LOW STOCK";
                } else {
                    status = "IN STOCK";
                }

                model.addRow(new Object[]{
                    rs.getInt("food_id"),
                    rs.getString("food_name"),
                    rs.getString("category"),
                    rs.getDouble("price"),
                    stock,
                    status
                });
            }

        } catch (Exception e) {
            System.out.println("Inventory error: " + e.getMessage());
        }

        return model;
    }

    public boolean updateStock(int foodId, int quantity) {
        if (quantity < 0) {
            return false;
        }

        String sql = """
            UPDATE food_items
            SET stock_quantity = ?
            WHERE food_id = ?
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, foodId);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            System.out.println("Stock update error: " + e.getMessage());
            return false;
        }
    }
}
