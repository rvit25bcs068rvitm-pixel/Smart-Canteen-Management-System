
package com.canteen.ui;

import com.canteen.dao.FoodAvailabilityDAO;
import com.canteen.database.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class FoodAvailabilityFrame extends JFrame {

    private JTable foodTable;

    public FoodAvailabilityFrame() {

        setTitle("Food Availability Management");
        setSize(750, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel heading = new JLabel(
            "FOOD AVAILABILITY MANAGEMENT",
            SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 20));
        add(heading, BorderLayout.NORTH);

        foodTable = new JTable();
        add(new JScrollPane(foodTable), BorderLayout.CENTER);

        JButton availableButton = new JButton("Mark Available");
        JButton unavailableButton = new JButton("Mark Not Available");
        JButton refreshButton = new JButton("Refresh");

        JPanel panel = new JPanel();

        panel.add(availableButton);
        panel.add(unavailableButton);
        panel.add(refreshButton);

        add(panel, BorderLayout.SOUTH);

        availableButton.addActionListener(
            e -> updateAvailability(true)
        );

        unavailableButton.addActionListener(
            e -> updateAvailability(false)
        );

        refreshButton.addActionListener(e -> loadFood());

        loadFood();
        setVisible(true);
    }

    private void loadFood() {

        DefaultTableModel model = new DefaultTableModel(
            new String[]{"Food ID", "Food Name", "Category",
                         "Price", "Availability"}, 0
        );

        String sql = "SELECT * FROM food_items ORDER BY food_id";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    model.addRow(new Object[]{
                        rs.getInt("food_id"),
                        rs.getString("food_name"),
                        rs.getString("category"),
                        rs.getDouble("price"),
                        rs.getBoolean("availability")
                            ? "Available" : "Not Available"
                    });
                }
            }

            foodTable.setModel(model);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this, "Error: " + e.getMessage()
            );
        }
    }

    private void updateAvailability(boolean available) {

        int row = foodTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                this, "Please select a food item."
            );
            return;
        }

        int foodId = (int) foodTable.getValueAt(row, 0);

        boolean success =
            new FoodAvailabilityDAO().updateAvailability(
                foodId, available
            );

        if (success) {

            JOptionPane.showMessageDialog(
                this,
                available
                    ? "Food marked as Available!"
                    : "Food marked as Not Available!"
            );

            loadFood();

        } else {

            JOptionPane.showMessageDialog(
                this, "Unable to update availability."
            );
        }
    }
}
