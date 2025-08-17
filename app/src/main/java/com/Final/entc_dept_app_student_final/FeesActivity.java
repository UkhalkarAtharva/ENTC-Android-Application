package com.Final.entc_dept_app_student_final;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class FeesActivity extends AppCompatActivity {

    private TextView tvTotalFees, tvPaidFees, tvRemainingFees;
    private Button btnSelectBatchYear, btnUploadReceipt;
    private ImageView ivReceipt;
    private Spinner spinnerCategory;

    private DatabaseReference databaseReference;
    private StorageReference storageReference;
    private String userId;
    private static final int PICK_IMAGE_REQUEST = 1;

    private int selectedYear;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fees_activity);

        // Initialize Firebase references
        databaseReference = FirebaseDatabase.getInstance().getReference("Fees");
        storageReference = FirebaseStorage.getInstance().getReference("Receipts");
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // Initialize UI components
        tvTotalFees = findViewById(R.id.tvTotalFees);
        tvPaidFees = findViewById(R.id.tvPaidFees);
        tvRemainingFees = findViewById(R.id.tvRemainingFees);
        btnSelectBatchYear = findViewById(R.id.btnSelectBatchYear);
        btnUploadReceipt = findViewById(R.id.btnUploadReceipt);
        ivReceipt = findViewById(R.id.ivReceipt);
        spinnerCategory = findViewById(R.id.spinnerCategory);

        // Set up Category Spinner
        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(this,
                R.array.categories, android.R.layout.simple_spinner_item);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        // Set click listener for selecting batch year
        btnSelectBatchYear.setOnClickListener(v -> showDatePickerDialog());

        // Set item selected listeners for Spinner
        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parentView, View selectedItemView, int position, long id) {
                fetchFeesData();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parentView) {
            }
        });

        // Set click listener for uploading receipt
        btnUploadReceipt.setOnClickListener(v -> openImageChooser());
    }

    private void showDatePickerDialog() {
        final Calendar calendar = Calendar.getInstance();
        int currentYear = calendar.get(Calendar.YEAR);

        DatePickerDialog datePickerDialog = new DatePickerDialog(FeesActivity.this,
                (view, year, monthOfYear, dayOfMonth) -> {
                    selectedYear = year;
                    btnSelectBatchYear.setText("Selected Year: " + selectedYear);
                    fetchFeesData();
                }, currentYear, calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));

        datePickerDialog.getDatePicker().setCalendarViewShown(false);
        datePickerDialog.show();
    }

    private void fetchFeesData() {
        String selectedCategory = spinnerCategory.getSelectedItem().toString();

        if (selectedYear == 0) {
            Toast.makeText(this, "Please select a batch year", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check if the user already has fee data stored in their profile
        DatabaseReference userProfileRef = FirebaseDatabase.getInstance().getReference("UserProfiles").child(userId);
        userProfileRef.child("batchYear").equalTo(String.valueOf(selectedYear)).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // User has data stored for the selected batch and category
                    long totalFees = snapshot.child("totalFees").getValue(Long.class);
                    long paidFees = snapshot.child("paidFees").getValue(Long.class);
                    long remainingFees = snapshot.child("remainingFees").getValue(Long.class);

                    // Update the UI with the stored data
                    tvTotalFees.setText("Total Fees: " + totalFees);
                    tvPaidFees.setText("Paid Fees: " + paidFees);
                    tvRemainingFees.setText("Remaining Fees: " + remainingFees);
                } else {
                    // No data stored for the selected batch and category, fetch from 'Fees' node
                    fetchFeesDataFromDatabase(selectedCategory);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(FeesActivity.this, "Failed to check user profile data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchFeesDataFromDatabase(String selectedCategory) {
        databaseReference.orderByChild("batchYear").equalTo(String.valueOf(selectedYear))
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        boolean dataFound = false;

                        for (DataSnapshot data : snapshot.getChildren()) {
                            String category = data.child("category").getValue(String.class);
                            if (category != null && category.equals(selectedCategory)) {
                                long totalFees = data.child("amount").getValue(Long.class);
                                long paidFees = 0;
                                long remainingFees = totalFees;

                                tvTotalFees.setText("Total Fees: " + totalFees);
                                tvPaidFees.setText("Paid Fees: " + paidFees);
                                tvRemainingFees.setText("Remaining Fees: " + remainingFees);

                                saveFeesDataToUserProfile(totalFees, paidFees, remainingFees);
                                dataFound = true;
                                break;
                            }
                        }

                        if (!dataFound) {
                            Toast.makeText(FeesActivity.this, "Fees data not found for the selected batch and category", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(FeesActivity.this, "Failed to retrieve data", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void saveFeesDataToUserProfile(long totalFees, long paidFees, long remainingFees) {
        DatabaseReference userProfileRef = FirebaseDatabase.getInstance().getReference("UserProfiles").child(userId);
        Map<String, Object> userData = new HashMap<>();
        userData.put("totalFees", totalFees);
        userData.put("paidFees", paidFees);
        userData.put("remainingFees", remainingFees);
        userData.put("batchYear", selectedYear);
        userProfileRef.updateChildren(userData).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(FeesActivity.this, "Fees data saved to your profile", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(FeesActivity.this, "Failed to save fees data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openImageChooser() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Receipt Image"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri receiptUri = data.getData();
            ivReceipt.setImageURI(receiptUri);
            ivReceipt.setVisibility(View.VISIBLE);

            uploadReceiptImage(receiptUri);
        }
    }

    private void uploadReceiptImage(Uri receiptUri) {
        StorageReference receiptRef = storageReference.child(userId + "_receipt.jpg");

        receiptRef.putFile(receiptUri).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(FeesActivity.this, "Receipt uploaded successfully", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(FeesActivity.this, "Failed to upload receipt", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
