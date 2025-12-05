package com.myapp.cakeshake.model;

import java.util.List;

public class FoodItem {
    private String id; // Firestore Document ID
    private String name;
    private String price;
    private String description;
    private List<String> imageUrls; // Stores the Firebase Storage URLs
    private boolean isVeg;
    private String ownerId; // Links this item to the specific Shop Owner

    // Empty constructor required for Firestore
    public FoodItem() {}

    public FoodItem(String name, String price, String description, List<String> imageUrls, boolean isVeg, String ownerId) {
        this.name = name;
        this.price = price;
        this.description = description;
        this.imageUrls = imageUrls;
        this.isVeg = isVeg;
        this.ownerId = ownerId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public String getPrice() { return price; }
    public String getDescription() { return description; }
    public List<String> getImageUrls() { return imageUrls; }
    public boolean isVeg() { return isVeg; }
    public String getOwnerId() { return ownerId; }
}