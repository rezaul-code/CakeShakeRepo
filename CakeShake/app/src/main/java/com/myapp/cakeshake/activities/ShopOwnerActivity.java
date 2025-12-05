package com.myapp.cakeshake.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.myapp.cakeshake.R;

public class ShopOwnerActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shop_owner);

        // Logout Button Logic
        Button btnLogout = findViewById(R.id.btnLogoutOwner);
        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        // --- NEW: Add Food Button Logic ---
        Button btnAdd = findViewById(R.id.btnAddFood);
        btnAdd.setOnClickListener(v -> {
            startActivity(new Intent(this, AddFoodActivity.class));
        });
    }
}