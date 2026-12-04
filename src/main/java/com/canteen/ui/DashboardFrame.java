
package com.canteen.ui;

import com.canteen.dao.DashboardDAO;

import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {

    private JLabel customersLabel;
    private JLabel ordersLabel;
    private JLabel salesLabel;
    private JLabel todaySalesLabel;

    private DashboardDAO dao;

    public DashboardFrame() {

        dao = new DashboardDAO();

        setTitle("Smart Canteen - Admin Dashboard");
        setSize(650, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(15, 15));

        JLabel heading = new JLabel(
            "ADMIN DASHBOARD",
            SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 25));
        add(heading, BorderLayout.NORTH);

        JPanel statsPanel = new JPanel(new GridLayout(2, 2, 15, 15));
        statsPanel.setBorder(
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        customersLabel = createCard(statsPanel, "Total Customers");
        ordersLabel = createCard(statsPanel, "Total Orders");
        salesLabel = createCard(statsPanel, "Total Sales");
        todaySalesLabel = createCard(statsPanel, "Today's Sales");

        add(statsPanel, BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh Dashboard");

        refreshButton.addActionListener(e -> loadDashboard());

        add(refreshButton, BorderLayout.SOUTH);

        loadDashboard();

        setVisible(true);
    }

    private JLabel createCard(JPanel panel, String title) {

        JPanel card = new JPanel(new GridLayout(2, 1, 5, 5));

        card.setBorder(
            BorderFactory.createLineBorder(Color.GRAY, 1)
        );

        JLabel titleLabel = new JLabel(
            title, SwingConstants.CENTER
        );

        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JLabel valueLabel = new JLabel(
            "0", SwingConstants.CENTER
        );

        valueLabel.setFont(new Font("Arial", Font.BOLD, 24));

        card.add(titleLabel);
        card.add(valueLabel);

        panel.add(card);

        return valueLabel;
    }

    private void loadDashboard() {

        customersLabel.setText(
            String.valueOf(dao.getTotalCustomers())
        );

        ordersLabel.setText(
            String.valueOf(dao.getTotalOrders())
        );

        salesLabel.setText(
            String.format("Rs. %.2f", dao.getTotalSales())
        );

        todaySalesLabel.setText(
            String.format("Rs. %.2f", dao.getTodaySales())
        );
    }
}
