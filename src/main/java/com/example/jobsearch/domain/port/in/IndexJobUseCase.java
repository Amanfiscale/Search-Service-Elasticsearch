package com.example.jobsearch.domain.port.in;

import com.example.jobsearch.application.dto.request.JobCreateRequest;
import com.example.jobsearch.application.dto.response.JobDto;

import java.util.Optional;

public interface IndexJobUseCase {
    JobDto index(JobCreateRequest request);
    JobDto update(String id, JobCreateRequest request);
    void delete(String id);
    Optional<JobDto> findById(String id);
}
