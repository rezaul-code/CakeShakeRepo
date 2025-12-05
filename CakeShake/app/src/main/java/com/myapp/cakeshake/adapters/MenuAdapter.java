package com.myapp.cakeshake.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.myapp.cakeshake.R;
import com.myapp.cakeshake.model.FoodItem;
import com.myapp.cakeshake.util.CartManager;

import java.util.List;

public class MenuAdapter extends RecyclerView.Adapter<MenuAdapter.MenuViewHolder> {

    private List<FoodItem> foodList;
    private CartUpdateListener cartListener;

    public interface CartUpdateListener {
        void onCartUpdated();
    }

    public MenuAdapter(List<FoodItem> foodList, CartUpdateListener listener) {
        this.foodList = foodList;
        this.cartListener = listener;
    }

    @NonNull
    @Override
    public MenuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_menu_food, parent, false);
        return new MenuViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuViewHolder holder, int position) {
        FoodItem food = foodList.get(position);

        holder.name.setText(food.getName());
        holder.price.setText(food.getPrice());
        holder.description.setText(food.getDescription());

        // Load Image with Glide
        if (food.getImageUrls() != null && !food.getImageUrls().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(food.getImageUrls().get(0))
                    .centerCrop()
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .into(holder.imgFood);
        }

        if (food.isVeg()) {
            holder.imgVeg.setColorFilter(Color.parseColor("#4CAF50"));
        } else {
            holder.imgVeg.setColorFilter(Color.parseColor("#F44336"));
        }

        holder.btnAdd.setOnClickListener(v -> {
            CartManager.getInstance().addItem(food);
            Toast.makeText(v.getContext(), "Added " + food.getName(), Toast.LENGTH_SHORT).show();
            if (cartListener != null) {
                cartListener.onCartUpdated();
            }
        });
    }

    @Override
    public int getItemCount() {
        return foodList.size();
    }

    public static class MenuViewHolder extends RecyclerView.ViewHolder {
        TextView name, price, description;
        ImageView imgFood, imgVeg;
        Button btnAdd;

        public MenuViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tvFoodName);
            price = itemView.findViewById(R.id.tvFoodPrice);
            description = itemView.findViewById(R.id.tvDescription);
            imgFood = itemView.findViewById(R.id.imgFoodItem);
            imgVeg = itemView.findViewById(R.id.imgVeg);
            btnAdd = itemView.findViewById(R.id.btnAddFood);
        }
    }
}