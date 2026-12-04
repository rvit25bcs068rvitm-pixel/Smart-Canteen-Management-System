
package com.canteen.ui;

import com.canteen.database.DBConnection;
import com.canteen.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class OrderTrackingFrame extends JFrame {

    private User user;

    private JTable orderTable;
    private JLabel statusLabel;
    private JLabel progressLabel;

    private Timer refreshTimer;

    // Stores the previous status of each order
    private final Map<Integer, String> previousStatuses =
            new HashMap<>();

    // Prevents repeated Ready notifications
    private final Set<Integer> readyNotified =
            new HashSet<>();

    // Avoid notifications during initial loading
    private boolean firstLoad = true;

    public OrderTrackingFrame(User user) {

        this.user = user;

        setTitle("Smart Canteen - Order Tracking");
        setSize(950, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        UITheme.applyTheme();

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(UITheme.BACKGROUND);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // HEADING
        JLabel heading = new JLabel(
                "MY ORDER TRACKING",
                SwingConstants.CENTER
        );

        heading.setFont(UITheme.HEADING_FONT);
        heading.setForeground(UITheme.TEXT);

        mainPanel.add(heading, BorderLayout.NORTH);

        // ORDER TABLE
        String[] columns = {
                "Order ID",
                "Order Date",
                "Total Amount",
                "Current Status"
        };

        DefaultTableModel model = new DefaultTableModel(
                columns, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        orderTable = new JTable(model);
        orderTable.setFont(UITheme.NORMAL_FONT);
        orderTable.setRowHeight(30);
        orderTable.setSelectionBackground(UITheme.PRIMARY);
        orderTable.setSelectionForeground(UITheme.TEXT);

        JTableHeader tableHeader = orderTable.getTableHeader();
        tableHeader.setFont(UITheme.BOLD_FONT);
        tableHeader.setBackground(UITheme.PRIMARY);
        tableHeader.setForeground(UITheme.TEXT);

        JScrollPane scrollPane = new JScrollPane(orderTable);
        scrollPane.getViewport().setBackground(UITheme.WHITE);
        scrollPane.setBorder(
                BorderFactory.createLineBorder(UITheme.BORDER)
        );

        // TRACKING PANEL
        JPanel trackingPanel = new JPanel();
        trackingPanel.setLayout(
                new BoxLayout(trackingPanel, BoxLayout.Y_AXIS)
        );

        trackingPanel.setBackground(UITheme.WHITE);
        trackingPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UITheme.BORDER),
                        new EmptyBorder(20, 20, 20, 20)
                )
        );

        JLabel trackingHeading = new JLabel(
                "ORDER STATUS AND PROGRESS"
        );

        trackingHeading.setFont(UITheme.BOLD_FONT);
        trackingHeading.setForeground(UITheme.TEXT);
        trackingHeading.setAlignmentX(Component.CENTER_ALIGNMENT);

        statusLabel = new JLabel(
                "Select an order to view its status."
        );

        statusLabel.setFont(UITheme.BOLD_FONT);
        statusLabel.setForeground(UITheme.TEXT);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        progressLabel = new JLabel(
                "Pending  →  Preparing  →  Ready  →  Completed"
        );

        progressLabel.setFont(UITheme.NORMAL_FONT);
        progressLabel.setForeground(UITheme.TEXT);
        progressLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        trackingPanel.add(trackingHeading);
        trackingPanel.add(Box.createVerticalStrut(15));
        trackingPanel.add(statusLabel);
        trackingPanel.add(Box.createVerticalStrut(15));
        trackingPanel.add(progressLabel);

        // CENTER PANEL
        JPanel centerPanel = new JPanel(new BorderLayout(10, 15));
        centerPanel.setBackground(UITheme.BACKGROUND);

        centerPanel.add(scrollPane, BorderLayout.CENTER);
        centerPanel.add(trackingPanel, BorderLayout.SOUTH);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // BUTTONS
        JButton trackButton = createButton("Track Selected Order");
        JButton refreshButton = createButton("Refresh Orders");
        JButton backButton = createButton("Back to Menu");
        JButton closeButton = createButton("Close");

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 10)
        );

        buttonPanel.setBackground(UITheme.BACKGROUND);

        buttonPanel.add(trackButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(backButton); 
        buttonPanel.add(closeButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // BUTTON ACTIONS
        trackButton.addActionListener(e -> trackSelectedOrder());

        refreshButton.addActionListener(e -> loadOrders());

        closeButton.addActionListener(e -> dispose());
        backButton.addActionListener(e -> {
    if (refreshTimer != null) {
        refreshTimer.stop();
    }

    dispose();
    new MenuFrame(user);
});
        // TABLE SELECTION
        orderTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                trackSelectedOrder();
            }
        });

        // INITIAL LOAD
        loadOrders();

        // AUTOMATIC REFRESH EVERY 5 SECONDS
        refreshTimer = new Timer(5000, e -> loadOrders());
        refreshTimer.start();

        // STOP TIMER WHEN WINDOW CLOSES
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (refreshTimer != null) {
                    refreshTimer.stop();
                }
            }
        });

        setVisible(true);
    }

    // CREATE STYLED BUTTON
    private JButton createButton(String text) {

        JButton button = new JButton(text);

        UITheme.styleButton(button);

        return button;
    }

    // LOAD CUSTOMER ORDERS AND CHECK NOTIFICATIONS
    private void loadOrders() {

        int selectedOrderId = -1;

        int selectedRow = orderTable.getSelectedRow();

        if (selectedRow >= 0) {
            selectedOrderId = Integer.parseInt(
                    orderTable.getValueAt(selectedRow, 0).toString()
            );
        }

        DefaultTableModel model = new DefaultTableModel(
                new String[]{
                        "Order ID",
                        "Order Date",
                        "Total Amount",
                        "Current Status"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        String sql = "SELECT order_id, order_date, total_amount, "
                + "order_status FROM orders "
                + "WHERE user_id = ? ORDER BY order_date DESC";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                statusLabel.setText("Database connection failed.");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, user.getUserId());

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        int orderId = rs.getInt("order_id");

                        String currentStatus =
                                rs.getString("order_status");

                        String oldStatus =
                                previousStatuses.get(orderId);

                        // CHECK IF ORDER HAS JUST BECOME READY
                        if (!firstLoad
                                && "Ready".equalsIgnoreCase(currentStatus)
                                && !"Ready".equalsIgnoreCase(oldStatus)
                                && !readyNotified.contains(orderId)) {

                            readyNotified.add(orderId);

                            showReadyNotification(orderId);
                        }

                        // SAVE LATEST STATUS
                        previousStatuses.put(
                                orderId, currentStatus
                        );

                        model.addRow(new Object[]{
                                orderId,
                                rs.getTimestamp("order_date"),
                                String.format(
                                        "Rs. %.2f",
                                        rs.getDouble("total_amount")
                                ),
                                currentStatus
                        });
                    }
                }
            }

            firstLoad = false;

            orderTable.setModel(model);

            // RESTORE PREVIOUS SELECTION
            if (selectedOrderId != -1) {

                for (int i = 0; i < model.getRowCount(); i++) {

                    int currentId = Integer.parseInt(
                            model.getValueAt(i, 0).toString()
                    );

                    if (currentId == selectedOrderId) {

                        orderTable.setRowSelectionInterval(i, i);
                        trackSelectedOrder();
                        return;
                    }
                }
            }

            // HANDLE EMPTY ORDER LIST
            if (model.getRowCount() == 0) {

                statusLabel.setText(
                        "You have not placed any orders yet."
                );

                progressLabel.setText("");
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error loading orders: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // DISPLAY READY NOTIFICATION
    private void showReadyNotification(int orderId) {

        Toolkit.getDefaultToolkit().beep();

        JOptionPane.showMessageDialog(
                this,
                "Good news!\n\n"
                        + "Your Order #" + orderId
                        + " is READY!\n\n"
                        + "Please collect your order.",
                "Order Ready Notification",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // TRACK SELECTED ORDER
    private void trackSelectedOrder() {

        int selectedRow = orderTable.getSelectedRow();

        if (selectedRow == -1) {
            return;
        }

        int orderId = Integer.parseInt(
                orderTable.getValueAt(selectedRow, 0).toString()
        );

        String status = orderTable.getValueAt(
                selectedRow, 3
        ).toString();

        displayProgress(status);
    }

    // DISPLAY ORDER PROGRESS
    private void displayProgress(String status) {

        if (status == null) {
            statusLabel.setText("Order status unavailable.");
            progressLabel.setText("");
            return;
        }

        statusLabel.setText(
                "Current Order Status: " + status
        );

        String[] stages = {
                "Pending",
                "Preparing",
                "Ready",
                "Completed"
        };

        int currentStage = -1;

        for (int i = 0; i < stages.length; i++) {

            if (stages[i].equalsIgnoreCase(status)) {
                currentStage = i;
                break;
            }
        }

        StringBuilder progress = new StringBuilder("<html>");

        for (int i = 0; i < stages.length; i++) {

            if (i <= currentStage) {

                progress.append(
                        "<font color='green'><b>"
                                + stages[i]
                                + "</b></font>"
                );

            } else {

                progress.append(
                        "<font color='gray'>"
                                + stages[i]
                                + "</font>"
                );
            }

            if (i < stages.length - 1) {
                progress.append(" &nbsp; → &nbsp; ");
            }
        }

        progress.append("</html>");

        progressLabel.setText(progress.toString());
    }
}
