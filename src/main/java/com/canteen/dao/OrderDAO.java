
package com.canteen.dao;

import com.canteen.database.DBConnection;
import com.canteen.model.CartItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;

public class OrderDAO {

    public int placeOrder(int userId,
                          ArrayList<CartItem> cart,
                          double totalAmount) {

        String orderSQL =
            "INSERT INTO orders " +
            "(user_id, order_date, total_amount, order_status) " +
            "VALUES (?, NOW(), ?, ?)";

        // Update availability BEFORE changing stock_quantity.
        String stockSQL =
            "UPDATE food_items SET " +
            "availability = CASE " +
            "WHEN stock_quantity <= ? THEN FALSE " +
            "ELSE TRUE END, " +
            "stock_quantity = stock_quantity - ? " +
            "WHERE food_id = ? " +
            "AND availability = TRUE " +
            "AND stock_quantity >= ?";

        String detailsSQL =
            "INSERT INTO order_details " +
            "(order_id, food_id, quantity, item_price) " +
            "VALUES (?, ?, ?, ?)";

        Connection con = null;

        try {

            if (userId <= 0 || cart == null || cart.isEmpty()
                    || !Double.isFinite(totalAmount)
                    || totalAmount <= 0) {
                return -1;
            }

            // Validate the total using the cart's item prices.
            BigDecimal calculatedTotal = BigDecimal.ZERO;

            for (CartItem item : cart) {

                if (item == null ||
                    item.getFood() == null ||
                    item.getQuantity() <= 0 ||
                    item.getFood().getFoodId() <= 0 ||
                    !Double.isFinite(item.getFood().getPrice()) ||
                    item.getFood().getPrice() < 0) {

                    throw new Exception("Invalid cart item");
                }

                BigDecimal price =
                    BigDecimal.valueOf(item.getFood().getPrice());

                BigDecimal subtotal =
                    price.multiply(
                        BigDecimal.valueOf(item.getQuantity())
                    );

                calculatedTotal = calculatedTotal.add(subtotal);
            }

            calculatedTotal = calculatedTotal.setScale(
                2, RoundingMode.HALF_UP
            );

            BigDecimal submittedTotal =
                BigDecimal.valueOf(totalAmount)
                    .setScale(2, RoundingMode.HALF_UP);

            if (calculatedTotal.compareTo(submittedTotal) != 0) {
                throw new Exception("Order total does not match cart total");
            }

            con = DBConnection.getConnection();

            if (con == null) {
                return -1;
            }

            con.setAutoCommit(false);

            int orderId;

            // Step 1: Create order.
            try (PreparedStatement ps = con.prepareStatement(
                    orderSQL, Statement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, userId);
                ps.setBigDecimal(2, calculatedTotal);
                ps.setString(3, "Pending");

                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {

                    if (rs.next()) {
                        orderId = rs.getInt(1);
                    } else {
                        throw new Exception("Order ID not generated");
                    }
                }
            }

            // Step 2: Deduct stock and insert order details.
            try (PreparedStatement stockPS =
                        con.prepareStatement(stockSQL);
                 PreparedStatement detailsPS =
                        con.prepareStatement(detailsSQL)) {

                for (CartItem item : cart) {

                    int foodId = item.getFood().getFoodId();
                    int quantity = item.getQuantity();

                    stockPS.setInt(1, quantity);
                    stockPS.setInt(2, quantity);
                    stockPS.setInt(3, foodId);
                    stockPS.setInt(4, quantity);

                    int updatedRows = stockPS.executeUpdate();

                    if (updatedRows == 0) {
                        throw new Exception(
                            "Insufficient stock or unavailable food: " +
                            item.getFood().getFoodName()
                        );
                    }

                    detailsPS.setInt(1, orderId);
                    detailsPS.setInt(2, foodId);
                    detailsPS.setInt(3, quantity);
                    detailsPS.setBigDecimal(
                        4,
                        BigDecimal.valueOf(item.getFood().getPrice())
                    );

                    detailsPS.executeUpdate();
                }
            }

            // Step 3: Commit order and stock changes together.
            con.commit();

            System.out.println("Order placed successfully!");
            System.out.println("Stock deducted successfully!");

            return orderId;

        } catch (Exception e) {

            System.out.println("Order failed: " + e.getMessage());

            if (con != null) {
                try {
                    con.rollback();
                    System.out.println("Transaction rolled back.");
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }

            return -1;

        } finally {

            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
