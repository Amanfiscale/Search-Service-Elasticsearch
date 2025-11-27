package com.example.jobsearch.domain.port.in;

import com.example.jobsearch.application.dto.request.JobSearchRequest;
import com.example.jobsearch.application.dto.response.JobSearchResponse;

import java.util.List;

public interface SearchJobsUseCase {
    JobSearchResponse search(JobSearchRequest request);
    List<String> suggest(String prefix, String field, int limit);
}
