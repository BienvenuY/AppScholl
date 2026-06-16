package com.nexstudy.model;

public class Absence {
    private String moduleId;
    private int usedHours;
    private int maxHours;
    private boolean warning;

    public Absence(String moduleId, int usedHours, int maxHours, boolean warning) {
        this.moduleId = moduleId;
        this.usedHours = usedHours;
        this.maxHours = maxHours;
        this.warning = warning;
    }

    public String getModuleId() {
        return moduleId;
    }

    public int getUsedHours() {
        return usedHours;
    }

    public int getMaxHours() {
        return maxHours;
    }

    public boolean isWarning() {
        return warning;
    }
}
