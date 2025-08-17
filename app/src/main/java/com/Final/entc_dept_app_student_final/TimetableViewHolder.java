package com.Final.entc_dept_app_student_final;

import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class TimetableViewHolder extends RecyclerView.ViewHolder {
    public TextView examNameTextView;
    public Button downloadButton;

    // Constructor for initializing views in each item of the RecyclerView
    public TimetableViewHolder(@NonNull View itemView) {
        super(itemView);

        // Bind the views to the variables
        examNameTextView = itemView.findViewById(R.id.exam_name_text_view);
        downloadButton = itemView.findViewById(R.id.download_button);
    }
}
