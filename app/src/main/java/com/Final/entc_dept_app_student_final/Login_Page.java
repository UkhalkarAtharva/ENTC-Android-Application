package com.Final.entc_dept_app_student_final;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class Login_Page extends AppCompatActivity {

    // SharedPreferences keys
    private static final String PREFS_NAME = "MyAppPrefs";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_STUDENT_ID = "studentId"; // New key for student ID

    // Declare FirebaseAuth instance and Firestore
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    // Declare UI elements
    private EditText emailField, passwordField;
    private Button loginButton;
    private TextView signupText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_page);

        // Initialize FirebaseAuth and Firestore instances
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Link UI elements with IDs
        emailField = findViewById(R.id.username);  // Update IDs according to your XML layout
        passwordField = findViewById(R.id.password);  // Ensure this ID is correct
        loginButton = findViewById(R.id.loginButton);
        signupText = findViewById(R.id.signupText);

        // Check if user is already logged in
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            // If already logged in, redirect to Home_Page
            Intent intent = new Intent(Login_Page.this, Home_Page.class);
            startActivity(intent);
            finish();
        }

        // Set up the sign-up text click listener to navigate to the registration page
        signupText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Login_Page.this, Regestration_Page.class);
                startActivity(intent);
            }
        });

        // Set up the login button click listener
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Call the login method
                loginUser();
            }
        });
    }

    private void loginUser() {
        String email = emailField.getText().toString().trim();
        String password = passwordField.getText().toString().trim();

        // Validate email and password fields
        if (TextUtils.isEmpty(email)) {
            emailField.setError("Email is required");
            emailField.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailField.setError("Please enter a valid email");
            emailField.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            passwordField.setError("Password is required");
            passwordField.requestFocus();
            return;
        }

        if (password.length() < 6) {
            passwordField.setError("Password must be at least 6 characters");
            passwordField.requestFocus();
            return;
        }

        // Authenticate with Firebase using email and password
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // Sign-in success, store login status and EN/DSE number in SharedPreferences
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            // Fetch the student ID (EN/DSE number) from Firestore
                            db.collection("students_info")  // Replace with your Firestore collection name
                                    .document(user.getUid())  // Use the UID of the logged-in user
                                    .get()
                                    .addOnSuccessListener(documentSnapshot -> {
                                        if (documentSnapshot.exists()) {
                                            // Assuming your document contains an "endsenumber" field
                                            String studentId = documentSnapshot.getString("enDseNumber");

                                            // Store login status and student ID in SharedPreferences
                                            SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                                            SharedPreferences.Editor editor = preferences.edit();
                                            editor.putBoolean(KEY_IS_LOGGED_IN, true);  // Mark the user as logged in
                                            editor.putString(KEY_STUDENT_ID, studentId);  // Store student ID
                                            editor.apply();

                                            // Redirect to Home_Page
                                            Toast.makeText(Login_Page.this, "Login successful!", Toast.LENGTH_SHORT).show();
                                            Intent intent = new Intent(Login_Page.this, Home_Page.class);
                                            intent.putExtra(KEY_STUDENT_ID, studentId);  // Pass student ID to Home_Page if needed
                                            startActivity(intent);
                                            finish(); // Close the login activity
                                        } else {
                                            Toast.makeText(Login_Page.this, "Student ID not found.", Toast.LENGTH_SHORT).show();
                                        }
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(Login_Page.this, "Error fetching student ID", Toast.LENGTH_SHORT).show();
                                    });
                        }
                    } else {
                        // If sign-in fails, display a message to the user
                        Toast.makeText(Login_Page.this, "Invalid credentials, please try again.", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
