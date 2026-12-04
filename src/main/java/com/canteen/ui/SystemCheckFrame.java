
package com.canteen.ui;

import com.canteen.dao.SystemCheckDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class SystemCheckFrame extends JFrame {

    private DefaultTableModel model;

    public SystemCheckFrame() {

        setTitle("Smart Canteen - System Health Check");
        setSize(650, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(UITheme.BACKGROUND);

        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel heading = new JLabel(
            "SYSTEM HEALTH CHECK",
            SwingConstants.CENTER
        );

        heading.setFont(UITheme.HEADING_FONT);
        heading.setForeground(UITheme.TEXT);

        model = new DefaultTableModel(
            new String[]{"Component", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(32);
        table.setFont(UITheme.NORMAL_FONT);
        table.getTableHeader().setFont(UITheme.BOLD_FONT);

        JScrollPane scrollPane = new JScrollPane(table);

        JButton checkButton = new JButton("Run System Check");
        JButton closeButton = new JButton("Close");

        UITheme.styleButton(checkButton);
        UITheme.styleButton(closeButton);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(UITheme.BACKGROUND);

        buttonPanel.add(checkButton);
        buttonPanel.add(closeButton);

        checkButton.addActionListener(e -> runCheck());
        closeButton.addActionListener(e -> dispose());

        mainPanel.add(heading, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        runCheck();

        setVisible(true);
    }

    private void runCheck() {

        model.setRowCount(0);

        String[][] results =
            new SystemCheckDAO().checkDatabase();

        int passed = 0;

        for (String[] result : results) {

            model.addRow(result);

            if ("CONNECTED".equals(result[1]) ||
                "AVAILABLE".equals(result[1])) {
                passed++;
            }
        }

        int total = results.length;

        JOptionPane.showMessageDialog(
            this,
            "System check completed.\n" +
            "Passed: " + passed + " / " + total
        );
    }
}

