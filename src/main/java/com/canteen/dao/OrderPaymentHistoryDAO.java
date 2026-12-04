
package com.canteen.dao;

import com.canteen.database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

public class OrderPaymentHistoryDAO {

    public ArrayList<Object[]> getCustomerHistory(int userId) {

        ArrayList<Object[]> history = new ArrayList<>();

        String sql =
            "SELECT o.order_id, o.order_date, o.total_amount, " +
            "o.order_status, p.payment_method, p.payment_status, " +
            "p.transaction_reference, p.payment_date " +
            "FROM orders o " +
            "LEFT JOIN payments p ON o.order_id = p.order_id " +
            "WHERE o.user_id = ? " +
            "ORDER BY o.order_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Object[] row = {
                        rs.getInt("order_id"),
                        rs.getTimestamp("order_date"),
                        rs.getDouble("total_amount"),
                        rs.getString("order_status"),
                        rs.getString("payment_method") == null
                            ? "Not Recorded"
                            : rs.getString("payment_method"),
                        rs.getString("payment_status") == null
                            ? "Not Recorded"
                            : rs.getString("payment_status"),
                        rs.getString("transaction_reference") == null
                            ? "N/A"
                            : rs.getString("transaction_reference"),
                        rs.getTimestamp("payment_date")
                    };

                    history.add(row);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return history;
    }
}
