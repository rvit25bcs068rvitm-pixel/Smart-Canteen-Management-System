
package com.canteen.ui;

import com.canteen.dao.SalesAnalyticsDAO;
import com.canteen.dao.SalesAnalyticsDAO.SalesSummary;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class SalesAnalyticsFrame extends JFrame {

    private JLabel totalOrdersLabel;
    private JLabel totalRevenueLabel;
    private JLabel todayRevenueLabel;

    private SalesChartPanel chartPanel;

    private SalesAnalyticsDAO analyticsDAO;

    public SalesAnalyticsFrame() {

        analyticsDAO = new SalesAnalyticsDAO();

        setTitle("Smart Canteen - Sales Analytics");
        setSize(950, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        UITheme.applyTheme();

        JPanel mainPanel = new JPanel(new BorderLayout(15, 20));

        mainPanel.setBackground(UITheme.BACKGROUND);
        mainPanel.setBorder(new EmptyBorder(20, 25, 20, 25));

        // HEADING
        JLabel heading = new JLabel(
                "SALES ANALYTICS DASHBOARD",
                SwingConstants.CENTER
        );

        heading.setFont(UITheme.HEADING_FONT);
        heading.setForeground(UITheme.TEXT);

        mainPanel.add(heading, BorderLayout.NORTH);

        // SUMMARY CARDS
        JPanel summaryPanel = new JPanel(
                new GridLayout(1, 3, 15, 15)
        );

        summaryPanel.setBackground(UITheme.BACKGROUND);

        totalOrdersLabel = new JLabel("0");
        totalRevenueLabel = new JLabel("Rs. 0.00");
        todayRevenueLabel = new JLabel("Rs. 0.00");

        summaryPanel.add(createSummaryCard(
                "TOTAL ORDERS", totalOrdersLabel
        ));

        summaryPanel.add(createSummaryCard(
                "TOTAL REVENUE", totalRevenueLabel
        ));

        summaryPanel.add(createSummaryCard(
                "TODAY'S SALES", todayRevenueLabel
        ));

        // CHART
        chartPanel = new SalesChartPanel();

        chartPanel.setBackground(UITheme.WHITE);
        chartPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UITheme.BORDER),
                        new EmptyBorder(15, 15, 15, 15)
                )
        );

        JPanel centerPanel = new JPanel(new BorderLayout(15, 15));

        centerPanel.setBackground(UITheme.BACKGROUND);

        centerPanel.add(summaryPanel, BorderLayout.NORTH);
        centerPanel.add(chartPanel, BorderLayout.CENTER);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // BUTTONS
        JButton refreshButton = new JButton("Refresh Analytics");
        JButton closeButton = new JButton("Close");

        UITheme.styleButton(refreshButton);
        UITheme.styleButton(closeButton);

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 5)
        );

        buttonPanel.setBackground(UITheme.BACKGROUND);

        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        refreshButton.addActionListener(e -> loadAnalytics());

        closeButton.addActionListener(e -> dispose());

        loadAnalytics();

        setVisible(true);
    }

    // CREATE SUMMARY CARD
    private JPanel createSummaryCard(
            String title,
            JLabel valueLabel) {

        JPanel card = new JPanel(new BorderLayout(10, 15));

        card.setBackground(UITheme.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UITheme.BORDER),
                        new EmptyBorder(20, 10, 20, 10)
                )
        );

        JLabel titleLabel = new JLabel(
                title,
                SwingConstants.CENTER
        );

        titleLabel.setFont(UITheme.BOLD_FONT);
        titleLabel.setForeground(UITheme.TEXT);

        valueLabel.setFont(
                new Font("Times New Roman", Font.BOLD, 23)
        );

        valueLabel.setForeground(UITheme.DARK_PINK);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    // LOAD ANALYTICS
    private void loadAnalytics() {

        SalesSummary summary = analyticsDAO.getSummary();

        totalOrdersLabel.setText(
                String.valueOf(summary.getTotalOrders())
        );

        totalRevenueLabel.setText(
                String.format(
                        "Rs. %.2f",
                        summary.getTotalRevenue()
                )
        );

        todayRevenueLabel.setText(
                String.format(
                        "Rs. %.2f",
                        summary.getTodayRevenue()
                )
        );

        Map<LocalDate, Double> sales =
                analyticsDAO.getLastSevenDaysSales();

        chartPanel.setSalesData(sales);
    }

    // CUSTOM SALES BAR CHART
    private class SalesChartPanel extends JPanel {

        private Map<LocalDate, Double> salesData;

        public SalesChartPanel() {

            setPreferredSize(new Dimension(800, 350));
            setMinimumSize(new Dimension(400, 250));
        }

        public void setSalesData(
                Map<LocalDate, Double> salesData) {

            this.salesData = salesData;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            if (salesData == null || salesData.isEmpty()) {
                return;
            }

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int width = getWidth();
            int height = getHeight();

            g2.setColor(UITheme.TEXT);

            g2.setFont(UITheme.BOLD_FONT);

            g2.drawString(
                    "DAILY SALES - LAST 7 DAYS",
                    20, 25
            );

            int left = 75;
            int right = 30;
            int top = 55;
            int bottom = 65;

            int chartWidth = width - left - right;
            int chartHeight = height - top - bottom;

            double maxSales = 0;

            for (double amount : salesData.values()) {
                maxSales = Math.max(maxSales, amount);
            }

            if (maxSales == 0) {
                maxSales = 100;
            }

            // Y AXIS AND BASE LINE
            g2.setColor(UITheme.BORDER);

            g2.drawLine(
                    left, top,
                    left, top + chartHeight
            );

            g2.drawLine(
                    left, top + chartHeight,
                    left + chartWidth,
                    top + chartHeight
            );

            int count = salesData.size();

            int slotWidth = chartWidth / count;

            int barWidth = Math.max(
                    12,
                    slotWidth / 2
            );

            int index = 0;

            DateTimeFormatter formatter =
                    DateTimeFormatter.ofPattern("dd MMM");

            for (Map.Entry<LocalDate, Double> entry
                    : salesData.entrySet()) {

                double amount = entry.getValue();

                int barHeight = (int)
                        ((amount / maxSales) * (chartHeight - 15));

                int x = left
                        + index * slotWidth
                        + (slotWidth - barWidth) / 2;

                int y = top + chartHeight - barHeight;

                g2.setColor(UITheme.PRIMARY);

                g2.fillRoundRect(
                        x, y,
                        barWidth,
                        barHeight,
                        10, 10
                );

                // SALES AMOUNT
                g2.setColor(UITheme.TEXT);

                g2.setFont(
                        new Font(
                                "Times New Roman",
                                Font.PLAIN,
                                11
                        )
                );

                String amountText =
                        String.format("%.0f", amount);

                FontMetrics fm = g2.getFontMetrics();

                int textX = x + (barWidth
                        - fm.stringWidth(amountText)) / 2;

                g2.drawString(
                        amountText,
                        textX,
                        Math.max(top + 12, y - 5)
                );

                // DATE LABEL
                String dateText =
                        entry.getKey().format(formatter);

                int dateX = x + (barWidth
                        - fm.stringWidth(dateText)) / 2;

                g2.drawString(
                        dateText,
                        dateX,
                        top + chartHeight + 20
                );

                index++;
            }

            g2.dispose();
        }
    }
}
