package com.Final.entc_dept_app_student_final;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;

public class Home_Page extends AppCompatActivity {

    // Declare the buttons
    private LinearLayout attendanceButton, messageCenterButton, noticesButton, eventsButton, scheduleButton, anualButton, gallery, feesButton;

    // Declare FirebaseAuth instance
    private FirebaseAuth mAuth;

    // SharedPreferences keys
    private static final String PREFS_NAME = "MyAppPrefs";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_NOTIFICATION_PERMISSION = "notificationPermissionAsked";
    private static final int NOTIFICATION_PERMISSION_CODE = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.home_page);

        // Initialize FirebaseAuth instance
        mAuth = FirebaseAuth.getInstance();

        // Initialize the buttons using their IDs from XML
        attendanceButton = findViewById(R.id.attendanceButton);
        messageCenterButton = findViewById(R.id.messageCenterButton);
        noticesButton = findViewById(R.id.noticesButton);
        eventsButton = findViewById(R.id.eventsButton);
        scheduleButton = findViewById(R.id.scheduleButton);
        anualButton = findViewById(R.id.anualButton);
        feesButton = findViewById(R.id.feesButton);
        gallery = findViewById(R.id.gallary);

        ImageView profileIcon = findViewById(R.id.profileIcon);

        // Request notification permission if not already asked
        checkNotificationPermission();

        // Handle profile icon click to show popup menu
        profileIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create a PopupMenu
                PopupMenu popup = new PopupMenu(Home_Page.this, profileIcon);
                popup.getMenuInflater().inflate(R.menu.profile_menu, popup.getMenu());

                // Handle menu item clicks
                popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                    @Override
                    public boolean onMenuItemClick(MenuItem item) {
                        switch (item.getItemId()) {
                            case R.id.viewProfile:
                                // Navigate to ViewProfile activity
                                Intent viewProfileIntent = new Intent(Home_Page.this, ViewProfile.class);
                                startActivity(viewProfileIntent);
                                return true;
                            case R.id.about:
                                // Navigate to About activity
                                Intent aboutIntent = new Intent(Home_Page.this, About.class);
                                startActivity(aboutIntent);
                                return true;
                            case R.id.logout:
                                // Handle logout logic
                                logoutUser();
                                return true;
                            default:
                                return false;
                        }
                    }
                });

                // Show the popup menu
                popup.show();
            }
        });

        attendanceButton.setOnClickListener(v -> startActivity(new Intent(Home_Page.this, AttendanceActivity.class)));
        noticesButton.setOnClickListener(v -> startActivity(new Intent(Home_Page.this, ViewNoticesActivity.class)));
        scheduleButton.setOnClickListener(v -> startActivity(new Intent(Home_Page.this, TimetableActivity.class)));
        eventsButton.setOnClickListener(v -> startActivity(new Intent(Home_Page.this, ViewEventsActivity.class)));
        messageCenterButton.setOnClickListener(v -> startActivity(new Intent(Home_Page.this, ViewMessagesActivity.class)));
        gallery.setOnClickListener(v -> startActivity(new Intent(Home_Page.this, ViewPhotoActivity.class)));
        anualButton.setOnClickListener(v -> startActivity(new Intent(Home_Page.this, ViewMonthlyActivitiesActivity.class)));
        feesButton.setOnClickListener(v -> startActivity(new Intent(Home_Page.this, FeesActivity.class)));
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
        System.exit(0);
    }

    private void logoutUser() {
        mAuth.signOut();

        SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean(KEY_IS_LOGGED_IN, false);
        editor.apply();

        Toast.makeText(Home_Page.this, "Logged out successfully!", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(Home_Page.this, Login_Page.class));
        finish();
    }

    private void checkNotificationPermission() {
        SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean permissionAsked = preferences.getBoolean(KEY_NOTIFICATION_PERMISSION, false);

        if (!permissionAsked) {
            requestNotificationPermission();
            SharedPreferences.Editor editor = preferences.edit();
            editor.putBoolean(KEY_NOTIFICATION_PERMISSION, true);
            editor.apply();
        }
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIFICATION_PERMISSION_CODE);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == NOTIFICATION_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notification permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Notification permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
