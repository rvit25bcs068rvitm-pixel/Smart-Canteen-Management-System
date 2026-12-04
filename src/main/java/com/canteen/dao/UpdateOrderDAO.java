
package com.canteen.dao;

import com.canteen.database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class UpdateOrderDAO {

    public boolean updateStatus(int orderId, String status) {

        String sql = "UPDATE orders SET order_status = ? WHERE order_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return false;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, status);
                ps.setInt(2, orderId);

                return ps.executeUpdate() > 0;
            }

        } catch (Exception e) {
            System.out.println("Status update error: " + e.getMessage());
            return false;
        }
    }
}
