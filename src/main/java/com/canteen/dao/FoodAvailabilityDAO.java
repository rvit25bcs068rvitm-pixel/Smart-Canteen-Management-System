
package com.canteen.dao;

import com.canteen.database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class FoodAvailabilityDAO {

    public boolean updateAvailability(int foodId, boolean available) {

        String sql =
            "UPDATE food_items SET availability = ? WHERE food_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return false;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setBoolean(1, available);
                ps.setInt(2, foodId);

                return ps.executeUpdate() > 0;
            }

        } catch (Exception e) {
            System.out.println("Availability error: " + e.getMessage());
            return false;
        }
    }
}

