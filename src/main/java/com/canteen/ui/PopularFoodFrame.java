
package com.canteen.ui;

import com.canteen.dao.PopularFoodDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PopularFoodFrame extends JFrame {

    private JTable foodTable;

    public PopularFoodFrame() {

        setTitle("Popular Food Items Report");
        setSize(750, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel heading = new JLabel(
            "POPULAR FOOD ITEMS REPORT",
            SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 22));
        add(heading, BorderLayout.NORTH);

        foodTable = new JTable();
        add(new JScrollPane(foodTable), BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh");
        JButton closeButton = new JButton("Close");

        JPanel panel = new JPanel();
        panel.add(refreshButton);
        panel.add(closeButton);

        add(panel, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> loadPopularFood());
        closeButton.addActionListener(e -> dispose());

        loadPopularFood();

        setVisible(true);
    }

    private void loadPopularFood() {

        DefaultTableModel model =
            new PopularFoodDAO().getPopularFood();

        foodTable.setModel(model);

        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(
                this, "No food order records found yet."
            );
        }
    }
}

