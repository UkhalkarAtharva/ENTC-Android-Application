package com.Final.entc_dept_app_student_final;

import android.Manifest;
import android.app.AlertDialog;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.messaging.FirebaseMessaging;

public class ViewNoticesActivity extends AppCompatActivity {

    private LinearLayout noticeContainer;
    private TextView noNoticesText;
    private FirebaseFirestore firestore;
    private static final int NOTIFICATION_PERMISSION_CODE = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_notices);

        noticeContainer = findViewById(R.id.noticeContaine);
        noNoticesText = findViewById(R.id.noNoticesText);

        firestore = FirebaseFirestore.getInstance();

        // Request notification permission
        requestNotificationPermission();

        loadNoticesFromFirestore();

        // Subscribe to topic to receive notifications
        FirebaseMessaging.getInstance().subscribeToTopic("students")
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        System.out.println("Subscribed to student notices!");
                    }
                });
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                // Show explanation if needed
                if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.POST_NOTIFICATIONS)) {
                    new AlertDialog.Builder(this)
                            .setTitle("Notification Permission Required")
                            .setMessage("This app needs notification permissions to alert you about important notices.")
                            .setPositiveButton("Allow", (dialog, which) -> {
                                ActivityCompat.requestPermissions(this,
                                        new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIFICATION_PERMISSION_CODE);
                            })
                            .setNegativeButton("Deny", (dialog, which) -> {
                                System.out.println("Notification permission denied by user.");
                            })
                            .create()
                            .show();
                } else {
                    // Directly request permission if no explanation needed
                    ActivityCompat.requestPermissions(this,
                            new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIFICATION_PERMISSION_CODE);
                }
            }
        }
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == NOTIFICATION_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                System.out.println("Notification permission granted");
            } else {
                System.out.println("Notification permission denied");
            }
        }
    }

    private void loadNoticesFromFirestore() {
        firestore.collection("notices").get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
            @Override
            public void onComplete(@NonNull Task<QuerySnapshot> task) {
                if (task.isSuccessful() && !task.getResult().isEmpty()) {
                    for (DocumentSnapshot document : task.getResult().getDocuments()) {
                        String title = document.getString("title");
                        String description = document.getString("description");
                        String date = document.getString("date");

                        addNoticeToLayout(title, description, date);
                    }
                } else {
                    noNoticesText.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    private void addNoticeToLayout(String title, String description, String date) {
        TextView noticeTextView = new TextView(this);
        noticeTextView.setText(title + "\n" + date);
        noticeTextView.setPadding(16, 16, 16, 16);
        noticeTextView.setBackgroundResource(R.drawable.custom_edittext);
        noticeTextView.setTextSize(16);
        noticeTextView.setTextColor(getResources().getColor(R.color.black));
        noticeTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showNoticeDetails(title, description, date);
            }
        });

        noticeContainer.addView(noticeTextView);
    }

    private void showNoticeDetails(String title, String description, String date) {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(this);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_notice_details, null);
        dialogBuilder.setView(dialogView);

        TextView titleTextView = dialogView.findViewById(R.id.fullNoticeTitle);
        TextView dateTextView = dialogView.findViewById(R.id.fullNoticeDate);
        TextView descriptionTextView = dialogView.findViewById(R.id.fullNoticeDescription);

        titleTextView.setText(title);
        dateTextView.setText(date);
        descriptionTextView.setText(description);

        AlertDialog alertDialog = dialogBuilder.create();
        alertDialog.show();
    }
}
