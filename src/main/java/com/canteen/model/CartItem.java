
package com.canteen.model;

public class CartItem {

    private Food food;
    private int quantity;

    // Constructor
    public CartItem(Food food, int quantity) {
        this.food = food;
        this.quantity = quantity;
    }

    // Get food details
    public Food getFood() {
        return food;
    }

    // Get quantity
    public int getQuantity() {
        return quantity;
    }

    // Update quantity
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    // Calculate total price of this item
    public double getSubtotal() {
        return food.getPrice() * quantity;
    }
}

