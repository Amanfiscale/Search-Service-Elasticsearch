package com.example.jobsearch.application.service;

import com.example.jobsearch.adapter.out.persistence.mapper.JobMapper;
import com.example.jobsearch.application.dto.request.JobSearchRequest;
import com.example.jobsearch.application.dto.response.JobDto;
import com.example.jobsearch.application.dto.response.JobSearchResponse;
import com.example.jobsearch.domain.model.Job;
import com.example.jobsearch.domain.port.in.SearchJobsUseCase;
import com.example.jobsearch.domain.port.out.JobSearchRepository;
import com.example.jobsearch.domain.port.out.JobSearchRepository.JobSearchFilters;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobSearchService implements SearchJobsUseCase {

    private final JobSearchRepository jobSearchRepository;
    private final JobMapper jobMapper;

    @Override
    public JobSearchResponse search(JobSearchRequest request) {
        long startTime = System.currentTimeMillis();

        Pageable pageable = PageRequest.of(
                request.getPage() != null ? request.getPage() : 0,
                request.getSize() != null ? request.getSize() : 20
        );

        JobSearchFilters filters = buildFilters(request);

        log.debug("Searching jobs with query: '{}', filters: {}", request.getQuery(), filters);

        Page<Job> jobPage = jobSearchRepository.search(request.getQuery(), filters, pageable);

        List<JobDto> jobDtos = jobPage.getContent().stream()
                .map(jobMapper::domainToDto)
                .toList();

        long took = System.currentTimeMillis() - startTime;

        return JobSearchResponse.builder()
                .jobs(jobDtos)
                .totalHits(jobPage.getTotalElements())
                .page(jobPage.getNumber())
                .size(jobPage.getSize())
                .totalPages(jobPage.getTotalPages())
                .took(took)
                .build();
    }

    @Override
    public List<String> suggest(String prefix, String field, int limit) {
        log.debug("Getting suggestions for prefix='{}', field='{}', limit={}", prefix, field, limit);
        return jobSearchRepository.suggest(prefix, field, limit);
    }

    private JobSearchFilters buildFilters(JobSearchRequest request) {
        return new JobSearchFilters(
                request.getSkills(),
                request.getExperienceLevels(),
                request.getEmploymentTypes(),
                request.getCities(),
                request.getRemoteOnly(),
                request.getSalaryMin(),
                request.getSalaryMax()
        );
    }
}
