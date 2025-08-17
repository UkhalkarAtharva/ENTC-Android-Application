package com.Final.entc_dept_app_student_final;

import java.util.Objects;

public class Timetable {
    private String examName;
    private String filePath;

    public Timetable(String examName, String filePath) {
        if (examName == null || examName.trim().isEmpty()) {
            throw new IllegalArgumentException("Exam name cannot be null or empty");
        }
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("File path cannot be null or empty");
        }
        this.examName = examName;
        this.filePath = filePath;
    }

    public String getExamName() {
        return examName;
    }

    public String getFilePath() {
        return filePath;
    }

    @Override
    public String toString() {
        return "Timetable{" +
                "examName='" + examName + '\'' +
                ", fileName='" + filePath + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Timetable)) return false;
        Timetable timetable = (Timetable) o;
        return examName.equals(timetable.examName) && filePath.equals(timetable.filePath);
    }

    @Override
    public int hashCode() {
        return Objects.hash(examName, filePath);
    }
}
