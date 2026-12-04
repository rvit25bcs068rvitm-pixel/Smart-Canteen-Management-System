
package com.canteen.ui;

import com.canteen.dao.LowStockDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class LowStockFrame extends JFrame {

    private JTable stockTable;
    private JLabel alertLabel;
    private LowStockDAO dao;

    public LowStockFrame() {

        dao = new LowStockDAO();

        setTitle("Smart Canteen - Low Stock Alerts");
        setSize(850, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(UITheme.BACKGROUND);

        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel heading = new JLabel(
            "LOW STOCK ALERTS",
            SwingConstants.CENTER
        );

        heading.setFont(UITheme.HEADING_FONT);
        heading.setForeground(UITheme.TEXT);

        alertLabel = new JLabel("", SwingConstants.CENTER);
        alertLabel.setFont(UITheme.BOLD_FONT);
        alertLabel.setForeground(UITheme.DANGER);

        JPanel topPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        topPanel.setBackground(UITheme.BACKGROUND);
        topPanel.add(heading);
        topPanel.add(alertLabel);

        stockTable = new JTable();
        stockTable.setFont(UITheme.NORMAL_FONT);
        stockTable.setRowHeight(30);
        stockTable.getTableHeader().setFont(UITheme.BOLD_FONT);

        JScrollPane scrollPane = new JScrollPane(stockTable);

        JButton refreshButton = new JButton("Refresh Alerts");
        JButton closeButton = new JButton("Close");

        UITheme.styleButton(refreshButton);
        UITheme.styleButton(closeButton);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(UITheme.BACKGROUND);

        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        refreshButton.addActionListener(e -> loadAlerts());
        closeButton.addActionListener(e -> dispose());

        loadAlerts();

        setVisible(true);
    }

    private void loadAlerts() {

        DefaultTableModel model = dao.getLowStockItems();
        stockTable.setModel(model);

        int count = model.getRowCount();

        if (count == 0) {
            alertLabel.setText("All food items have sufficient stock!");
            alertLabel.setForeground(UITheme.SUCCESS);
        } else {
            alertLabel.setText(
                count + " food item(s) need stock attention!"
            );
            alertLabel.setForeground(UITheme.DANGER);
        }
    }
}
