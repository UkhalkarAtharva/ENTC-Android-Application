package com.Final.entc_dept_app_student_final;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Check if the user is currently logged in
        FirebaseUser currentUser = mAuth.getCurrentUser();

        // SharedPreferences to check if the app is opened for the first time
        SharedPreferences sharedPreferences = getSharedPreferences("AppPreferences", MODE_PRIVATE);
        boolean isFirstRun = sharedPreferences.getBoolean("isFirstRun", true);



        if (isFirstRun) {
            // First time the app is opened, show the welcome page
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean("isFirstRun", false);
            editor.apply();

            // Start the Welcome activity
            Intent intent = new Intent(MainActivity.this, WelcomeActivity.class);
            startActivity(intent);
            finish();
        } else if (currentUser != null) {
            // User is already logged in, redirect to the Home page
            Intent intent = new Intent(MainActivity.this, Home_Page.class);
            startActivity(intent);
            finish();
        } else {
            // User is not logged in, redirect to the Login page
            Intent intent = new Intent(MainActivity.this, Login_Page.class);
            startActivity(intent);
            finish();
        }
    }
}
