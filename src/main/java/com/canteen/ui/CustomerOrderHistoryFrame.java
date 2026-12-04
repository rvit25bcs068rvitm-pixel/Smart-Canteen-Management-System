
package com.canteen.ui;

import com.canteen.model.User;
import com.canteen.dao.OrderPaymentHistoryDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class CustomerOrderHistoryFrame extends JFrame {

    private final User user;
    private final JTable historyTable;
    private final DefaultTableModel model;

    public CustomerOrderHistoryFrame(User user) {

        this.user = user;

        setTitle("Smart Canteen - My Order History");
        setSize(1150, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(UITheme.BACKGROUND);

        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel heading = new JLabel(
            "MY ORDER & PAYMENT HISTORY",
            SwingConstants.CENTER
        );

        heading.setFont(UITheme.HEADING_FONT);
        heading.setForeground(UITheme.TEXT);

        String[] columns = {
            "Order ID",
            "Order Date",
            "Amount (Rs.)",
            "Order Status",
            "Payment Method",
            "Payment Status",
            "Transaction Ref",
            "Payment Date"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        historyTable = new JTable(model);
        historyTable.setFont(UITheme.NORMAL_FONT);
        historyTable.setRowHeight(28);
        historyTable.getTableHeader().setFont(UITheme.BOLD_FONT);

        JScrollPane scrollPane = new JScrollPane(historyTable);

        JButton refreshButton = new JButton("Refresh");
        JButton closeButton = new JButton("Close");

        UITheme.styleButton(refreshButton);
        UITheme.styleButton(closeButton);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(UITheme.BACKGROUND);

        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        refreshButton.addActionListener(e -> loadHistory());

        closeButton.addActionListener(e -> dispose());

        mainPanel.add(heading, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        loadHistory();

        setVisible(true);
    }

    private void loadHistory() {

        model.setRowCount(0);

        ArrayList<Object[]> history =
            new OrderPaymentHistoryDAO()
                .getCustomerHistory(user.getUserId());

        for (Object[] row : history) {
            model.addRow(row);
        }

        if (history.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "No previous orders found."
            );
        }
    }
}
