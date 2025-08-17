package com.Final.entc_dept_app_student_final;

public class ActivityModel {
    private String title;
    private String description;

    public ActivityModel() {
        // Default constructor required for calls to DataSnapshot.getValue(ActivityModel.class)
    }

    public ActivityModel(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }
}
