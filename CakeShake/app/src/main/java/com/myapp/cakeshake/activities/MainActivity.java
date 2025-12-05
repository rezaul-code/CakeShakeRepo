package com.myapp.cakeshake.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import androidx.appcompat.widget.PopupMenu;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;

import com.myapp.cakeshake.R;
import com.myapp.cakeshake.adapters.RestaurantAdapter;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerViewFeed;
    private RestaurantAdapter adapter;
    private List<RestaurantAdapter.Restaurant> restaurantList;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        auth = FirebaseAuth.getInstance();

        // Initialize Views
        recyclerViewFeed = findViewById(R.id.recyclerViewFeed);
        EditText etSearch = findViewById(R.id.etSearch);
        ImageView btnProfile = findViewById(R.id.btnProfile);
        ImageView btnCart = findViewById(R.id.btnCart);

        // Logout
        btnProfile.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(MainActivity.this, btnProfile);
            popup.getMenu().add("Logout");
            popup.setOnMenuItemClickListener(item -> {
                if (item.getTitle().equals("Logout")) {
                    auth.signOut();
                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                    return true;
                }
                return false;
            });
            popup.show();
        });

        // Cart
        btnCart.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, CartActivity.class));
        });

        generateDummyData();

        adapter = new RestaurantAdapter(restaurantList);
        recyclerViewFeed.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewFeed.setAdapter(adapter);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filter(s.toString());
                }
                @Override public void afterTextChanged(Editable s) {}
            });
        }
    }

    private void filter(String text) {
        List<RestaurantAdapter.Restaurant> filteredList = new ArrayList<>();
        for (RestaurantAdapter.Restaurant item : restaurantList) {
            if (item.name.toLowerCase().contains(text.toLowerCase()) ||
                    item.timeAndType.toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(item);
            }
        }
        if (adapter != null) {
            adapter.updateList(filteredList);
        }
    }

    private void generateDummyData() {
        restaurantList = new ArrayList<>();
        restaurantList.add(new RestaurantAdapter.Restaurant("The Creamy Crust", "4.8", "25-30 min • Bakery", android.R.drawable.ic_menu_gallery));
        restaurantList.add(new RestaurantAdapter.Restaurant("Burger Binge Town", "4.5", "35-40 min • Fast Food", android.R.drawable.ic_menu_gallery));
        restaurantList.add(new RestaurantAdapter.Restaurant("Shake It Up!", "4.9", "15-20 min • Beverages", android.R.drawable.ic_menu_gallery));
        restaurantList.add(new RestaurantAdapter.Restaurant("Pizza Paradise", "4.2", "40-50 min • Italian", android.R.drawable.ic_menu_gallery));
        restaurantList.add(new RestaurantAdapter.Restaurant("Donut Dreams", "4.7", "20-25 min • Sweets", android.R.drawable.ic_menu_gallery));
    }
}