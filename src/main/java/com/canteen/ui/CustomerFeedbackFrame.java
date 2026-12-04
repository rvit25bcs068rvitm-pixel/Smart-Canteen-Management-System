
package com.canteen.ui;

import com.canteen.dao.FeedbackDAO;
import com.canteen.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class CustomerFeedbackFrame extends JFrame {

    private final User user;
    private final FeedbackDAO dao;
    private JTable reviewTable;
    private JTable historyTable;

    public CustomerFeedbackFrame(User user) {

        this.user = user;
        this.dao = new FeedbackDAO();

        setTitle("Smart Canteen - Customer Feedback");
        setSize(950, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBackground(UITheme.BACKGROUND);
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(18, 18, 18, 18)
        );

        JLabel heading = new JLabel(
            "CUSTOMER FEEDBACK AND RATINGS",
            SwingConstants.CENTER
        );
        heading.setFont(UITheme.HEADING_FONT);
        heading.setForeground(UITheme.TEXT);

        reviewTable = new JTable();
        historyTable = new JTable();

        styleTable(reviewTable);
        styleTable(historyTable);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(UITheme.BACKGROUND);
        topPanel.add(heading, BorderLayout.NORTH);

        JLabel reviewLabel = new JLabel(
            "Completed Orders - Items Awaiting Your Review"
        );
        reviewLabel.setFont(UITheme.BOLD_FONT);

        JLabel historyLabel = new JLabel("My Previous Feedback");
        historyLabel.setFont(UITheme.BOLD_FONT);

        JPanel reviewPanel = new JPanel(new BorderLayout(5, 5));
        reviewPanel.setBackground(UITheme.BACKGROUND);
        reviewPanel.add(reviewLabel, BorderLayout.NORTH);
        reviewPanel.add(new JScrollPane(reviewTable), BorderLayout.CENTER);

        JPanel historyPanel = new JPanel(new BorderLayout(5, 5));
        historyPanel.setBackground(UITheme.BACKGROUND);
        historyPanel.add(historyLabel, BorderLayout.NORTH);
        historyPanel.add(new JScrollPane(historyTable), BorderLayout.CENTER);

        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        centerPanel.setBackground(UITheme.BACKGROUND);
        centerPanel.add(reviewPanel);
        centerPanel.add(historyPanel);

        JButton submitButton = new JButton("Rate Selected Food");
        JButton refreshButton = new JButton("Refresh");
        JButton closeButton = new JButton("Close");

        UITheme.styleButton(submitButton);
        UITheme.styleButton(refreshButton);
        UITheme.styleButton(closeButton);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(UITheme.BACKGROUND);
        buttonPanel.add(submitButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        submitButton.addActionListener(e -> submitReview());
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
        reviewTable.setModel(dao.getReviewableItems(user.getUserId()));
        historyTable.setModel(dao.getMyFeedback(user.getUserId()));
    }

    private void submitReview() {

        int row = reviewTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                this, "Select a completed-order food item first."
            );
            return;
        }

        int orderId = Integer.parseInt(
            reviewTable.getValueAt(row, 0).toString()
        );

        int foodId = Integer.parseInt(
            reviewTable.getValueAt(row, 1).toString()
        );

        String foodName =
            reviewTable.getValueAt(row, 2).toString();

        String ratingInput = JOptionPane.showInputDialog(
            this,
            "Rate " + foodName + " from 1 to 5:"
        );

        if (ratingInput == null) return;

        int rating;

        try {
            rating = Integer.parseInt(ratingInput.trim());

            if (rating < 1 || rating > 5) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                this, "Enter a rating between 1 and 5."
            );
            return;
        }

        String comment = JOptionPane.showInputDialog(
            this, "Write your feedback (maximum 500 characters):"
        );

        if (comment == null) return;

        if (comment.length() > 500) {
            JOptionPane.showMessageDialog(
                this, "Feedback cannot exceed 500 characters."
            );
            return;
        }

        boolean success = dao.submitFeedback(
            user.getUserId(),
            orderId,
            foodId,
            rating,
            comment.trim()
        );

        if (success) {
            JOptionPane.showMessageDialog(
                this, "Thank you! Your feedback was submitted."
            );
            loadData();
        } else {
            JOptionPane.showMessageDialog(
                this,
                "Feedback could not be submitted. " +
                "Check that the order is completed and has not already been reviewed."
            );
        }
    }
}
