package com.myapp.cakeshake.util;

import com.myapp.cakeshake.model.FoodItem;
import java.util.ArrayList;
import java.util.List;

public class CartManager {
    private static CartManager instance;
    private List<FoodItem> cartItems;

    private CartManager() {
        cartItems = new ArrayList<>();
    }

    public static synchronized CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    public void addItem(FoodItem item) {
        cartItems.add(item);
    }

    public List<FoodItem> getCartItems() {
        return cartItems;
    }

    public int getCartSize() {
        return cartItems.size();
    }

    public int getTotalPrice() {
        int total = 0;
        for (FoodItem item : cartItems) {
            String priceStr = item.getPrice().replace("₹", "").trim();
            try {
                total += Integer.parseInt(priceStr);
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
        }
        return total;
    }

    public void clearCart() {
        cartItems.clear();
    }
}