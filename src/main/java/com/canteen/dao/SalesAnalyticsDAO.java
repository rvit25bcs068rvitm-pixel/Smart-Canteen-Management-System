
package com.canteen.dao;

import com.canteen.database.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public class SalesAnalyticsDAO {

    public static class SalesSummary {

        private int totalOrders;
        private double totalRevenue;
        private double todayRevenue;

        public SalesSummary(
                int totalOrders,
                double totalRevenue,
                double todayRevenue) {

            this.totalOrders = totalOrders;
            this.totalRevenue = totalRevenue;
            this.todayRevenue = todayRevenue;
        }

        public int getTotalOrders() {
            return totalOrders;
        }

        public double getTotalRevenue() {
            return totalRevenue;
        }

        public double getTodayRevenue() {
            return todayRevenue;
        }
    }

    public SalesSummary getSummary() {

        String sql =
                "SELECT COUNT(*) AS total_orders, " +
                "COALESCE(SUM(total_amount), 0) AS revenue, " +
                "COALESCE(SUM(CASE WHEN DATE(order_date) = CURDATE() " +
                "THEN total_amount ELSE 0 END), 0) AS today_revenue " +
                "FROM orders";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return new SalesSummary(
                        rs.getInt("total_orders"),
                        rs.getDouble("revenue"),
                        rs.getDouble("today_revenue")
                );
            }

        } catch (Exception e) {
            System.out.println(
                    "Sales summary error: " + e.getMessage()
            );
        }

        return new SalesSummary(0, 0, 0);
    }

    public Map<LocalDate, Double> getLastSevenDaysSales() {

        Map<LocalDate, Double> sales = new LinkedHashMap<>();

        // Add the last seven dates with zero sales initially
        LocalDate today = LocalDate.now();

        for (int i = 6; i >= 0; i--) {
            sales.put(today.minusDays(i), 0.0);
        }

        String sql =
                "SELECT DATE(order_date) AS sale_date, " +
                "SUM(total_amount) AS daily_sales " +
                "FROM orders " +
                "WHERE order_date >= DATE_SUB(CURDATE(), INTERVAL 6 DAY) " +
                "AND order_date < DATE_ADD(CURDATE(), INTERVAL 1 DAY) " +
                "GROUP BY DATE(order_date) " +
                "ORDER BY sale_date";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                LocalDate date = rs.getDate("sale_date").toLocalDate();

                double amount = rs.getDouble("daily_sales");

                if (sales.containsKey(date)) {
                    sales.put(date, amount);
                }
            }

        } catch (Exception e) {
            System.out.println(
                    "Daily sales error: " + e.getMessage()
            );
        }

        return sales;
    }
}
