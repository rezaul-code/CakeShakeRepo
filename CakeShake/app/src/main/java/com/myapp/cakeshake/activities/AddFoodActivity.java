package com.myapp.cakeshake.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.myapp.cakeshake.R;
import com.myapp.cakeshake.model.FoodItem;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AddFoodActivity extends AppCompatActivity {

    private TextInputEditText etName, etPrice, etDesc;
    private Switch switchVeg;
    private Button btnPick, btnUpload;
    private TextView tvImageCount;
    private LinearLayout layoutPreview;
    private ProgressBar progressBar;

    private List<Uri> selectedImageUris = new ArrayList<>();
    private List<String> uploadedImageUrls = new ArrayList<>();

    private FirebaseStorage storage;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_food);

        // 1. Initialize Firebase
        // Using the specific bucket URL you provided to ensure connection
        try {
            storage = FirebaseStorage.getInstance("gs://cakeshake-779a4.firebasestorage.app");
        } catch (Exception e) {
            // Fallback if the URL format is wrong, though yours looks correct
            storage = FirebaseStorage.getInstance();
        }

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        // 2. Check Auth
        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "You must be logged in!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();

        btnPick.setOnClickListener(v -> pickImages());
        btnUpload.setOnClickListener(v -> validateAndUpload());
    }

    private void initViews() {
        etName = findViewById(R.id.etFoodName);
        etPrice = findViewById(R.id.etFoodPrice);
        etDesc = findViewById(R.id.etFoodDesc);
        switchVeg = findViewById(R.id.switchVeg);
        btnPick = findViewById(R.id.btnPickImages);
        btnUpload = findViewById(R.id.btnUploadFood);
        tvImageCount = findViewById(R.id.tvImageCount);
        layoutPreview = findViewById(R.id.layoutImagePreview);
        progressBar = findViewById(R.id.progressBar);
    }

    private void pickImages() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        launcher.launch(Intent.createChooser(intent, "Select Pictures"));
    }

    private final ActivityResultLauncher<Intent> launcher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedImageUris.clear();
                    layoutPreview.removeAllViews();

                    if (result.getData().getClipData() != null) {
                        int count = result.getData().getClipData().getItemCount();
                        int max = Math.min(count, 5);
                        for (int i = 0; i < max; i++) {
                            Uri uri = result.getData().getClipData().getItemAt(i).getUri();
                            selectedImageUris.add(uri);
                            addImageToPreview(uri);
                        }
                    } else if (result.getData().getData() != null) {
                        Uri uri = result.getData().getData();
                        selectedImageUris.add(uri);
                        addImageToPreview(uri);
                    }
                    tvImageCount.setText(selectedImageUris.size() + " selected");
                }
            }
    );

    private void addImageToPreview(Uri uri) {
        ImageView iv = new ImageView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(200, 200);
        params.setMargins(8, 0, 8, 0);
        iv.setLayoutParams(params);
        iv.setImageURI(uri);
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        layoutPreview.addView(iv);
    }

    private void validateAndUpload() {
        String name = etName.getText().toString().trim();
        String price = etPrice.getText().toString().trim();

        if (name.isEmpty() || price.isEmpty() || selectedImageUris.isEmpty()) {
            Toast.makeText(this, "Please select images and fill details", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);
        uploadedImageUrls.clear();
        uploadImageRecursive(0);
    }

    private void uploadImageRecursive(int index) {
        if (index >= selectedImageUris.size()) {
            saveDataToFirestore();
            return;
        }

        Uri imageUri = selectedImageUris.get(index);
        // Create a unique filename
        String fileName = System.currentTimeMillis() + "_" + UUID.randomUUID().toString();
        StorageReference ref = storage.getReference().child("food_images").child(fileName);

        Log.d("UPLOAD", "Starting upload for: " + fileName);

        ref.putFile(imageUri)
                .continueWithTask(task -> {
                    if (!task.isSuccessful()) {
                        throw task.getException();
                    }
                    return ref.getDownloadUrl();
                })
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Uri downloadUri = task.getResult();
                        if (downloadUri != null) {
                            uploadedImageUrls.add(downloadUri.toString());
                            Log.d("UPLOAD", "Success: " + downloadUri.toString());
                            uploadImageRecursive(index + 1);
                        }
                    } else {
                        setLoading(false);
                        String errorMsg = task.getException() != null ? task.getException().getMessage() : "Unknown Error";
                        Log.e("UPLOAD", "Failed: " + errorMsg);
                        Toast.makeText(AddFoodActivity.this, "Upload Failed: " + errorMsg, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void saveDataToFirestore() {
        String name = etName.getText().toString().trim();
        String price = "₹" + etPrice.getText().toString().trim();
        String desc = etDesc.getText().toString().trim();
        boolean isVeg = switchVeg.isChecked();

        if (auth.getCurrentUser() == null) {
            setLoading(false);
            Toast.makeText(this, "User session expired. Login again.", Toast.LENGTH_SHORT).show();
            return;
        }
        String ownerId = auth.getCurrentUser().getUid();

        FoodItem food = new FoodItem(name, price, desc, uploadedImageUrls, isVeg, ownerId);

        db.collection("foods")
                .add(food)
                .addOnSuccessListener(documentReference -> {
                    documentReference.update("id", documentReference.getId());
                    setLoading(false);
                    Toast.makeText(this, "Food Added Successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(this, "DB Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void setLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        btnUpload.setEnabled(!isLoading);
    }
}