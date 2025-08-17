package com.Final.entc_dept_app_student_final;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class MessageAdapter extends ArrayAdapter<Message> {

    private Context context;
    private List<Message> messages;

    public MessageAdapter(Context context, List<Message> messages) {
        super(context, 0, messages);
        this.context = context;
        this.messages = messages;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.message_item, parent, false);
        }

        Message message = messages.get(position);

        TextView senderNameTextView = convertView.findViewById(R.id.senderNameTextView);
        TextView messageContentTextView = convertView.findViewById(R.id.messageContent);
        TextView messageTimestampTextView = convertView.findViewById(R.id.messageTimestamp);

        // Display the sender's name or "Unknown Sender" if null
        if (message.getSenderId() != null && !message.getSenderId().isEmpty()) {
            senderNameTextView.setText(message.getSenderName() != null ? message.getSenderName() : "Unknown Sender");
        } else {
            senderNameTextView.setText("Unknown Sender");
        }

        // Display the message content
        if (message.getMessageContent() != null) {
            messageContentTextView.setText(message.getMessageContent());
        } else {
            messageContentTextView.setText("No Content");
        }

        // Format and display the timestamp
        if (message.getTimestamp() != 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            messageTimestampTextView.setText(sdf.format(message.getTimestamp()));
        } else {
            messageTimestampTextView.setText("Unknown Time");
        }

        return convertView;
    }
}
