
package com.canteen.ui;

import com.canteen.dao.PaymentDAO;
import com.canteen.model.User;
import com.canteen.model.CartItem;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.UUID;

public class PaymentFrame extends JFrame {

    private final int orderId;
    private final double amount;
    private final User user;
    private final ArrayList<CartItem> cart;
    private final PaymentDAO paymentDAO;

    private JComboBox<String> methodBox;

    public PaymentFrame(User user, int orderId,
                        ArrayList<CartItem> cart,
                        double amount) {

        this.user = user;
        this.orderId = orderId;
        this.cart = new ArrayList<>(cart);
        this.amount = amount;
        this.paymentDAO = new PaymentDAO();

        setTitle("Smart Canteen - Payment");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(
            new GridLayout(6, 1, 12, 12)
        );

        mainPanel.setBackground(UITheme.BACKGROUND);

        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(25, 35, 25, 35)
        );

        JLabel heading = new JLabel(
            "PAYMENT DETAILS",
            SwingConstants.CENTER
        );

        heading.setFont(UITheme.HEADING_FONT);
        heading.setForeground(UITheme.TEXT);

        JLabel amountLabel = new JLabel(
            "Total Amount: Rs. " +
            String.format("%.2f", amount),
            SwingConstants.CENTER
        );

        amountLabel.setFont(UITheme.BOLD_FONT);

        JLabel methodLabel = new JLabel(
            "Select Payment Method:"
        );

        methodLabel.setFont(UITheme.BOLD_FONT);

        methodBox = new JComboBox<>(new String[]{
            "Cash on Delivery",
            "UPI Simulation",
            "Card Simulation"
        });

        methodBox.setFont(UITheme.NORMAL_FONT);

        JButton payButton = new JButton("Confirm Payment");
        JButton cancelButton = new JButton("Cancel");

        UITheme.styleButton(payButton);
        UITheme.styleButton(cancelButton);

        mainPanel.add(heading);
        mainPanel.add(amountLabel);
        mainPanel.add(methodLabel);
        mainPanel.add(methodBox);
        mainPanel.add(payButton);
        mainPanel.add(cancelButton);

        add(mainPanel);

        payButton.addActionListener(e -> processPayment());

        cancelButton.addActionListener(e -> dispose());

        setVisible(true);
    }

    private void processPayment() {

        String method = (String) methodBox.getSelectedItem();

        String status;

        if ("Cash on Delivery".equals(method)) {

            status = "Pending";

        } else {

            int choice = JOptionPane.showConfirmDialog(
                this,
                "This is a simulated payment.\n" +
                "Confirm the test payment?",
                "Payment Simulation",
                JOptionPane.YES_NO_OPTION
            );

            if (choice != JOptionPane.YES_OPTION) {
                return;
            }

            status = "Success";
        }

        String reference = "Cash on Delivery".equals(method)
            ? null
            : "TEST-" + UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();

        boolean saved = paymentDAO.savePayment(
            orderId,
            method,
            amount,
            status,
            reference
        );

        if (saved) {

            JOptionPane.showMessageDialog(
                this,
                "Payment record saved successfully!\n" +
                "Order ID: " + orderId +
                "\nMethod: " + method +
                "\nStatus: " + status
            );

            dispose();

            new BillFrame(
                user,
                orderId,
                cart,
                amount,
                method,
                status,
                reference == null ? "Not Applicable" : reference
            );

        } else {

            JOptionPane.showMessageDialog(
                this,
                "Unable to save payment.\n" +
                "Please contact the administrator."
            );
        }
    }
}
