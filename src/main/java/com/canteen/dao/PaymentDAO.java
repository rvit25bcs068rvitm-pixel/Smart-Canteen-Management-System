
package com.canteen.dao;

import com.canteen.database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.math.BigDecimal;

import javax.swing.table.DefaultTableModel;

public class PaymentDAO {

    public boolean savePayment(
            int orderId,
            String method,
            double amount,
            String status,
            String reference) {

        if (orderId <= 0 ||
            !Double.isFinite(amount) ||
            amount <= 0 ||
            method == null ||
            status == null) {

            System.out.println("Invalid payment details.");
            return false;
        }

        boolean validCOD =
            method.equals("Cash on Delivery") &&
            status.equals("Pending");

        boolean validSimulation =
            (method.equals("UPI Simulation") ||
             method.equals("Card Simulation")) &&
            status.equals("Success") &&
            reference != null &&
            !reference.trim().isEmpty();

        if (!validCOD && !validSimulation) {
            System.out.println("Invalid payment method or status.");
            return false;
        }

        String sql =
            "INSERT INTO payments " +
            "(order_id, payment_method, payment_amount, " +
            "payment_status, transaction_reference) " +
            "SELECT ?, ?, ?, ?, ? " +
            "FROM orders " +
            "WHERE order_id = ? " +
            "AND ABS(total_amount - ?) < 0.01";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            ps.setString(2, method);
            ps.setBigDecimal(3, BigDecimal.valueOf(amount));
            ps.setString(4, status);
            ps.setString(5, reference);
            ps.setInt(6, orderId);
            ps.setBigDecimal(7, BigDecimal.valueOf(amount));

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Payment saved successfully.");
                return true;
            }

            System.out.println(
                "Payment not saved. Check order, amount or duplicate record."
            );

            return false;

        } catch (Exception e) {

            System.out.println(
                "Payment save error: " + e.getMessage()
            );

            return false;
        }
    }

    public boolean updatePaymentStatus(int orderId, String status) {

        if (orderId <= 0 ||
            status == null ||
            !(status.equals("Success") ||
              status.equals("Failed") ||
              status.equals("Cancelled"))) {

            return false;
        }

        String sql =
            "UPDATE payments " +
            "SET payment_status = ? " +
            "WHERE order_id = ? " +
            "AND payment_status = 'Pending'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, orderId);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {

            System.out.println(
                "Payment update error: " + e.getMessage()
            );

            return false;
        }
    }

    public DefaultTableModel getAllPayments() {

        DefaultTableModel model =
            new DefaultTableModel(
                new String[]{
                    "Payment ID",
                    "Order ID",
                    "Method",
                    "Amount",
                    "Status",
                    "Reference",
                    "Date"
                }, 0
            ) {
                @Override
                public boolean isCellEditable(
                        int row, int column) {
                    return false;
                }
            };

        String sql =
            "SELECT * FROM payments " +
            "ORDER BY payment_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getInt("payment_id"),
                    rs.getInt("order_id"),
                    rs.getString("payment_method"),
                    rs.getDouble("payment_amount"),
                    rs.getString("payment_status"),
                    rs.getString("transaction_reference"),
                    rs.getTimestamp("payment_date")
                });
            }

        } catch (Exception e) {

            System.out.println(
                "Payment history error: " + e.getMessage()
            );
        }

        return model;
    }
}
