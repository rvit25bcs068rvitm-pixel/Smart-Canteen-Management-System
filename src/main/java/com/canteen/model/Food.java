
package com.canteen.model;

public class Food {

    private int foodId;
    private String foodName;
    private String category;
    private double price;
    private boolean available;

    public Food(int foodId, String foodName,
                String category, double price,
                boolean available) {
        this.foodId = foodId;
        this.foodName = foodName;
        this.category = category;
        this.price = price;
        this.available = available;
    }

    public int getFoodId() {
        return foodId;
    }

    public String getFoodName() {
        return foodName;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public boolean isAvailable() {
        return available;
    }
}

