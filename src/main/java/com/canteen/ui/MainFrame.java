package com.canteen.ui;

import javax.swing.*;
import java.awt.*;

public class MainFrame {

    public static void main(String[] args) {

        UITheme.applyTheme();

        SwingUtilities.invokeLater(() -> {
            showMainScreen();
        });
    }

    public static void showMainScreen() {

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame(
                    "Smart Canteen Management System"
            );

            frame.setSize(480, 380);
            frame.setLocationRelativeTo(null);
            frame.setDefaultCloseOperation(
                    JFrame.EXIT_ON_CLOSE
            );

            JLabel heading = new JLabel(
                    "SMART CANTEEN MANAGEMENT SYSTEM",
                    SwingConstants.CENTER
            );

            heading.setFont(UITheme.HEADING_FONT);
            heading.setForeground(UITheme.TEXT);

            JButton customerButton =
                    new JButton("Customer Login");

            JButton registerButton =
                    new JButton("Customer Registration");

            JButton adminButton =
                    new JButton("Admin Login");

            UITheme.styleButton(customerButton);
            UITheme.styleButton(registerButton);
            UITheme.styleButton(adminButton);

            customerButton.addActionListener(e -> {
                frame.dispose();
                new LoginFrame();
            });

            registerButton.addActionListener(e -> {
                frame.dispose();
                new RegisterFrame();
            });

            adminButton.addActionListener(e -> {
                frame.dispose();
                new AdminLoginFrame();
            });

            JPanel buttonPanel = new JPanel(
                    new GridLayout(3, 1, 12, 12)
            );

            buttonPanel.setBackground(UITheme.BACKGROUND);

            buttonPanel.add(customerButton);
            buttonPanel.add(registerButton);
            buttonPanel.add(adminButton);

            JPanel mainPanel = new JPanel(
                    new BorderLayout(15, 25)
            );

            mainPanel.setBackground(UITheme.BACKGROUND);

            mainPanel.setBorder(
                    BorderFactory.createEmptyBorder(
                            35, 40, 35, 40
                    )
            );

            mainPanel.add(heading, BorderLayout.NORTH);
            mainPanel.add(buttonPanel, BorderLayout.CENTER);

            frame.add(mainPanel);
            frame.setVisible(true);
        });
    }
}