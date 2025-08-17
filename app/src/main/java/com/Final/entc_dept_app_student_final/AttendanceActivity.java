package com.Final.entc_dept_app_student_final;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.CalendarView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.Locale;

public class AttendanceActivity extends AppCompatActivity {

    private CalendarView calendarView;
    private TextView attendanceStatusTextView;
    private FirebaseFirestore db;
    private String enDseNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance);

        // Initialize UI elements
        calendarView = findViewById(R.id.calendarView);
        attendanceStatusTextView = findViewById(R.id.attendanceStatusTextView);
        db = FirebaseFirestore.getInstance();

//        // Get enDseNumber from SharedPreferences or fetch from Firestore
//        enDseNumber = getEnDseNumberFromSharedPrefs();

        if (enDseNumber == null) {
            // Fetch enDseNumber from Firestore if not found in SharedPreferences
            fetchEnDseNumberFromFirestore();
        } else {
            // If enDseNumber is available, set up the CalendarView listener
            setupCalendarListener();
        }
    }

    // Fetch enDseNumber from SharedPreferences (locally stored data)
//    private String getEnDseNumberFromSharedPrefs() {
//        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
//        return sharedPreferences.getString("enDseNumber", null);
//    }

    // Fetch enDseNumber from Firestore if not available in SharedPreferences
    private void fetchEnDseNumberFromFirestore() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        db.collection("students_info").document(userId).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                enDseNumber = task.getResult().getString("enDseNumber");

                if (enDseNumber != null) {
                    // Save enDseNumber to SharedPreferences for future use
                    saveEnDseNumberToSharedPrefs(enDseNumber);

                    // Set up CalendarView listener once enDseNumber is available
                    setupCalendarListener();
                } else {
                    attendanceStatusTextView.setText("enDseNumber not found in user profile.");
                }
            } else {
                attendanceStatusTextView.setText("Error fetching enDseNumber from Firestore.");
            }
        });
    }

    // Save enDseNumber to SharedPreferences for future access
    private void saveEnDseNumberToSharedPrefs(String enDseNumber) {
        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("enDseNumber", enDseNumber);
        editor.apply(); // Apply changes
    }

    // Set up the CalendarView listener to fetch attendance for the selected date
    private void setupCalendarListener() {
        calendarView.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
            @Override
            public void onSelectedDayChange(@NonNull CalendarView view, int year, int month, int dayOfMonth) {
                String selectedDate = formatDate(year, month, dayOfMonth);
                fetchAttendanceForDate(selectedDate);
            }
        });
    }

    // Format date as dd/MM/yyyy
    private String formatDate(int year, int month, int day) {
        return String.format(Locale.getDefault(), "%02d/%02d/%04d", day, month + 1, year);
    }

    // Fetch attendance records from Firestore for the specified date
    private void fetchAttendanceForDate(String date) {
        if (enDseNumber == null) {
            attendanceStatusTextView.setText("No enDseNumber available.");
            return;
        }

        // Log the values before fetching
        Log.d("AttendanceActivity", "Fetching attendance for enDseNumber: " + enDseNumber + " and date: " + date);

        db.collection("attendance")
                .whereEqualTo("enDseNumber", enDseNumber)
                .whereEqualTo("attendanceDate", date)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        StringBuilder statusBuilder = new StringBuilder();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String subject = document.getString("subject");
                            String timeSlotStart = document.getString("timeSlotStart");
                            String timeSlotEnd = document.getString("timeSlotEnd");
                            String attendanceStatus = document.getString("attendanceStatus");

                            statusBuilder.append("Subject: ").append(subject).append("\n")
                                    .append("Time: ").append(timeSlotStart).append(" - ").append(timeSlotEnd).append("\n")
                                    .append("Status: ").append(attendanceStatus).append("\n\n");
                        }
                        if (statusBuilder.length() > 0) {
                            attendanceStatusTextView.setText(statusBuilder.toString());
                        } else {
                            attendanceStatusTextView.setText("No attendance record for this date.");
                        }
                    } else {
                        attendanceStatusTextView.setText("Error fetching attendance: " + task.getException().getMessage());
                    }
                });
    }
}
