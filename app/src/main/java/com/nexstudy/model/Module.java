package com.nexstudy.model;

public class Module {
    private final String id;
    private final String name;
    private final String subtitle;
    private final String tag;
    private final float grade;
    private final int progressPercent;

    public Module(String id, String name, float grade, int progressPercent) {
        this(id, name, "", "", grade, progressPercent);
    }

    public Module(String id, String name, String subtitle, String tag, float grade, int progressPercent) {
        this.id = id;
        this.name = name;
        this.subtitle = subtitle == null ? "" : subtitle;
        this.tag = tag == null ? "" : tag;
        this.grade = grade;
        this.progressPercent = progressPercent;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public String getTag() {
        return tag;
    }

    public float getGrade() {
        return grade;
    }

    public int getProgressPercent() {
        return progressPercent;
    }
}
