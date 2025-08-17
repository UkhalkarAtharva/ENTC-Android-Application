package com.Final.entc_dept_app_student_final;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ViewMonthlyActivitiesActivity extends AppCompatActivity {

    private Spinner monthSpinner;
    private RecyclerView activitiesRecyclerView;
    private FirebaseFirestore db;
    private List<ActivityModel> activitiesList;
    private ActivitiesAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_monthly_activities);

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();

        // Initialize UI components
        monthSpinner = findViewById(R.id.monthSpinner);
        activitiesRecyclerView = findViewById(R.id.activitiesRecyclerView);
        activitiesList = new ArrayList<>();
        adapter = new ActivitiesAdapter(activitiesList);

        // Set up RecyclerView
        activitiesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        activitiesRecyclerView.setAdapter(adapter);

        // Set a listener on the spinner to load activities for the selected month
        monthSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedMonth = monthSpinner.getSelectedItem().toString();
                loadActivities(selectedMonth);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                activitiesList.clear();
                adapter.notifyDataSetChanged();
            }
        });
    }

    private void loadActivities(String month) {
        activitiesList.clear();
        db.collection("AnnualPlanner").document(month).collection("Activities")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String title = document.getString("title");
                            String description = document.getString("description");
                            activitiesList.add(new ActivityModel(title, description));
                        }
                        adapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(ViewMonthlyActivitiesActivity.this, "Error loading activities", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
