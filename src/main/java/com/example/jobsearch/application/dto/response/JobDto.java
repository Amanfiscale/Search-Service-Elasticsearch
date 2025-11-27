package com.example.jobsearch.application.dto.response;

import com.example.jobsearch.domain.model.enums.EmploymentType;
import com.example.jobsearch.domain.model.enums.ExperienceLevel;
import com.example.jobsearch.domain.model.enums.JobCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobDto {
    private String id;
    private String title;
    private String description;
    private String companyName;
    private List<String> skills;
    private LocationDto location;
    private SalaryDto salary;
    private EmploymentType employmentType;
    private ExperienceLevel experienceLevel;
    private JobCategory category;
    private LocalDateTime publishedAt;
    private boolean active;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LocationDto {
        private String city;
        private String country;
        private boolean remote;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SalaryDto {
        private Integer min;
        private Integer max;
        private String currency;
    }
}
