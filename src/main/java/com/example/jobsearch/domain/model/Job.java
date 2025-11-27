package com.example.jobsearch.domain.model;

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
public class Job {
    private String id;
    private String title;
    private String description;
    private String companyName;
    private List<String> skills;
    private Location location;
    private Salary salary;
    private EmploymentType employmentType;
    private ExperienceLevel experienceLevel;
    private JobCategory category;
    private LocalDateTime publishedAt;
    private boolean active;
}
