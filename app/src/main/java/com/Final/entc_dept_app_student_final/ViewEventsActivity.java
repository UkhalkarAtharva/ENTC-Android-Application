package com.Final.entc_dept_app_student_final;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class ViewEventsActivity extends AppCompatActivity {

    private LinearLayout eventContainer;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_events);

        eventContainer = findViewById(R.id.eventContainer);
        db = FirebaseFirestore.getInstance();

        loadEventsFromFirestore();
    }

    private void loadEventsFromFirestore() {
        db.collection("events").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                for (QueryDocumentSnapshot document : task.getResult()) {
                    String title = document.getString("title");
                    String startDate = document.getString("startDate");
                    String endDate = document.getString("endDate");
                    String description = document.getString("description");

                    addEventToLayout(title, startDate, endDate, description);
                }
            }
        });
    }

    private void addEventToLayout(String title, String startDate, String endDate, String description) {
        // Create a new TextView for the event
        TextView eventView = new TextView(this);
        eventView.setText(title + " (" + startDate + " - " + endDate + ")");
        eventView.setPadding(20, 20, 20, 20);
        eventView.setTextSize(18f);
        eventView.setTextColor(getResources().getColor(R.color.black)); // Set text color

        // Remove background if you don't want any
        // eventView.setBackground(null); // No background

        // Set click listener to show event details in a popup
        eventView.setOnClickListener(view -> showEventDetailsPopup(title, startDate, endDate, description));

        // Add the event TextView to the event container layout
        eventContainer.addView(eventView);
    }

    private void showEventDetailsPopup(String title, String startDate, String endDate, String description) {
        // Display a dialog with detailed information about the event
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(title);
        builder.setMessage("Start Date: " + startDate + "\nEnd Date: " + endDate + "\n\n" + description);
        builder.setPositiveButton("Close", (dialog, id) -> dialog.dismiss());
        builder.create().show();
    }
}
