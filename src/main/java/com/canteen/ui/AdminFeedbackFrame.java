
package com.canteen.ui;

import com.canteen.dao.AdminFeedbackDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AdminFeedbackFrame extends JFrame {

    private final AdminFeedbackDAO dao;
    private JTable feedbackTable;
    private JTable ratingsTable;

    public AdminFeedbackFrame() {

        dao = new AdminFeedbackDAO();

        setTitle("Smart Canteen - Customer Reviews");
        setSize(1050, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBackground(UITheme.BACKGROUND);
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(18, 18, 18, 18)
        );

        JLabel heading = new JLabel(
            "CUSTOMER FEEDBACK AND FOOD RATINGS",
            SwingConstants.CENTER
        );
        heading.setFont(UITheme.HEADING_FONT);
        heading.setForeground(UITheme.TEXT);

        JLabel reviewsLabel = new JLabel("All Customer Reviews");
        reviewsLabel.setFont(UITheme.BOLD_FONT);

        JLabel ratingsLabel = new JLabel("Food Rating Summary");
        ratingsLabel.setFont(UITheme.BOLD_FONT);

        feedbackTable = new JTable();
        ratingsTable = new JTable();

        styleTable(feedbackTable);
        styleTable(ratingsTable);

        JPanel reviewsPanel = new JPanel(new BorderLayout(5, 5));
        reviewsPanel.setBackground(UITheme.BACKGROUND);
        reviewsPanel.add(reviewsLabel, BorderLayout.NORTH);
        reviewsPanel.add(
            new JScrollPane(feedbackTable),
            BorderLayout.CENTER
        );

        JPanel ratingsPanel = new JPanel(new BorderLayout(5, 5));
        ratingsPanel.setBackground(UITheme.BACKGROUND);
        ratingsPanel.add(ratingsLabel, BorderLayout.NORTH);
        ratingsPanel.add(
            new JScrollPane(ratingsTable),
            BorderLayout.CENTER
        );

        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        centerPanel.setBackground(UITheme.BACKGROUND);
        centerPanel.add(reviewsPanel);
        centerPanel.add(ratingsPanel);

        JButton refreshButton = new JButton("Refresh Reviews");
        JButton closeButton = new JButton("Close");

        UITheme.styleButton(refreshButton);
        UITheme.styleButton(closeButton);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(UITheme.BACKGROUND);
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        mainPanel.add(heading, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        refreshButton.addActionListener(e -> loadData());
        closeButton.addActionListener(e -> dispose());

        loadData();
        setVisible(true);
    }

    private void styleTable(JTable table) {
        table.setFont(UITheme.NORMAL_FONT);
        table.setRowHeight(26);
        table.getTableHeader().setFont(UITheme.BOLD_FONT);
    }

    private void loadData() {
        DefaultTableModel feedback = dao.getAllFeedback();
        DefaultTableModel ratings = dao.getFoodRatings();

        feedbackTable.setModel(feedback);
        ratingsTable.setModel(ratings);
    }
}
