package com.Final.entc_dept_app_student_final;

import android.Manifest;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.util.List;

import javax.net.ssl.HttpsURLConnection;

public class TimetableAdapter extends RecyclerView.Adapter<TimetableViewHolder> {
    private final List<Timetable> timetableList;
    private final Context context;

    public TimetableAdapter(List<Timetable> timetableList, Context context) {
        this.timetableList = timetableList;
        this.context = context;
    }

    @NonNull
    @Override
    public TimetableViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.timetable_item, parent, false);
        return new TimetableViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TimetableViewHolder holder, int position) {
        Timetable timetable = timetableList.get(position);

        // Set the exam name text
        holder.examNameTextView.setText(timetable.getExamName());

        // Handle download button click
        holder.downloadButton.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(context, "Please grant storage permission to download the file.", Toast.LENGTH_SHORT).show();
                    // You might want to add a permission request here
                    return;
                }
            }
            // Trigger file download
            downloadFile(timetable.getFilePath(), timetable.getExamName() + ".pdf");
        });
    }

    @Override
    public int getItemCount() {
        return timetableList.size();
    }

    // File download method
    private void downloadFile(String urlStr, String fileName) {
        new Thread(() -> {
            try {
                // Connect to the URL
                URL url = new URL(urlStr);
                HttpsURLConnection connection = (HttpsURLConnection) url.openConnection();
                connection.connect();

                // Check if the connection was successful
                if (connection.getResponseCode() != HttpsURLConnection.HTTP_OK) {
                    throw new Exception("Server returned HTTP " + connection.getResponseCode() + ": " + connection.getResponseMessage());
                }

                // Input stream for the file download
                InputStream inputStream = connection.getInputStream();

                // Handle file saving based on Android version
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    // Scoped storage on Android 10+
                    saveFileScopedStorage(inputStream, fileName);
                } else {
                    // External storage for Android below version 10
                    saveFileExternalStorage(inputStream, fileName);
                }

                inputStream.close();

                // Notify user of successful download
                ((TimetableActivity) context).runOnUiThread(() ->
                        Toast.makeText(context, "Download complete: " + fileName, Toast.LENGTH_LONG).show()
                );

            } catch (Exception e) {
                e.printStackTrace();
                ((TimetableActivity) context).runOnUiThread(() ->
                        Toast.makeText(context, "Download failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
            }
        }).start();
    }

    // Scoped storage (Android 10+)
    private void saveFileScopedStorage(InputStream inputStream, String fileName) throws Exception {
        ContentValues contentValues = new ContentValues();
        contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
        contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf");
        contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

        // Get content resolver and write file to Downloads folder
        OutputStream outputStream = context.getContentResolver().openOutputStream(
                context.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
        );

        if (outputStream != null) {
            writeToStream(inputStream, outputStream);
        } else {
            throw new Exception("Failed to open output stream for writing");
        }
    }

    // External storage (Android versions below 10)
    private void saveFileExternalStorage(InputStream inputStream, String fileName) throws Exception {
        File storageDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (!storageDir.exists() && !storageDir.mkdirs()) {
            throw new Exception("Failed to create directory for downloads");
        }

        File file = new File(storageDir, fileName.replaceAll("[^a-zA-Z0-9.]", "_"));
        FileOutputStream fileOutputStream = new FileOutputStream(file);
        writeToStream(inputStream, fileOutputStream);
    }

    // Writing the downloaded file to the specified output stream
    private void writeToStream(InputStream inputStream, OutputStream outputStream) throws Exception {
        byte[] buffer = new byte[1024];
        int bytesRead;
        while ((bytesRead = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, bytesRead);
        }
        outputStream.flush();
        outputStream.close();
    }
}
