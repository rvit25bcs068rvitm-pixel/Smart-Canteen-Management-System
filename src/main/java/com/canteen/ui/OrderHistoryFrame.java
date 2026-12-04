
package com.canteen.ui;

import com.canteen.dao.OrderHistoryDAO;
import com.canteen.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class OrderHistoryFrame extends JFrame {

    private User user;
    private JTable orderTable;
    private JLabel heading;

    public OrderHistoryFrame(User user) {

        this.user = user;

        setTitle("Smart Canteen - Order History");
        setSize(750, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout(10, 10));

        heading = new JLabel(
            "Order History - " + user.getName(),
            SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 22));

        add(heading, BorderLayout.NORTH);

        orderTable = new JTable();

        JScrollPane scrollPane = new JScrollPane(orderTable);

        add(scrollPane, BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh");
        JButton closeButton = new JButton("Close");

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        add(buttonPanel, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> loadOrders());

        closeButton.addActionListener(e -> dispose());

        loadOrders();

        setVisible(true);
    }

    private void loadOrders() {

        DefaultTableModel model =
            new OrderHistoryDAO().getOrderHistory(user.getUserId());

        orderTable.setModel(model);

        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(
                this,
                "No previous orders found."
            );
        }
    }
}
