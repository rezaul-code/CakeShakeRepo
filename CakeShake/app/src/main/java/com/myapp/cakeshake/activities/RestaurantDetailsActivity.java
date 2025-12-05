package com.myapp.cakeshake.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.myapp.cakeshake.R;
import com.myapp.cakeshake.adapters.MenuAdapter;
import com.myapp.cakeshake.model.FoodItem;
import com.myapp.cakeshake.util.CartManager;
import java.util.ArrayList;
import java.util.List;

public class RestaurantDetailsActivity extends AppCompatActivity {

    private RecyclerView recyclerMenu;
    private MenuAdapter adapter;
    private List<FoodItem> foodList;
    private CardView cardViewCart;
    private TextView tvCartCount, tvCartTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_restaurant_details);

        String restaurantName = getIntent().getStringExtra("NAME");
        if (restaurantName == null) restaurantName = "Restaurant Details";

        Toolbar toolbar = findViewById(R.id.detailsToolbar);
        setSupportActionBar(toolbar);
        if(getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        CollapsingToolbarLayout collapsingLayout = findViewById(R.id.collapsing_toolbar_layout);
        if (collapsingLayout != null) {
            collapsingLayout.setTitle(restaurantName);
        }

        cardViewCart = findViewById(R.id.cardViewCart);
        tvCartCount = findViewById(R.id.tvCartCount);
        tvCartTotal = findViewById(R.id.tvCartTotal);

        recyclerMenu = findViewById(R.id.recyclerMenu);
        recyclerMenu.setLayoutManager(new LinearLayoutManager(this));

        generateData(restaurantName);

        adapter = new MenuAdapter(foodList, this::updateCartUI);
        recyclerMenu.setAdapter(adapter);

        cardViewCart.setOnClickListener(v -> startActivity(new Intent(this, CartActivity.class)));
        updateCartUI();
    }

    private void updateCartUI() {
        CartManager cart = CartManager.getInstance();
        if (cart.getCartSize() > 0) {
            cardViewCart.setVisibility(View.VISIBLE);
            tvCartCount.setText(cart.getCartSize() + " ITEMS");
            tvCartTotal.setText("₹" + cart.getTotalPrice());
        } else {
            cardViewCart.setVisibility(View.GONE);
        }
    }

    private void generateData(String restaurantName) {
        foodList = new ArrayList<>();

        // Create an empty list for images (since this is dummy data)
        List<String> dummyImages = new ArrayList<>();
        String dummyOwnerId = "dummy_owner";

        if (restaurantName != null && restaurantName.contains("Burger")) {
            // OLD: new FoodItem(..., intResId, ...) -> ERROR
            // NEW: new FoodItem(..., dummyImages, ..., dummyOwnerId) -> FIXED
            foodList.add(new FoodItem("Crispy Chicken Burger", "₹199", "Juicy fried chicken patty.", dummyImages, false, dummyOwnerId));
            foodList.add(new FoodItem("Veg Whopper", "₹149", "Flame grilled veg patty.", dummyImages, true, dummyOwnerId));
            foodList.add(new FoodItem("Cheesy Fries", "₹99", "Crispy fries loaded with liquid cheese.", dummyImages, true, dummyOwnerId));

        } else if (restaurantName != null && restaurantName.contains("Pizza")) {
            foodList.add(new FoodItem("Margherita", "₹249", "Classic cheese pizza with basil.", dummyImages, true, dummyOwnerId));
            foodList.add(new FoodItem("Pepperoni Feast", "₹399", "Loaded with spicy pepperoni slices.", dummyImages, false, dummyOwnerId));

        } else {
            foodList.add(new FoodItem("Chocolate Truffle", "₹450", "Rich dark chocolate ganache layers.", dummyImages, true, dummyOwnerId));
            foodList.add(new FoodItem("Red Velvet Cupcake", "₹80", "Classic red velvet with cream cheese.", dummyImages, false, dummyOwnerId));
            foodList.add(new FoodItem("Blueberry Cheesecake", "₹220", "New York style cheesecake.", dummyImages, true, dummyOwnerId));
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}