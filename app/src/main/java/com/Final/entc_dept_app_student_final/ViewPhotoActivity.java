package com.Final.entc_dept_app_student_final;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class ViewPhotoActivity extends AppCompatActivity {

    private LinearLayout eventContainer;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_events_photos);

        eventContainer = findViewById(R.id.eventContainer);
        db = FirebaseFirestore.getInstance();

        loadEventsFromFirestore();
    }

    private void loadEventsFromFirestore() {
        db.collection("photos").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                for (QueryDocumentSnapshot document : task.getResult()) {
                    String name = document.getString("name");
                    String startDate = document.getString("startDate");
                    String endDate = document.getString("endDate");
                    String description = document.getString("description");
                    String driveLink = document.getString("driveLink");

                    addEventToLayout(name, startDate, endDate, description, driveLink);
                }
            }
        });
    }

    private void addEventToLayout(String name, String startDate, String endDate, String description, String driveLink) {
        LinearLayout eventLayout = new LinearLayout(this);
        eventLayout.setOrientation(LinearLayout.VERTICAL);
        eventLayout.setPadding(16, 16, 16, 16);

        TextView eventName = new TextView(this);
        eventName.setText("Event: " + name);
        eventName.setTextSize(18f);
        eventLayout.addView(eventName);

        TextView eventDates = new TextView(this);
        eventDates.setText("Dates: " + startDate + " - " + endDate);
        eventLayout.addView(eventDates);

        TextView eventDesc = new TextView(this);
        eventDesc.setText("Description: " + description);
        eventLayout.addView(eventDesc);

        Button viewPhotosButton = new Button(this);
        viewPhotosButton.setText("View Event Photos");
        viewPhotosButton.setOnClickListener(v -> openDriveLink(driveLink));
        eventLayout.addView(viewPhotosButton);

        eventContainer.addView(eventLayout);
    }

    private void openDriveLink(String driveLink) {
        Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(driveLink));
        startActivity(browserIntent);
    }
}
