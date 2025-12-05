package com.myapp.cakeshake.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.myapp.cakeshake.R;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        if (auth.getCurrentUser() != null) {
            checkRoleAndRedirect(auth.getCurrentUser().getUid());
        }

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvGoToSignup = findViewById(R.id.tvGoToSignup);

        btnLogin.setOnClickListener(v -> loginUser());

        tvGoToSignup.setOnClickListener(v -> {
            startActivity(new Intent(this, SignupActivity.class));
            finish();
        });
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    checkRoleAndRedirect(authResult.getUser().getUid());
                })
                .addOnFailureListener(e -> Toast.makeText(LoginActivity.this, "Login Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void checkRoleAndRedirect(String uid) {
        db.collection("users").document(uid).get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        String role = document.getString("role");
                        String status = document.getString("status");

                        if (status != null && status.equals("blocked")) {
                            Toast.makeText(this, "Your account has been BLOCKED.", Toast.LENGTH_LONG).show();
                            auth.signOut();
                            return;
                        }

                        if (role != null && role.equals("owner") && status != null && status.equals("pending")) {
                            Toast.makeText(this, "Account pending approval.", Toast.LENGTH_LONG).show();
                            auth.signOut();
                            return;
                        }

                        if (role != null && role.equals("admin")) {
                            startActivity(new Intent(this, AdminDashboardActivity.class));
                            finish();
                        } else if (role != null && role.equals("owner")) {
                            startActivity(new Intent(this, ShopOwnerActivity.class));
                            finish();
                        } else {
                            startActivity(new Intent(this, MainActivity.class));
                            finish();
                        }

                    } else {
                        Toast.makeText(this, "User data not found.", Toast.LENGTH_SHORT).show();
                        auth.signOut();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    auth.signOut();
                });
    }
}