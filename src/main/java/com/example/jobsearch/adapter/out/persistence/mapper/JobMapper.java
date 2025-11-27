package com.example.jobsearch.adapter.out.persistence.mapper;

import com.example.jobsearch.adapter.out.persistence.document.JobDocument;
import com.example.jobsearch.application.dto.request.JobCreateRequest;
import com.example.jobsearch.application.dto.response.JobDto;
import com.example.jobsearch.domain.model.Job;
import com.example.jobsearch.domain.model.Location;
import com.example.jobsearch.domain.model.Salary;
import com.example.jobsearch.domain.model.enums.EmploymentType;
import com.example.jobsearch.domain.model.enums.ExperienceLevel;
import com.example.jobsearch.domain.model.enums.JobCategory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface JobMapper {

    // Document <-> Domain
    @Mapping(target = "employmentType", source = "employmentType", qualifiedByName = "stringToEmploymentType")
    @Mapping(target = "experienceLevel", source = "experienceLevel", qualifiedByName = "stringToExperienceLevel")
    @Mapping(target = "category", source = "category", qualifiedByName = "stringToJobCategory")
    Job documentToDomain(JobDocument document);

    @Mapping(target = "employmentType", source = "employmentType", qualifiedByName = "employmentTypeToString")
    @Mapping(target = "experienceLevel", source = "experienceLevel", qualifiedByName = "experienceLevelToString")
    @Mapping(target = "category", source = "category", qualifiedByName = "jobCategoryToString")
    JobDocument domainToDocument(Job job);

    // Domain <-> DTO
    JobDto domainToDto(Job job);

    // Create Request -> Domain
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "publishedAt", ignore = true)
    @Mapping(target = "active", constant = "true")
    @Mapping(target = "location", source = "location")
    @Mapping(target = "salary", source = "salary")
    Job createRequestToDomain(JobCreateRequest request);

    // Nested mappings
    Location locationDtoToDomain(JobCreateRequest.LocationDto dto);
    Salary salaryDtoToDomain(JobCreateRequest.SalaryDto dto);

    JobDto.LocationDto locationToDto(Location location);
    JobDto.SalaryDto salaryToDto(Salary salary);

    Location documentLocationToDomain(JobDocument.LocationDocument document);
    Salary documentSalaryToDomain(JobDocument.SalaryDocument document);

    JobDocument.LocationDocument domainLocationToDocument(Location location);
    JobDocument.SalaryDocument domainSalaryToDocument(Salary salary);

    // Enum converters
    @Named("stringToEmploymentType")
    default EmploymentType stringToEmploymentType(String value) {
        return value != null ? EmploymentType.valueOf(value) : null;
    }

    @Named("stringToExperienceLevel")
    default ExperienceLevel stringToExperienceLevel(String value) {
        return value != null ? ExperienceLevel.valueOf(value) : null;
    }

    @Named("stringToJobCategory")
    default JobCategory stringToJobCategory(String value) {
        return value != null ? JobCategory.valueOf(value) : null;
    }

    @Named("employmentTypeToString")
    default String employmentTypeToString(EmploymentType value) {
        return value != null ? value.name() : null;
    }

    @Named("experienceLevelToString")
    default String experienceLevelToString(ExperienceLevel value) {
        return value != null ? value.name() : null;
    }

    @Named("jobCategoryToString")
    default String jobCategoryToString(JobCategory value) {
        return value != null ? value.name() : null;
    }
}
