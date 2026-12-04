
package com.canteen.ui;

import com.canteen.database.DBConnection;
import com.canteen.dao.UpdateOrderDAO;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;

public class AdminFrame extends JFrame {

    private JTable orderTable;

    public AdminFrame() {

        setTitle("Smart Canteen - Admin Panel");
        setSize(1250, 850);
        setMinimumSize(new Dimension(1050, 700));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(12, 12));

        getContentPane().setBackground(UITheme.BACKGROUND);

        // ================= TOP HEADING =================

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(UITheme.BACKGROUND);
        topPanel.setBorder(new EmptyBorder(20, 15, 15, 15));

        JLabel heading = new JLabel(
                "SMART CANTEEN - ADMIN PANEL",
                SwingConstants.CENTER
        );

        heading.setFont(UITheme.HEADING_FONT);
        heading.setForeground(UITheme.DARK_PINK);

        JLabel subtitle = new JLabel(
                "Manage Orders, Food Items and Reports",
                SwingConstants.CENTER
        );

        subtitle.setFont(UITheme.NORMAL_FONT);
        subtitle.setForeground(UITheme.TEXT);

        JPanel headingContent = new JPanel(
                new GridLayout(2, 1, 5, 5)
        );

        headingContent.setBackground(UITheme.BACKGROUND);
        headingContent.add(heading);
        headingContent.add(subtitle);

        topPanel.add(headingContent, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // ================= ORDER TABLE =================

        orderTable = new JTable();

        orderTable.setFont(UITheme.NORMAL_FONT);
        orderTable.setRowHeight(38);
        orderTable.setBackground(UITheme.WHITE);
        orderTable.setForeground(UITheme.TEXT);
        orderTable.setSelectionBackground(UITheme.PRIMARY);
        orderTable.setSelectionForeground(UITheme.TEXT);
        orderTable.setGridColor(UITheme.BORDER);
        orderTable.setShowGrid(true);
        orderTable.setFillsViewportHeight(true);

        orderTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JTableHeader tableHeader = orderTable.getTableHeader();

        tableHeader.setFont(UITheme.BOLD_FONT);
        tableHeader.setBackground(UITheme.LIGHT_PINK);
        tableHeader.setForeground(UITheme.TEXT);
        tableHeader.setPreferredSize(new Dimension(0, 42));

        JScrollPane tableScroll = new JScrollPane(orderTable);

        tableScroll.setBorder(
                new CompoundBorder(
                        new LineBorder(UITheme.BORDER, 2, true),
                        new EmptyBorder(5, 5, 5, 5)
                )
        );

        tableScroll.getViewport().setBackground(UITheme.WHITE);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(UITheme.BACKGROUND);
        tablePanel.setBorder(new EmptyBorder(5, 20, 12, 20));
        tablePanel.add(tableScroll, BorderLayout.CENTER);

        add(tablePanel, BorderLayout.CENTER);

        // ================= ADMIN BUTTONS =================

        JButton feedbackButton =
                createButton("Customer Feedback");

        feedbackButton.addActionListener(
                e -> new AdminFeedbackFrame()
        );

        JButton systemCheckButton =
                createButton("System Health Check");

        systemCheckButton.addActionListener(
                e -> new SystemCheckFrame()
        );

        JButton overviewButton =
                createButton("Admin Overview");

        overviewButton.addActionListener(
                e -> new AdminOverviewFrame()
        );

        JButton paymentButton =
                createButton("Payment Management");

        paymentButton.addActionListener(
                e -> new AdminPaymentFrame()
        );

        JButton lowStockButton =
                createButton("Low Stock Alerts");

        lowStockButton.addActionListener(
                e -> new LowStockFrame()
        );

        JButton inventoryButton =
                createButton("Inventory Management");

        inventoryButton.addActionListener(
                e -> new InventoryFrame()
        );

        JButton refreshButton =
                createButton("Refresh Orders");

        refreshButton.addActionListener(
                e -> loadOrders()
        );

        JButton updateButton =
                createButton("Update Order Status");

        updateButton.addActionListener(
                e -> updateOrder()
        );

        JButton foodButton =
                createButton("Manage Food Items");

        foodButton.addActionListener(
                e -> new FoodManagementFrame()
        );

        JButton availabilityButton =
                createButton("Food Availability");

        availabilityButton.addActionListener(
                e -> new FoodAvailabilityFrame()
        );

        JButton dashboardButton =
                createButton("Admin Dashboard");

        dashboardButton.addActionListener(
                e -> new DashboardFrame()
        );

        JButton popularFoodButton =
                createButton("Popular Food Report");

        popularFoodButton.addActionListener(
                e -> new PopularFoodFrame()
        );

        JButton analyticsButton =
                createButton("Sales Analytics");

        analyticsButton.addActionListener(
                e -> new SalesAnalyticsFrame()
        );

        // ================= RETURN TO MAIN SCREEN =================

        JButton returnButton =
                createButton("Return to Main Screen");

        returnButton.addActionListener(e -> {

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Do you want to logout and return to the main screen?",
                    "Admin Logout",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {

                dispose();

                MainFrame.showMainScreen();
            }
        });

        // ================= BUTTON GRID =================

        JPanel buttonPanel = new JPanel(
                new GridLayout(0, 3, 15, 15)
        );

        buttonPanel.setBackground(UITheme.LIGHT_PINK);

        buttonPanel.setBorder(
                new CompoundBorder(
                        new LineBorder(UITheme.BORDER, 2, true),
                        new EmptyBorder(18, 18, 18, 18)
                )
        );

        buttonPanel.add(feedbackButton);
        buttonPanel.add(systemCheckButton);
        buttonPanel.add(overviewButton);

        buttonPanel.add(paymentButton);
        buttonPanel.add(lowStockButton);
        buttonPanel.add(inventoryButton);

        buttonPanel.add(refreshButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(foodButton);

        buttonPanel.add(availabilityButton);
        buttonPanel.add(dashboardButton);
        buttonPanel.add(popularFoodButton);

        buttonPanel.add(analyticsButton);
        buttonPanel.add(returnButton);

        // Scrollable button section
        JScrollPane buttonScroll = new JScrollPane(buttonPanel);

        buttonScroll.setPreferredSize(new Dimension(0, 300));

        buttonScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        buttonScroll.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        buttonScroll.getVerticalScrollBar().setUnitIncrement(18);

        buttonScroll.setBorder(BorderFactory.createEmptyBorder());

        JPanel bottomPanel = new JPanel(new BorderLayout());

        bottomPanel.setBackground(UITheme.BACKGROUND);
        bottomPanel.setBorder(new EmptyBorder(0, 20, 15, 20));

        bottomPanel.add(buttonScroll, BorderLayout.CENTER);

        add(bottomPanel, BorderLayout.SOUTH);

        // ================= LOAD ORDERS =================

        loadOrders();

        setVisible(true);
    }

    // ================= CREATE LARGE BUTTON =================

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        UITheme.styleButton(button);

        button.setFont(
                new Font("Times New Roman", Font.BOLD, 17)
        );

        button.setPreferredSize(new Dimension(300, 58));
        button.setMinimumSize(new Dimension(240, 55));
        button.setFocusPainted(false);

        button.setToolTipText(text);

        return button;
    }

