package com.Final.entc_dept_app_student_final;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ViewMessagesActivity extends AppCompatActivity {

    private ListView messageListView;
    private FirebaseFirestore db;
    private List<Message> messageList;
    private MessageAdapter messageAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_messages);

        messageListView = findViewById(R.id.messageListView);
        db = FirebaseFirestore.getInstance();
        messageList = new ArrayList<>();
        messageAdapter = new MessageAdapter(this, messageList);
        messageListView.setAdapter(messageAdapter);

        loadMessages();

        messageListView.setOnItemClickListener((parent, view, position, id) -> {
            Message selectedMessage = messageList.get(position);
            showMessagePopup(selectedMessage);
        });
    }

    private void loadMessages() {
        String userUid = FirebaseAuth.getInstance().getCurrentUser() != null ?
                FirebaseAuth.getInstance().getCurrentUser().getUid() : null;

        if (userUid == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("students_info").document(userUid).collection("userMessages")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    messageList.clear();
                    if (!queryDocumentSnapshots.isEmpty()) {
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            String senderId = document.getString("senderId");
                            String messageContent = document.getString("messageContent");
                            long timestamp = document.getLong("timestamp") != null ? document.getLong("timestamp") : 0;

                            // Create a message object temporarily with the necessary details
                            Message message = new Message();
                            message.setStudentId(userUid);
                            message.setMessageContent(messageContent);
                            message.setTimestamp(timestamp);
                            message.setSenderId(senderId); // Store the sender ID for later use

                            // Fetch the sender's name from the teacher_info collection
                            fetchSenderName(senderId, message);
                        }
                    } else {
                        Log.d("ViewMessagesActivity", "No messages found for user ID: " + userUid);
                        Toast.makeText(ViewMessagesActivity.this, "No messages found", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("ViewMessagesActivity", "Error fetching messages", e);
                    Toast.makeText(ViewMessagesActivity.this, "Error fetching messages", Toast.LENGTH_SHORT).show();
                });
    }

    private void fetchSenderName(String senderId, Message message) {
        db.collection("teacher_info").document(senderId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        // Get the teacher's name from the document
                        String teacherName = documentSnapshot.getString("fullName"); // Assuming 'name' is the field for the teacher's name
                        if (teacherName != null) {
                            message.setSenderName("From: " + teacherName); // Set the sender name
                        } else {
                            message.setSenderName("Unknown Sender"); // Fallback if the name is null
                        }
                    } else {
                        message.setSenderName("Unknown Sender"); // If the document doesn't exist
                    }
                    addMessageToList(message); // Add message to the list after fetching the name
                })
                .addOnFailureListener(e -> {
                    Log.e("ViewMessagesActivity", "Error fetching sender name", e);
                    message.setSenderName("Unknown Sender"); // Handle error
                    addMessageToList(message); // Still add the message
                });
    }

    private void addMessageToList(Message message) {
        messageList.add(message);
        messageAdapter.notifyDataSetChanged();
    }

    private void showMessagePopup(Message message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(message.getSenderName());
        builder.setMessage(message.getMessageContent());

        builder.setPositiveButton("OK", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();
    }
}
