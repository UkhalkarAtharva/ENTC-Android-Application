package com.Final.entc_dept_app_student_final;

import android.app.DownloadManager;
import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class TimetableActivity extends AppCompatActivity {

    private ListView timetableListView;
    private ProgressBar progressBar;
    private FirebaseFirestore db;
    private ArrayAdapter<String> adapter;
    private ArrayList<String> timetableList;
    private Map<String, String> downloadUrls; // To store file URLs by name

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_timetable);

        timetableListView = findViewById(R.id.timetableListView);
        progressBar = findViewById(R.id.progressBar);
        db = FirebaseFirestore.getInstance();

        timetableList = new ArrayList<>();
        downloadUrls = new HashMap<>();

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, timetableList);
        timetableListView.setAdapter(adapter);

        // Load timetable data from Firestore
        loadTimetables();

        // Handle list item click to download/view timetable
        timetableListView.setOnItemClickListener((parent, view, position, id) -> {
            String fileName = timetableList.get(position);
            String fileUrl = downloadUrls.get(fileName);

            if (fileUrl != null) {
                downloadFile(fileName, fileUrl);
            } else {
                Toast.makeText(this, "Error: Unable to download file", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadTimetables() {
        progressBar.setVisibility(View.VISIBLE);
        db.collection("timetables")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot querySnapshot = task.getResult();
                        if (querySnapshot != null) {
                            for (DocumentSnapshot document : querySnapshot) {
                                String examName = document.getString("examName");
                                String downloadUrl = document.getString("downloadUrl");
                                if (examName != null && downloadUrl != null) {
                                    timetableList.add(examName);
                                    downloadUrls.put(examName, downloadUrl);
                                }
                            }
                            adapter.notifyDataSetChanged();
                        }
                    } else {
                        Toast.makeText(this, "Failed to load timetables", Toast.LENGTH_SHORT).show();
                    }
                    progressBar.setVisibility(View.GONE);
                });
    }

    private void downloadFile(String fileName, String fileUrl) {
        DownloadManager downloadManager = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
        Uri uri = Uri.parse(fileUrl);
        DownloadManager.Request request = new DownloadManager.Request(uri);
        request.setTitle(fileName);
        request.setDescription("Downloading timetable");
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName + ".pdf"); // Save in Downloads directory

        if (downloadManager != null) {
            downloadManager.enqueue(request);
            Toast.makeText(this, "Download started", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Error: Download manager unavailable", Toast.LENGTH_SHORT).show();
        }
    }
}
