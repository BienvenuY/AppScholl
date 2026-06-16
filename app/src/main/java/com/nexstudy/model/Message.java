package com.nexstudy.model;

public class Message {
    private final String id;
    private final String sender;
    private final String subject;
    private final String preview;
    private final String body;
    private final String timeLabel;
    private final String iconType;
    private final String status;
    private final int unreadCount;
    private final boolean alertBadge;

    public Message(
            String id,
            String sender,
            String subject,
            String preview,
            String body,
            String timeLabel,
            String iconType,
            String status,
            int unreadCount,
            boolean alertBadge) {
        this.id = id;
        this.sender = sender;
        this.subject = subject;
        this.preview = preview;
        this.body = body;
        this.timeLabel = timeLabel;
        this.iconType = iconType;
        this.status = status;
        this.unreadCount = unreadCount;
        this.alertBadge = alertBadge;
    }

    public String getId() {
        return id;
    }

    public String getSender() {
        return sender;
    }

    public String getSubject() {
        return subject;
    }

    public String getPreview() {
        return preview;
    }

    public String getBody() {
        return body;
    }

    public String getTimeLabel() {
        return timeLabel;
    }

    public String getIconType() {
        return iconType;
    }

    public String getStatus() {
        return status;
    }

    public int getUnreadCount() {
        return unreadCount;
    }

    public boolean isAlertBadge() {
        return alertBadge;
    }
}
