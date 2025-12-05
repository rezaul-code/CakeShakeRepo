package com.myapp.cakeshake.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.myapp.cakeshake.R;
import com.myapp.cakeshake.activities.RestaurantDetailsActivity;

import java.util.List;

public class RestaurantAdapter extends RecyclerView.Adapter<RestaurantAdapter.ViewHolder> {
    private List<Restaurant> list;
    private Context context;

    public RestaurantAdapter(List<Restaurant> list) {
        this.list = list;
    }

    public void updateList(List<Restaurant> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_restaurant, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Restaurant item = list.get(position);
        holder.tvName.setText(item.name);
        holder.tvRating.setText(item.rating);
        holder.tvTime.setText(item.timeAndType);
        holder.imgFood.setImageResource(item.imageResId);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, RestaurantDetailsActivity.class);
            intent.putExtra("NAME", item.name);
            context.startActivity(intent);
        });

        holder.btnAdd.setOnClickListener(v ->
                Toast.makeText(context, "Added " + item.name, Toast.LENGTH_SHORT).show()
        );
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvRating, tvTime;
        ImageView imgFood;
        View btnAdd;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvTime = itemView.findViewById(R.id.tvTime);
            imgFood = itemView.findViewById(R.id.imgFood);
            btnAdd = itemView.findViewById(R.id.btnAdd);
        }
    }

    public static class Restaurant {
        public String name, rating, timeAndType;
        public int imageResId;

        public Restaurant(String name, String rating, String timeAndType, int imageResId) {
            this.name = name;
            this.rating = rating;
            this.timeAndType = timeAndType;
            this.imageResId = imageResId;
        }
    }
}