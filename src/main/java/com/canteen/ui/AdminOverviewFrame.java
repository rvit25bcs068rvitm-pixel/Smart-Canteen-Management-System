
package com.canteen.ui;

import com.canteen.dao.AdminOverviewDAO;

import javax.swing.*;
import java.awt.*;

public class AdminOverviewFrame extends JFrame {

    private final JLabel[] valueLabels = new JLabel[7];

    private final String[] titles = {
        "Total Customers",
        "Total Orders",
        "Total Revenue",
        "Pending Orders",
        "Completed Orders",
        "Available Food Items",
        "Low Stock Items"
    };

    public AdminOverviewFrame() {

        setTitle("Smart Canteen - Admin Overview");
        setSize(850, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(UITheme.BACKGROUND);
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        JLabel heading = new JLabel(
            "ADMIN OVERVIEW DASHBOARD",
            SwingConstants.CENTER
        );

        heading.setFont(UITheme.HEADING_FONT);
        heading.setForeground(UITheme.TEXT);

        JPanel cardsPanel = new JPanel(new GridLayout(4, 2, 15, 15));
        cardsPanel.setBackground(UITheme.BACKGROUND);

        for (int i = 0; i < titles.length; i++) {

            JPanel card = new JPanel(new GridLayout(2, 1, 5, 5));
            card.setBackground(UITheme.WHITE);

            card.setBorder(
                BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UITheme.BORDER),
                    BorderFactory.createEmptyBorder(15, 15, 15, 15)
                )
            );

            JLabel titleLabel = new JLabel(
                titles[i],
                SwingConstants.CENTER
            );

            titleLabel.setFont(UITheme.BOLD_FONT);
            titleLabel.setForeground(UITheme.TEXT);

            valueLabels[i] = new JLabel(
                "Loading...",
                SwingConstants.CENTER
            );

            valueLabels[i].setFont(UITheme.HEADING_FONT);
            valueLabels[i].setForeground(UITheme.DARK_PINK);

            card.add(titleLabel);
            card.add(valueLabels[i]);

            cardsPanel.add(card);
        }

        JButton refreshButton = new JButton("Refresh Dashboard");
        JButton closeButton = new JButton("Close");

        UITheme.styleButton(refreshButton);
        UITheme.styleButton(closeButton);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(UITheme.BACKGROUND);

        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        refreshButton.addActionListener(e -> loadOverview());
        closeButton.addActionListener(e -> dispose());

        mainPanel.add(heading, BorderLayout.NORTH);
        mainPanel.add(cardsPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        loadOverview();

        setVisible(true);
    }

    private void loadOverview() {

        Object[] data = new AdminOverviewDAO().getOverview();

        if (data == null) {

            for (JLabel label : valueLabels) {
                label.setText("Unavailable");
            }

            JOptionPane.showMessageDialog(
                this,
                "Unable to load dashboard data."
            );

            return;
        }

        for (int i = 0; i < data.length; i++) {

            if (i == 2) {
                valueLabels[i].setText(
                    "Rs. " + String.format("%.2f", data[i])
                );
            } else {
                valueLabels[i].setText(String.valueOf(data[i]));
            }
        }
    }
}
