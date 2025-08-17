package com.Final.entc_dept_app_student_final;

public class Message {

    private String teacherId;
    private String studentId;
    private String messageContent;
    private long timestamp;
    private String recipientName; // Name of the recipient (if needed)
    private String senderId;       // ID of the sender
    private String senderName;     // Display name of the sender

    // Required empty constructor for Firestore
    public Message() {}

    public Message(String teacherId, String studentId, String messageContent, long timestamp, String recipientName, String senderId, String senderName) {
        this.teacherId = teacherId;
        this.studentId = studentId;
        this.messageContent = messageContent;
        this.timestamp = timestamp;
        this.recipientName = recipientName;
        this.senderId = senderId;
        this.senderName = senderName;
    }

    // Getters
    public String getTeacherId() {
        return teacherId;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getMessageContent() {
        return messageContent;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public String getSenderId() {
        return senderId;
    }

    public String getSenderName() {
        return senderName;
    }

    // Setters
    public void setTeacherId(String teacherId) {
        this.teacherId = teacherId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public void setMessageContent(String messageContent) {
        this.messageContent = messageContent;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }
}
