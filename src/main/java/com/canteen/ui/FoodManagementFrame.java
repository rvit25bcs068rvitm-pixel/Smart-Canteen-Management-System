
package com.canteen.ui;

import com.canteen.dao.FoodManagementDAO;
import com.canteen.database.DBConnection;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;

public class FoodManagementFrame extends JFrame {

    private JTable foodTable;

    public FoodManagementFrame() {

        setTitle("Smart Canteen - Food Management");
        setSize(900, 570);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(12, 12));

        getContentPane().setBackground(UITheme.BACKGROUND);

        // HEADING
        JPanel topPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        topPanel.setBackground(UITheme.BACKGROUND);
        topPanel.setBorder(new EmptyBorder(20, 15, 15, 15));

        JLabel heading = new JLabel(
                "FOOD MANAGEMENT",
                SwingConstants.CENTER
        );
        heading.setFont(UITheme.HEADING_FONT);
        heading.setForeground(UITheme.DARK_PINK);

        JLabel subtitle = new JLabel(
                "Add, Delete and Manage Food Items",
                SwingConstants.CENTER
        );
        subtitle.setFont(UITheme.NORMAL_FONT);
        subtitle.setForeground(UITheme.TEXT);

        topPanel.add(heading);
        topPanel.add(subtitle);

        add(topPanel, BorderLayout.NORTH);

        // FOOD TABLE
        foodTable = new JTable();

        foodTable.setFont(UITheme.NORMAL_FONT);
        foodTable.setRowHeight(32);
        foodTable.setBackground(UITheme.WHITE);
        foodTable.setForeground(UITheme.TEXT);
        foodTable.setSelectionBackground(UITheme.PRIMARY);
        foodTable.setSelectionForeground(UITheme.TEXT);
        foodTable.setGridColor(UITheme.BORDER);
        foodTable.setShowGrid(true);
        foodTable.setFillsViewportHeight(true);

        foodTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JTableHeader header = foodTable.getTableHeader();
        header.setFont(UITheme.BOLD_FONT);
        header.setBackground(UITheme.LIGHT_PINK);
        header.setForeground(UITheme.TEXT);
        header.setPreferredSize(new Dimension(0, 38));

        JScrollPane scrollPane = new JScrollPane(foodTable);
        scrollPane.setBorder(
                new CompoundBorder(
                        new LineBorder(UITheme.BORDER, 2, true),
                        new EmptyBorder(5, 5, 5, 5)
                )
        );
        scrollPane.getViewport().setBackground(UITheme.WHITE);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(UITheme.BACKGROUND);
        tablePanel.setBorder(new EmptyBorder(5, 20, 15, 20));
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        add(tablePanel, BorderLayout.CENTER);

        // BUTTONS
        JButton addButton = createButton("Add Food");
        JButton deleteButton = createButton("Delete Food");
        JButton refreshButton = createButton("Refresh Food List");

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 18, 15)
        );

        buttonPanel.setBackground(UITheme.LIGHT_PINK);
        buttonPanel.setBorder(
                new CompoundBorder(
                        new LineBorder(UITheme.BORDER, 2, true),
                        new EmptyBorder(5, 10, 5, 10)
                )
        );

        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(UITheme.BACKGROUND);
        bottomPanel.setBorder(new EmptyBorder(0, 20, 18, 20));
        bottomPanel.add(buttonPanel, BorderLayout.CENTER);

        add(bottomPanel, BorderLayout.SOUTH);

        // BUTTON ACTIONS
        addButton.addActionListener(e -> addFood());
        deleteButton.addActionListener(e -> deleteFood());
        refreshButton.addActionListener(e -> loadFood());

        loadFood();

        setVisible(true);
    }

    // CREATE BLUE BUTTON
    private JButton createButton(String text) {

        JButton button = new JButton(text);

        UITheme.styleButton(button);
        button.setFont(UITheme.BOLD_FONT);
        button.setPreferredSize(new Dimension(190, 45));

        return button;
    }

    // LOAD FOOD ITEMS
    private void loadFood() {

        DefaultTableModel model = new DefaultTableModel(
                new String[]{
                        "Food ID",
                        "Food Name",
                        "Category",
                        "Price",
                        "Available"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        String sql =
                "SELECT * FROM food_items ORDER BY food_id";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Database connection failed!"
                );

                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    model.addRow(new Object[]{
                            rs.getInt("food_id"),
                            rs.getString("food_name"),
                            rs.getString("category"),
                            String.format(
                                    "Rs. %.2f",
                                    rs.getDouble("price")
                            ),
                            rs.getBoolean("availability")
                                    ? "Available"
                                    : "Not Available"
                    });
                }
            }

            foodTable.setModel(model);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error loading food: " + e.getMessage()
            );
        }
    }

    // ADD FOOD
    private void addFood() {

        JTextField name = new JTextField(18);
        JTextField category = new JTextField(18);
        JTextField price = new JTextField(18);

        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 12));

        inputPanel.setBackground(UITheme.BACKGROUND);

        inputPanel.add(new JLabel("Food Name:"));
        inputPanel.add(name);

        inputPanel.add(new JLabel("Category:"));
        inputPanel.add(category);

        inputPanel.add(new JLabel("Price (Rs.):"));
        inputPanel.add(price);

        int result = JOptionPane.showConfirmDialog(
                this,
                inputPanel,
                "Add New Food",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            String foodName = name.getText().trim();
            String foodCategory = category.getText().trim();
            double foodPrice = Double.parseDouble(
                    price.getText().trim()
            );

            if (foodName.isEmpty()
                    || foodCategory.isEmpty()
                    || !Double.isFinite(foodPrice)
                    || foodPrice <= 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Enter valid food details."
                );

                return;
            }

            boolean success = new FoodManagementDAO().addFood(
                    foodName,
                    foodCategory,
                    foodPrice
            );

            if (success) {

                JOptionPane.showMessageDialog(
                        this,
                        "Food added successfully!"
                );

                loadFood();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Unable to add food."
                );
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter a valid price."
            );
        }
    }

    // DELETE FOOD
    private void deleteFood() {

        int row = foodTable.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a food item first."
            );

            return;
        }

        int foodId = Integer.parseInt(
                foodTable.getValueAt(row, 0).toString()
        );

        String foodName = foodTable.getValueAt(row, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete "
                        + foodName + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        boolean success = new FoodManagementDAO().deleteFood(foodId);

        if (success) {

            JOptionPane.showMessageDialog(
                    this,
                    "Food deleted successfully!"
            );

            loadFood();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to delete. This food item may already "
                            + "be used in an order."
            );
        }
    }
}
