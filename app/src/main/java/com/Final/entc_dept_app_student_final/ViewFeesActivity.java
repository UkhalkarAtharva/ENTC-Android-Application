//package com.example.entc_dept_app_student;
//
//import android.app.DatePickerDialog;
//import android.content.Context;
//import android.content.Intent;
//import android.content.SharedPreferences;
//import android.os.Bundle;
//import android.view.View;
//import android.widget.AdapterView;
//import android.widget.ArrayAdapter;
//import android.widget.Button;
//import android.widget.EditText;
//import android.widget.Spinner;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import androidx.annotation.NonNull;
//import androidx.appcompat.app.AppCompatActivity;
//
//import com.google.firebase.database.DataSnapshot;
//import com.google.firebase.database.DatabaseError;
//import com.google.firebase.database.DatabaseReference;
//import com.google.firebase.database.FirebaseDatabase;
//import com.google.firebase.database.ValueEventListener;
//
//import java.util.Calendar;
//
//public class ViewFeesActivity extends AppCompatActivity {
//
//    private static final String PREFS_NAME = "StudentPrefs";
//    private static final String PREF_CATEGORY = "category";
//    private static final String PREF_ADMISSION_YEAR = "admission_year";
//
//    private Spinner spinnerCategory;
//    private EditText editTextYear;
//    private Button buttonFetchFees, buttonAddFeesPaidRecord;
//    private TextView textViewFeesResult, textViewTotalFees, textViewPaidFees, textViewRemainingFees;
//
//    private DatabaseReference feesDatabaseRef;
//    private String selectedCategory;
//    private int selectedYear;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.fees_activity);
//
//        initializeViews();
//        feesDatabaseRef = FirebaseDatabase.getInstance().getReference("Fees");
//
//        // Load saved category and admission year
//        loadSavedCategoryAndYear();
//
//        if (selectedCategory == null || selectedYear == 0) {
//            setupCategorySpinner();
//            editTextYear.setOnClickListener(v -> showDatePickerDialog());
//        } else {
//            displayFeesDetails();
//        }
//
//        buttonFetchFees.setOnClickListener(v -> fetchFeesData());
//
//        buttonAddFeesPaidRecord.setOnClickListener(v -> {
//            Intent intent = new Intent(ViewFeesActivity.this, AddFeesRecordActivity.class);
//            intent.putExtra("category", selectedCategory);
//            intent.putExtra("year", selectedYear);
//            startActivity(intent);
//        });
//    }
//
//    private void initializeViews() {
//        spinnerCategory = findViewById(R.id.spinnerCategory);
//        editTextYear = findViewById(R.id.editTextYear);
//        buttonFetchFees = findViewById(R.id.buttonFetchFees);
//        buttonAddFeesPaidRecord = findViewById(R.id.buttonAddFeesPaidRecord);
//        textViewFeesResult = findViewById(R.id.textViewFeesResult);
//        textViewTotalFees = findViewById(R.id.textViewTotalFees);
//        textViewPaidFees = findViewById(R.id.textViewPaidFees);
//        textViewRemainingFees = findViewById(R.id.textViewRemainingFees);
//    }
//
//    private void loadSavedCategoryAndYear() {
//        SharedPreferences preferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
//        selectedCategory = preferences.getString(PREF_CATEGORY, null);
//        selectedYear = preferences.getInt(PREF_ADMISSION_YEAR, 0);
//    }
//
//    private void setupCategorySpinner() {
//        String[] categories = {"Select Category", "OBC", "SC", "ST", "VJNT", "NT(B)", "NT(C)", "NT(D)", "SBC", "SEBC"};
//        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
//        spinnerCategory.setAdapter(adapter);
//
//        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
//            @Override
//            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
//                if (position > 0) {  // Ignore the first item, which is the prompt
//                    selectedCategory = categories[position];
//                    saveCategoryAndYear();
//                }
//            }
//
//            @Override
//            public void onNothingSelected(AdapterView<?> parent) {}
//        });
//    }
//
//    private void showDatePickerDialog() {
//        final Calendar calendar = Calendar.getInstance();
//        int year = calendar.get(Calendar.YEAR);
//        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
//                (view, year1, month, dayOfMonth) -> {
//                    selectedYear = year1;
//                    editTextYear.setText(String.valueOf(selectedYear));
//                    saveCategoryAndYear();
//                }, year, calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
//        datePickerDialog.show();
//    }
//
//    private void saveCategoryAndYear() {
//        if (selectedCategory != null && selectedYear != 0) {
//            SharedPreferences preferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
//            SharedPreferences.Editor editor = preferences.edit();
//            editor.putString(PREF_CATEGORY, selectedCategory);
//            editor.putInt(PREF_ADMISSION_YEAR, selectedYear);
//            editor.apply();
//        }
//    }
//
//    private void fetchFeesData() {
//        if (selectedCategory == null || selectedYear == 0) {
//            Toast.makeText(this, "Please select a category and year.", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        feesDatabaseRef.orderByChild("category").equalTo(selectedCategory)
//                .addListenerForSingleValueEvent(new ValueEventListener() {
//                    @Override
//                    public void onDataChange(@NonNull DataSnapshot snapshot) {
//                        double totalFees = 0, feesPaid = 0;
//                        boolean feeFound = false;
//
//                        for (DataSnapshot feeSnapshot : snapshot.getChildren()) {
//                            String batchYear = feeSnapshot.child("batchYear").getValue(String.class);
//                            Double amount = feeSnapshot.child("amount").getValue(Double.class);
//                            Double paid = feeSnapshot.child("paid").getValue(Double.class);
//
//                            if (batchYear != null && batchYear.equals(String.valueOf(selectedYear))) {
//                                totalFees = amount != null ? amount : 0;
//                                feesPaid = paid != null ? paid : 0;
//                                feeFound = true;
//                                break; // Exit the loop once the relevant fee is found
//                            }
//                        }
//
//                        updateFeesUI(feeFound, totalFees, feesPaid);
//                    }
//
//                    @Override
//                    public void onCancelled(@NonNull DatabaseError error) {
//                        Toast.makeText(ViewFeesActivity.this, "Error fetching fees: " + error.getMessage(), Toast.LENGTH_SHORT).show();
//                    }
//                });
//    }
//
//    private void updateFeesUI(boolean feeFound, double totalFees, double feesPaid) {
//        if (feeFound) {
//            double remainingFees = totalFees - feesPaid;
//            textViewTotalFees.setText("Total Fees: ₹" + totalFees);
//            textViewPaidFees.setText("Paid Fees: ₹" + feesPaid);
//            textViewRemainingFees.setText("Remaining Fees: ₹" + remainingFees);
//            textViewFeesResult.setText("Your category: " + selectedCategory + "\nAdmission Year: " + selectedYear);
//        } else {
//            textViewFeesResult.setText("No fees record found for the selected category and year.");
//            textViewTotalFees.setText("");
//            textViewPaidFees.setText("");
//            textViewRemainingFees.setText("");
//        }
//    }
//
//    private void displayFeesDetails() {
//        if (selectedCategory != null && selectedYear != 0) {
//            fetchFeesData();
//        }
//    }
//}
