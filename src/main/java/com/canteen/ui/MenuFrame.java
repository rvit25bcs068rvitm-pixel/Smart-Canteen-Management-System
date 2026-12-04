
package com.canteen.ui;

import com.canteen.model.User;
import com.canteen.model.Food;
import com.canteen.model.CartItem;
import com.canteen.dao.FoodDAO;
import com.canteen.dao.OrderDAO;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.ArrayList;

public class MenuFrame extends JFrame {

    private User user;
    private JPanel foodPanel;
    private JTextArea cartArea;
    private JLabel totalLabel;
    private JTextField searchField;
    private JComboBox<String> categoryBox;

    private ArrayList<CartItem> cart;
    private double total = 0;

    public MenuFrame(User user) {

        this.user = user;
        this.cart = new ArrayList<>();

        setTitle("Smart Canteen - Food Menu");
        setSize(1200, 750);
        setMinimumSize(new Dimension(1050, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);

        setLayout(new BorderLayout(12, 12));
        getContentPane().setBackground(UITheme.BACKGROUND);

        // ================= TOP PANEL =================

        JPanel topPanel = new JPanel(new BorderLayout(10, 12));
        topPanel.setBackground(UITheme.BACKGROUND);
        topPanel.setBorder(new EmptyBorder(18, 18, 12, 18));

        JLabel heading = new JLabel(
                "Welcome to Smart Canteen, " + user.getName(),
                SwingConstants.CENTER
        );

        heading.setFont(UITheme.HEADING_FONT);
        heading.setForeground(UITheme.DARK_PINK);

        topPanel.add(heading, BorderLayout.NORTH);

        // ================= SEARCH PANEL =================

        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 12, 10)
        );

        searchPanel.setBackground(UITheme.LIGHT_PINK);

        JLabel searchLabel = new JLabel("Search Food:");
        searchLabel.setFont(UITheme.BOLD_FONT);

        searchField = new JTextField(18);
        searchField.setFont(UITheme.NORMAL_FONT);
        searchField.setPreferredSize(new Dimension(220, 38));

        categoryBox = new JComboBox<>(
                new String[]{
                        "All",
                        "Breakfast",
                        "Lunch",
                        "Snacks",
                        "Beverages"
                }
        );

        categoryBox.setFont(UITheme.NORMAL_FONT);
        categoryBox.setPreferredSize(new Dimension(150, 38));

        JButton searchButton = createButton("Search");
        JButton resetButton = createButton("Show All");

        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(categoryBox);
        searchPanel.add(searchButton);
        searchPanel.add(resetButton);