    // ================= LOAD ORDERS =================

    private void loadOrders() {

        DefaultTableModel model = new DefaultTableModel(
                new String[]{
                        "Order ID",
                        "Customer ID",
                        "Date",
                        "Amount",
                        "Status"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        String sql =
                "SELECT * FROM orders ORDER BY order_date DESC";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Database connection failed!"
                );

                return;
            }

            try (PreparedStatement ps =
                         con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    model.addRow(new Object[]{
                            rs.getInt("order_id"),
                            rs.getInt("user_id"),
                            rs.getTimestamp("order_date"),
                            String.format(
                                    "Rs. %.2f",
                                    rs.getDouble("total_amount")
                            ),
                            rs.getString("order_status")
                    });
                }
            }

            orderTable.setModel(model);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error loading orders: " + e.getMessage()
            );
        }
    }

    // ================= UPDATE ORDER STATUS =================

    private void updateOrder() {

        int row = orderTable.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select an order first."
            );

            return;
        }

        int orderId = Integer.parseInt(
                orderTable.getValueAt(row, 0).toString()
        );

        String[] statuses = {
                "Pending",
                "Preparing",
                "Ready",
                "Completed"
        };

        String status = (String) JOptionPane.showInputDialog(
                this,
                "Select new order status:",
                "Update Order Status",
                JOptionPane.QUESTION_MESSAGE,
                null,
                statuses,
                orderTable.getValueAt(row, 4)
        );

        if (status == null) {
            return;
        }

        boolean updated =
                new UpdateOrderDAO().updateStatus(orderId, status);

        if (updated) {

            JOptionPane.showMessageDialog(
                    this,
                    "Order status updated successfully!"
            );

            loadOrders();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to update order status."
            );
        }
    }
}
