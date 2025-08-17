package com.Final.entc_dept_app_student_final;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class GatherInfoActivity extends AppCompatActivity {
    private FirebaseAuth mAuth;
    private FirebaseFirestore firestore;
    private TextInputEditText fullNameEditText, mobileNumberEditText, enDseNumberEditText;
    private Spinner yearOfStudySpinner;
    private Button saveButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.gatherinfo);  // Ensure this matches your XML layout file name

        // Initialize Firebase Auth and Firestore
        mAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // Reference the EditText fields and button from XML layout
        fullNameEditText = findViewById(R.id.fullNameEditText);
        mobileNumberEditText = findViewById(R.id.mobileNumberEditText);
        enDseNumberEditText = findViewById(R.id.enDseNumberEditText);
        yearOfStudySpinner = findViewById(R.id.yearOfStudySpinner);  // Initialize Spinner
        saveButton = findViewById(R.id.saveButton);

        // Populate the Spinner with the string array from strings.xml
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.year_of_study_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        yearOfStudySpinner.setAdapter(adapter);

        // Set onClickListener for the saveButton
        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveUserInfo();
            }
        });
    }

    // Function to save user information to Firestore
    private void saveUserInfo() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            String userId = user.getUid();  // Use UID as document ID

            String fullName = fullNameEditText.getText().toString().trim();
            String mobileNumber = mobileNumberEditText.getText().toString().trim();
            String enDseNumber = enDseNumberEditText.getText().toString().trim();
            String yearOfStudy = yearOfStudySpinner.getSelectedItem().toString();  // Get selected item from Spinner

            // Check if any fields are empty or if the default option is selected
            if (TextUtils.isEmpty(fullName) || TextUtils.isEmpty(mobileNumber) ||
                    TextUtils.isEmpty(enDseNumber) || yearOfStudy.equals("Select Year of Study")) {
                Toast.makeText(GatherInfoActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // Prepare user information map
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("fullName", fullName);
            userInfo.put("mobileNumber", mobileNumber);
            userInfo.put("enDseNumber", enDseNumber);
            userInfo.put("yearOfStudy", yearOfStudy);

            // Save data using UID as the document ID
            firestore.collection("students_info").document(userId).set(userInfo)
                    .addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            if (task.isSuccessful()) {
                                saveStudentIdToPreferences(userId); // Save student ID to SharedPreferences
                                Toast.makeText(GatherInfoActivity.this, "Information saved successfully", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(GatherInfoActivity.this, Home_Page.class); // Redirect to home or profile
                                startActivity(intent);
                                finish();
                            } else {
                                Toast.makeText(GatherInfoActivity.this, "Failed to save info: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                            }
                        }
                    });
        }
    }

    // Method to save the student ID in SharedPreferences
    private void saveStudentIdToPreferences(String userId) {
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("studentId", userId); // Save student ID
        editor.apply(); // Commit changes
    }
}
