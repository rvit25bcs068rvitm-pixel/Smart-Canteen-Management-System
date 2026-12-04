
package com.canteen.ui;

import com.canteen.dao.InventoryDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class InventoryFrame extends JFrame {

    private JTable inventoryTable;
    private InventoryDAO inventoryDAO;

    public InventoryFrame() {

        inventoryDAO = new InventoryDAO();

        setTitle("Smart Canteen - Inventory Management");
        setSize(900, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(UITheme.BACKGROUND);
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel heading = new JLabel(
            "INVENTORY MANAGEMENT",
            SwingConstants.CENTER
        );
        heading.setFont(UITheme.HEADING_FONT);
        heading.setForeground(UITheme.TEXT);

        inventoryTable = new JTable();
        inventoryTable.setFont(UITheme.NORMAL_FONT);
        inventoryTable.setRowHeight(28);
        inventoryTable.getTableHeader().setFont(UITheme.BOLD_FONT);

        JScrollPane scrollPane = new JScrollPane(inventoryTable);

        JButton updateButton = new JButton("Update Stock");
        JButton refreshButton = new JButton("Refresh");
        JButton closeButton = new JButton("Close");

        UITheme.styleButton(updateButton);
        UITheme.styleButton(refreshButton);
        UITheme.styleButton(closeButton);

        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 15, 10)
        );
        buttonPanel.setBackground(UITheme.BACKGROUND);

        buttonPanel.add(updateButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        mainPanel.add(heading, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        updateButton.addActionListener(e -> updateSelectedStock());

        refreshButton.addActionListener(e -> loadInventory());

        closeButton.addActionListener(e -> dispose());

        loadInventory();

        setVisible(true);
    }

    private void loadInventory() {
        DefaultTableModel model = inventoryDAO.getInventory();
        inventoryTable.setModel(model);
    }

    private void updateSelectedStock() {

        int selectedRow = inventoryTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Please select a food item first."
            );
            return;
        }

        int foodId = Integer.parseInt(
            inventoryTable.getValueAt(selectedRow, 0).toString()
        );

        String foodName =
            inventoryTable.getValueAt(selectedRow, 1).toString();

        String input = JOptionPane.showInputDialog(
            this,
            "Enter the new stock quantity for " + foodName + ":"
        );

        if (input == null) {
            return;
        }

        try {
            int quantity = Integer.parseInt(input.trim());

            if (quantity < 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "Stock quantity cannot be negative."
                );
                return;
            }

            boolean updated =
                inventoryDAO.updateStock(foodId, quantity);

            if (updated) {
                JOptionPane.showMessageDialog(
                    this,
                    "Stock updated successfully!"
                );
                loadInventory();
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Unable to update stock."
                );
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter a valid whole number."
            );
        }
    }
}
