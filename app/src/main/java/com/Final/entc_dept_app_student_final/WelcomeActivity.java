package com.Final.entc_dept_app_student_final;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class WelcomeActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "MyAppPrefs";  // Name of SharedPreferences
    private static final String KEY_FIRST_RUN = "firstRun";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";

    private TextView textView2;
    private TextView textView3;
    private TextView textView4;
    private Button letsGoButton;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check if the app is opened for the first time
        SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean firstRun = preferences.getBoolean(KEY_FIRST_RUN, true);  // default is true (first run)
        boolean isLoggedIn = preferences.getBoolean(KEY_IS_LOGGED_IN, false);  // default is false (not logged in)

        // If not the first run, and the user is logged in, go directly to HomePageActivity
        if (!firstRun) {
            if (isLoggedIn) {
                Intent intent = new Intent(WelcomeActivity.this, Home_Page.class);
                startActivity(intent);
                finish();
            } else {
                // Otherwise, go to the Login_Page
                Intent intent = new Intent(WelcomeActivity.this, Login_Page.class);
                startActivity(intent);
                finish();
            }
        }

        // If it is the first run, continue to show the Welcome screen
        setContentView(R.layout.welcomeactivity);

        // Initialize TextViews
        textView2 = findViewById(R.id.textView2);
        textView3 = findViewById(R.id.textView3);
        textView4 = findViewById(R.id.textView4);

        // Initialize Button
        letsGoButton = findViewById(R.id.lets_go_btn);

        // Set up button click listener
        letsGoButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Once the user clicks 'Let's Go', mark the first run as false and go to Login_Page
                SharedPreferences.Editor editor = preferences.edit();
                editor.putBoolean(KEY_FIRST_RUN, false);  // Mark first run as completed
                editor.apply();

                Intent intent = new Intent(WelcomeActivity.this, Login_Page.class);
                startActivity(intent);
                finish();
            }
        });
    }
}
