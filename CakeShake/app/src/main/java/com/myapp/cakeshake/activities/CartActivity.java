package com.myapp.cakeshake.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.myapp.cakeshake.R;
import com.myapp.cakeshake.adapters.CartAdapter;
import com.myapp.cakeshake.util.CartManager;

public class CartActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        RecyclerView recyclerCart = findViewById(R.id.recyclerCartItems);
        recyclerCart.setLayoutManager(new LinearLayoutManager(this));

        CartManager cart = CartManager.getInstance();
        CartAdapter adapter = new CartAdapter(cart.getCartItems());
        recyclerCart.setAdapter(adapter);

        TextView tvItemTotal = findViewById(R.id.tvItemTotal);
        TextView tvGrandTotal = findViewById(R.id.tvGrandTotal);

        int itemTotal = cart.getTotalPrice();
        int grandTotal = itemTotal + 40;

        tvItemTotal.setText("₹" + itemTotal);
        tvGrandTotal.setText("₹" + grandTotal);

        Button btnPlaceOrder = findViewById(R.id.btnPlaceOrder);
        btnPlaceOrder.setOnClickListener(v -> {
            cart.clearCart();
            Intent intent = new Intent(this, OrderSuccessActivity.class);
            startActivity(intent);
            finish();
        });

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
    }
}