package com.example.jobsearch.domain.model.enums;

public enum JobCategory {
    IT("IT и разработка"),
    MARKETING("Маркетинг"),
    FINANCE("Финансы"),
    HR("HR и рекрутинг"),
    DESIGN("Дизайн"),
    SALES("Продажи"),
    MANAGEMENT("Менеджмент"),
    ANALYTICS("Аналитика"),
    SUPPORT("Поддержка"),
    OTHER("Другое");

    private final String displayName;

    JobCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
