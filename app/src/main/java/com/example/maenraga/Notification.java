package com.example.maenraga;

public class Notification {
    private int id;
    private int userId;
    private String type;
    private String message;
    private int refId;
    private int isRead;
    private String createdAt;

    public Notification(int id, int userId, String type, String message, int refId, int isRead, String createdAt) {
        this.id = id;
        this.userId = userId;
        this.type = type;
        this.message = message;
        this.refId = refId;
        this.isRead = isRead;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public String getType() { return type; }
    public String getMessage() { return message; }
    public int getRefId() { return refId; }
    public boolean isRead() { return isRead == 1; }
    public String getCreatedAt() { return createdAt; }

    // Setter
    public void setRead(boolean read) {
        this.isRead = read ? 1 : 0;
    }
}