        topPanel.add(searchPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        searchButton.addActionListener(e -> filterFood());

        resetButton.addActionListener(e -> {
            searchField.setText("");
            categoryBox.setSelectedIndex(0);
            loadFoodItems();
        });

        // ================= FOOD PANEL =================

        foodPanel = new JPanel(new GridLayout(0, 2, 18, 18));

        foodPanel.setBackground(UITheme.BACKGROUND);
        foodPanel.setBorder(new EmptyBorder(18, 18, 18, 18));

        JScrollPane foodScroll = new JScrollPane(foodPanel);

        foodScroll.getViewport().setBackground(UITheme.BACKGROUND);
        foodScroll.setBorder(BorderFactory.createEmptyBorder());
        foodScroll.getVerticalScrollBar().setUnitIncrement(18);

        add(foodScroll, BorderLayout.CENTER);

        // ================= CART PANEL =================

        JPanel rightPanel = new JPanel(new BorderLayout(10, 12));

        rightPanel.setPreferredSize(new Dimension(320, 680));
        rightPanel.setBackground(UITheme.LIGHT_PINK);

        rightPanel.setBorder(
                new CompoundBorder(
                        new LineBorder(UITheme.BORDER, 2, true),
                        new EmptyBorder(12, 12, 12, 12)
                )
        );

        JLabel cartHeading = new JLabel(
                "Your Cart",
                SwingConstants.CENTER
        );

        cartHeading.setFont(UITheme.HEADING_FONT);
        cartHeading.setForeground(UITheme.DARK_PINK);

        rightPanel.add(cartHeading, BorderLayout.NORTH);

        cartArea = new JTextArea();
        cartArea.setEditable(false);
        cartArea.setFont(UITheme.NORMAL_FONT);
        cartArea.setBackground(UITheme.WHITE);
        cartArea.setForeground(UITheme.TEXT);
        cartArea.setLineWrap(true);
        cartArea.setWrapStyleWord(true);

        cartArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane cartScroll = new JScrollPane(cartArea);

        cartScroll.setBorder(
                new LineBorder(UITheme.BORDER, 1, true)
        );

        rightPanel.add(cartScroll, BorderLayout.CENTER);

        // ================= CART BUTTON PANEL =================

        JPanel bottomPanel = new JPanel(
                new GridLayout(0, 1, 8, 8)
        );

        bottomPanel.setBackground(UITheme.LIGHT_PINK);

        totalLabel = new JLabel(
                "Total: Rs. 0.00",
                SwingConstants.CENTER
        );

        totalLabel.setFont(UITheme.BOLD_FONT);
        totalLabel.setForeground(UITheme.DARK_PINK);

        JButton orderHistoryButton =
                createButton("Order & Payment History");

        JButton feedbackButton =
                createButton("Food Feedback & Ratings");

        JButton clearButton = createButton("Clear Cart");
        JButton placeOrderButton = createButton("Place Order");
        JButton historyButton = createButton("Order History");
        JButton trackingButton = createButton("Track My Order");
        JButton profileButton = createButton("My Profile");
        JButton logoutButton = createButton("Logout");

        bottomPanel.add(orderHistoryButton);
        bottomPanel.add(feedbackButton);
        bottomPanel.add(totalLabel);
        bottomPanel.add(clearButton);
        bottomPanel.add(placeOrderButton);
        bottomPanel.add(historyButton);
        bottomPanel.add(trackingButton);
        bottomPanel.add(profileButton);
        bottomPanel.add(logoutButton);

        rightPanel.add(bottomPanel, BorderLayout.SOUTH);

        // Make the entire right panel scrollable if necessary.
        JScrollPane rightScroll = new JScrollPane(rightPanel);

        rightScroll.setPreferredSize(new Dimension(345, 0));
        rightScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        rightScroll.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        rightScroll.getVerticalScrollBar().setUnitIncrement(18);
        rightScroll.setBorder(BorderFactory.createEmptyBorder());

        add(rightScroll, BorderLayout.EAST);

        // ================= BUTTON ACTIONS =================

        clearButton.addActionListener(e -> clearCart());

        placeOrderButton.addActionListener(e -> placeOrder());

        orderHistoryButton.addActionListener(
                e -> new CustomerOrderHistoryFrame(user)
        );

        feedbackButton.addActionListener(
                e -> new CustomerFeedbackFrame(user)
        );

        historyButton.addActionListener(
                e -> new OrderHistoryFrame(user)
        );

        trackingButton.addActionListener(
                e -> new OrderTrackingFrame(user)
        );

        profileButton.addActionListener(
                e -> new ProfileFrame(user)
        );

        logoutButton.addActionListener(e -> {

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to logout?",
                    "Confirm Logout",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {

                dispose();
                MainFrame.showMainScreen();
            }
        });

        // ================= LOAD FOOD =================

        loadFoodItems();

        setVisible(true);
    }

    // ================= CREATE BUTTON =================

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        UITheme.styleButton(button);

        button.setFont(new Font(
                "Times New Roman",
                Font.BOLD,
                15
        ));

