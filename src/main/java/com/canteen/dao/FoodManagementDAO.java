
package com.canteen.dao;

import com.canteen.database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class FoodManagementDAO {

    public boolean addFood(String name, String category, double price) {

        String sql = "INSERT INTO food_items (food_name, category, price, availability) VALUES (?, ?, ?, TRUE)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return false;

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, name);
                ps.setString(2, category);
                ps.setDouble(3, price);

                return ps.executeUpdate() > 0;
            }

        } catch (Exception e) {
            System.out.println("Add food error: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteFood(int foodId) {

        String sql = "DELETE FROM food_items WHERE food_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return false;

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, foodId);
                return ps.executeUpdate() > 0;
            }

        } catch (Exception e) {
            System.out.println("Delete food error: " + e.getMessage());
            return false;
        }
    }
}
