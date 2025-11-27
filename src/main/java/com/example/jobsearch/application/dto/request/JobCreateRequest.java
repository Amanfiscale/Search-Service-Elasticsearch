package com.example.jobsearch.application.dto.request;

import com.example.jobsearch.domain.model.enums.EmploymentType;
import com.example.jobsearch.domain.model.enums.ExperienceLevel;
import com.example.jobsearch.domain.model.enums.JobCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobCreateRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    @NotBlank(message = "Description is required")
    @Size(max = 10000, message = "Description must not exceed 10000 characters")
    private String description;

    @NotBlank(message = "Company name is required")
    private String companyName;

    private List<String> skills;

    private LocationDto location;

    private SalaryDto salary;

    @NotNull(message = "Employment type is required")
    private EmploymentType employmentType;

    @NotNull(message = "Experience level is required")
    private ExperienceLevel experienceLevel;

    @NotNull(message = "Category is required")
    private JobCategory category;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LocationDto {
        private String city;
        private String country;
        @Builder.Default
        private boolean remote = false;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SalaryDto {
        private Integer min;
        private Integer max;
        @Builder.Default
        private String currency = "RUB";
    }
}