        button.setPreferredSize(new Dimension(280, 42));
        button.setMinimumSize(new Dimension(240, 40));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));

        button.setMargin(new Insets(8, 8, 8, 8));
        button.setFocusPainted(false);

        return button;
    }

    // ================= CREATE FOOD CARD =================

    private JPanel createFoodCard(Food food) {

        JPanel itemPanel = new JPanel(
                new GridLayout(3, 1, 8, 8)
        );

        UITheme.styleFoodCard(itemPanel);

        JLabel nameLabel = new JLabel(
                food.getFoodName(),
                SwingConstants.CENTER
        );

        UITheme.styleFoodName(nameLabel);

        JLabel priceLabel = new JLabel(
                "Price: Rs. " +
                        String.format("%.2f", food.getPrice()),
                SwingConstants.CENTER
        );

        UITheme.styleFoodPrice(priceLabel);

        JButton addButton = createButton("Add to Cart");

        addButton.addActionListener(
                e -> addToCart(food)
        );

        itemPanel.add(nameLabel);
        itemPanel.add(priceLabel);
        itemPanel.add(addButton);

        return itemPanel;
    }

    // ================= LOAD FOOD ITEMS =================

    private void loadFoodItems() {

        foodPanel.removeAll();

        FoodDAO foodDAO = new FoodDAO();

        ArrayList<Food> foods = foodDAO.getAllFoodItems();

        int count = 0;

        for (Food food : foods) {

            if (food.isAvailable()) {

                foodPanel.add(createFoodCard(food));
                count++;
            }
        }

        if (count == 0) {

            JLabel emptyLabel = new JLabel(
                    "No food items are currently available.",
                    SwingConstants.CENTER
            );

            emptyLabel.setFont(UITheme.BOLD_FONT);
            emptyLabel.setForeground(UITheme.TEXT);

            foodPanel.add(emptyLabel);
        }

        foodPanel.revalidate();
        foodPanel.repaint();
    }

    // ================= ADD FOOD TO CART =================

    private void addToCart(Food food) {

        boolean found = false;

        for (CartItem item : cart) {

            if (item.getFood().getFoodId() ==
                    food.getFoodId()) {

                item.setQuantity(item.getQuantity() + 1);
                found = true;
                break;
            }
        }

        if (!found) {
            cart.add(new CartItem(food, 1));
        }

        updateCart();
    }

    // ================= UPDATE CART =================

    private void updateCart() {

        cartArea.setText("");
        total = 0;

        for (CartItem item : cart) {

            double itemTotal =
                    item.getFood().getPrice()
                            * item.getQuantity();

            total += itemTotal;

            cartArea.append(
                    item.getFood().getFoodName()
                            + " x "
                            + item.getQuantity()
                            + " = Rs. "
                            + String.format("%.2f", itemTotal)
                            + "\n\n"
            );
        }

        totalLabel.setText(
                String.format("Total: Rs. %.2f", total)
        );
    }

    // ================= CLEAR CART =================

    private void clearCart() {

        cart.clear();
        updateCart();
    }

    // ================= PLACE ORDER =================

    private void placeOrder() {

        if (cart.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Your cart is empty!"
            );

            return;
        }

        double orderTotal = 0;

        for (CartItem item : cart) {
            orderTotal += item.getSubtotal();
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Confirm your order?\nTotal: Rs. "
                        + String.format("%.2f", orderTotal),
                "Place Order",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // Create a separate copy for payment and bill processing.
        ArrayList<CartItem> orderedItems = new ArrayList<>();

        for (CartItem item : cart) {

            orderedItems.add(
                    new CartItem(
                            item.getFood(),
                            item.getQuantity()
                    )
            );
        }

        int orderId = new OrderDAO().placeOrder(
                user.getUserId(),
                cart,
                orderTotal
        );

        if (orderId > 0) {

            // Open payment screen.
            // The payment flow handles the receipt.
            new PaymentFrame(
                    user,
                    orderId,
                    orderedItems,
                    orderTotal
            );

            // Clear the customer's cart after order creation.
            cart.clear();
            updateCart();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Order could not be placed. Please check stock availability."
            );
        }
    }

    // ================= SEARCH AND FILTER FOOD =================

    private void filterFood() {

        String search =
                searchField.getText().trim().toLowerCase();

        String category =
                (String) categoryBox.getSelectedItem();

        foodPanel.removeAll();

        FoodDAO foodDAO = new FoodDAO();

        ArrayList<Food> foods = foodDAO.getAllFoodItems();

        int count = 0;

        for (Food food : foods) {

            boolean nameMatches =
                    food.getFoodName() != null &&
                    food.getFoodName()
                            .toLowerCase()
                            .contains(search);

            boolean categoryMatches =
                    "All".equals(category) ||
                    (food.getCategory() != null &&
                    food.getCategory()
                            .equalsIgnoreCase(category));

            if (nameMatches &&
                    categoryMatches &&
                    food.isAvailable()) {

                foodPanel.add(createFoodCard(food));
                count++;
            }
        }

        if (count == 0) {

            JLabel emptyLabel = new JLabel(
                    "No matching food items found.",
                    SwingConstants.CENTER
            );

            emptyLabel.setFont(UITheme.BOLD_FONT);
            emptyLabel.setForeground(UITheme.TEXT);

            foodPanel.add(emptyLabel);
        }

        foodPanel.revalidate();
        foodPanel.repaint();
    }
}
