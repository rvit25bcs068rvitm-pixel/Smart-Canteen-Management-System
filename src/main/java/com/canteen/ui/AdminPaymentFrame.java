
package com.canteen.ui;

import com.canteen.dao.PaymentDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AdminPaymentFrame extends JFrame {

    private JTable paymentTable;
    private PaymentDAO paymentDAO;

    public AdminPaymentFrame() {

        paymentDAO = new PaymentDAO();

        setTitle("Smart Canteen - Payment Management");
        setSize(1000, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(UITheme.BACKGROUND);
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel heading = new JLabel(
            "PAYMENT MANAGEMENT",
            SwingConstants.CENTER
        );

        heading.setFont(UITheme.HEADING_FONT);
        heading.setForeground(UITheme.TEXT);

        paymentTable = new JTable();
        paymentTable.setFont(UITheme.NORMAL_FONT);
        paymentTable.setRowHeight(28);
        paymentTable.getTableHeader().setFont(UITheme.BOLD_FONT);

        JScrollPane scrollPane = new JScrollPane(paymentTable);

        JButton refreshButton = new JButton("Refresh Payments");
        JButton closeButton = new JButton("Close");

        UITheme.styleButton(refreshButton);
        UITheme.styleButton(closeButton);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(UITheme.BACKGROUND);

        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        mainPanel.add(heading, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        refreshButton.addActionListener(e -> loadPayments());
        closeButton.addActionListener(e -> dispose());

        loadPayments();

        setVisible(true);
    }

    private void loadPayments() {
        DefaultTableModel model = paymentDAO.getAllPayments();
        paymentTable.setModel(model);
    }
}
