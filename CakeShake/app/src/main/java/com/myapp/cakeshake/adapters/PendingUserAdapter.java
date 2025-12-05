package com.myapp.cakeshake.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.myapp.cakeshake.R;
import java.util.List;

public class PendingUserAdapter extends RecyclerView.Adapter<PendingUserAdapter.ViewHolder> {

    private List<PendingUser> userList;

    public PendingUserAdapter(List<PendingUser> userList) {
        this.userList = userList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_pending_user, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PendingUser user = userList.get(position);
        holder.tvName.setText(user.name);
        holder.tvEmail.setText(user.email);

        holder.btnApprove.setOnClickListener(v -> {
            FirebaseFirestore.getInstance().collection("users").document(user.uid)
                    .update("status", "active")
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(v.getContext(), "Approved " + user.name, Toast.LENGTH_SHORT).show();
                        userList.remove(position);
                        notifyItemRemoved(position);
                        notifyItemRangeChanged(position, userList.size());
                    })
                    .addOnFailureListener(e -> Toast.makeText(v.getContext(), "Error", Toast.LENGTH_SHORT).show());
        });
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail;
        Button btnApprove;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvUserName);
            tvEmail = itemView.findViewById(R.id.tvUserEmail);
            btnApprove = itemView.findViewById(R.id.btnApprove);
        }
    }

    public static class PendingUser {
        String uid, name, email;
        public PendingUser(String uid, String name, String email) {
            this.uid = uid;
            this.name = name;
            this.email = email;
        }
    }
}