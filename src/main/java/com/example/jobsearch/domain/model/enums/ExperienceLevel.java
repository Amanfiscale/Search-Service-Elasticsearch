package com.example.jobsearch.domain.model.enums;

public enum ExperienceLevel {
    INTERN("Стажер"),
    JUNIOR("Junior"),
    MIDDLE("Middle"),
    SENIOR("Senior"),
    LEAD("Lead"),
    PRINCIPAL("Principal");

    private final String displayName;

    ExperienceLevel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
