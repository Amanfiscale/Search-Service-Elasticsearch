package com.example.jobsearch.domain.model.enums;

public enum EmploymentType {
    FULL_TIME("Полная занятость"),
    PART_TIME("Частичная занятость"),
    CONTRACT("Контракт"),
    INTERNSHIP("Стажировка"),
    FREELANCE("Фриланс");

    private final String displayName;

    EmploymentType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
