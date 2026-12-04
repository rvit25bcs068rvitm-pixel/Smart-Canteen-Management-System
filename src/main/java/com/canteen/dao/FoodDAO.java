
package com.canteen.dao;

import com.canteen.database.DBConnection;
import com.canteen.model.Food;
import java.sql.*;
import java.util.ArrayList;

public class FoodDAO {

    public ArrayList<Food> getAllFoodItems() {

        ArrayList<Food> foods = new ArrayList<>();

        String sql = "SELECT * FROM food_items";

        Connection con = DBConnection.getConnection();

        if (con == null) {
            return foods;
        }

        try (con;
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                foods.add(new Food(
                    rs.getInt("food_id"),
                    rs.getString("food_name"),
                    rs.getString("category"),
                    rs.getDouble("price"),
                    rs.getBoolean("availability")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return foods;
    }
}

