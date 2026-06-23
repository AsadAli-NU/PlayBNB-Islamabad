package com.playbnb.domain;

import java.time.LocalDateTime;

public class Notification {
    private int notificationId;
    private int recipientId;
    private String recipientRole; // PLAYER / HOST / ADMIN
    private String message;
    private LocalDateTime sentAt;
    private boolean isRead;

    public Notification() {}
    public Notification(int recipientId, String role, String message) {
        this.recipientId = recipientId;
        this.recipientRole = role;
        this.message = message;
        this.sentAt = LocalDateTime.now();
    }

    public int getNotificationId() { return notificationId; }
    public void setNotificationId(int id) { this.notificationId = id; }
    public int getRecipientId() { return recipientId; }
    public void setRecipientId(int r) { this.recipientId = r; }
    public String getRecipientRole() { return recipientRole; }
    public void setRecipientRole(String r) { this.recipientRole = r; }
    public String getMessage() { return message; }
    public void setMessage(String m) { this.message = m; }
    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime t) { this.sentAt = t; }
    public boolean isRead() { return isRead; }
    public void setRead(boolean r) { this.isRead = r; }
}
