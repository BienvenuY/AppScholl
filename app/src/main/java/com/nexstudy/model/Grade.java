package com.nexstudy.model;

public class Grade {
    private String moduleId;
    private String assessmentLabel;
    private float value;
    private float coefficient;

    public Grade(String moduleId, String assessmentLabel, float value, float coefficient) {
        this.moduleId = moduleId;
        this.assessmentLabel = assessmentLabel;
        this.value = value;
        this.coefficient = coefficient;
    }

    public String getModuleId() {
        return moduleId;
    }

    public String getAssessmentLabel() {
        return assessmentLabel;
    }

    public float getValue() {
        return value;
    }

    public float getCoefficient() {
        return coefficient;
    }
}
