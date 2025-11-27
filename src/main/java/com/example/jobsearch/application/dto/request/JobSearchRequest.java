package com.example.jobsearch.application.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
public class JobSearchRequest {

    @Size(max = 500, message = "Query must not exceed 500 characters")
    private String query;

    private List<String> skills;
    private List<String> experienceLevels;
    private List<String> employmentTypes;
    private List<String> cities;
    private Boolean remoteOnly;
    private Integer salaryMin;
    private Integer salaryMax;

    @Min(value = 0, message = "Page must be non-negative")
    @Builder.Default
    private Integer page = 0;

    @Min(value = 1, message = "Size must be at least 1")
    @Max(value = 100, message = "Size must not exceed 100")
    @Builder.Default
    private Integer size = 20;

    @Builder.Default
    private String sortBy = "publishedAt";

    @Builder.Default
    private String sortDirection = "DESC";
}
