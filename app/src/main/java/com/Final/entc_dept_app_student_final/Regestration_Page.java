package com.Final.entc_dept_app_student_final;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class Regestration_Page extends AppCompatActivity {

    // Declare variables for views
    private TextInputEditText emailInput, passwordInput, confirmPasswordInput;
    private Button btnRegister;
    private TextView loginTextView;

    // Firebase Authentication and Firestore instances
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.regestration_page);  // Link to your XML layout

        // Initialize Firebase Auth and Firestore
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Bind views from XML
        emailInput = findViewById(R.id.email_input);
        passwordInput = findViewById(R.id.password_input);
        confirmPasswordInput = findViewById(R.id.confirmpassword_input);
        btnRegister = findViewById(R.id.btnRegister);
        loginTextView = findViewById(R.id.logintextview);

        // Register button click event
        btnRegister.setOnClickListener(v -> registerUser());

        // Login TextView click event to navigate to Login page
        loginTextView.setOnClickListener(v -> {
            Intent intent = new Intent(Regestration_Page.this, Login_Page.class);
            startActivity(intent);
            finish();
        });
    }

    // Method to handle user registration
    private void registerUser() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();
        String confirmPassword = confirmPasswordInput.getText().toString().trim();

        // Basic validations
        if (TextUtils.isEmpty(email)) {
            emailInput.setError("Email is required");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            passwordInput.setError("Password is required");
            return;
        }
        if (password.length() < 6) {
            passwordInput.setError("Password must be at least 6 characters");
            return;
        }
        if (!password.equals(confirmPassword)) {
            confirmPasswordInput.setError("Passwords do not match");
            return;
        }

        // Create user with Firebase Authentication
        mAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                FirebaseUser user = mAuth.getCurrentUser();
                if (user != null) {
                    String uid = user.getUid();
                    Map<String, Object> studentData = new HashMap<>();
                    studentData.put("email", email);
                    studentData.put("enDseNumber", "");  // Add EN/DSE number if available

                    db.collection("students_info")
                            .document(uid)  // Use UID as document ID
                            .set(studentData)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(Regestration_Page.this, "Registration successful!", Toast.LENGTH_SHORT).show();
                                startActivity(new Intent(Regestration_Page.this, GatherInfoActivity.class));
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(Regestration_Page.this, "Failed to save student data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                }
            } else {
                Toast.makeText(Regestration_Page.this, "Registration failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
