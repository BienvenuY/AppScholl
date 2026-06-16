package com.nexstudy.model;

public class AppNotification {
    private final String id;
    private final String title;
    private final String preview;
    private final String body;
    private final String timeLabel;
    private final String iconType;
    private final String target;
    private boolean read;

    public AppNotification(
            String id,
            String title,
            String preview,
            String body,
            String timeLabel,
            String iconType,
            String target,
            boolean read) {
        this.id = id;
        this.title = title;
        this.preview = preview;
        this.body = body;
        this.timeLabel = timeLabel;
        this.iconType = iconType;
        this.target = target;
        this.read = read;
    }

    public static AppNotification fromMap(java.util.Map<String, Object> map) {
        boolean read = Boolean.TRUE.equals(map.get("read"));
        return new AppNotification(
                str(map.get("id")),
                str(map.get("title")),
                str(map.get("preview")),
                str(map.get("body")),
                str(map.get("timeLabel")),
                str(map.get("iconType")),
                str(map.get("target")),
                read);
    }

    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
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

    public String getTarget() {
        return target;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }
}
