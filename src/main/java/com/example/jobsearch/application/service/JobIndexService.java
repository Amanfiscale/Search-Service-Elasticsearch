package com.example.jobsearch.application.service;

import com.example.jobsearch.adapter.out.persistence.mapper.JobMapper;
import com.example.jobsearch.application.dto.request.JobCreateRequest;
import com.example.jobsearch.application.dto.response.JobDto;
import com.example.jobsearch.domain.model.Job;
import com.example.jobsearch.domain.port.in.IndexJobUseCase;
import com.example.jobsearch.domain.port.out.JobSearchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobIndexService implements IndexJobUseCase {

    private final JobSearchRepository jobSearchRepository;
    private final JobMapper jobMapper;

    @Override
    public JobDto index(JobCreateRequest request) {
        Job job = jobMapper.createRequestToDomain(request);
        job.setId(UUID.randomUUID().toString());
        job.setPublishedAt(LocalDateTime.now());
        job.setActive(true);

        log.info("Indexing new job: {}", job.getTitle());

        Job saved = jobSearchRepository.save(job);
        return jobMapper.domainToDto(saved);
    }

    @Override
    public JobDto update(String id, JobCreateRequest request) {
        Job existingJob = jobSearchRepository.findById(id)
                .orElseThrow(() -> new JobNotFoundException("Job not found with id: " + id));

        Job updatedJob = jobMapper.createRequestToDomain(request);
        updatedJob.setId(id);
        updatedJob.setPublishedAt(existingJob.getPublishedAt());
        updatedJob.setActive(existingJob.isActive());

        log.info("Updating job: {}", id);

        Job saved = jobSearchRepository.save(updatedJob);
        return jobMapper.domainToDto(saved);
    }

    @Override
    public void delete(String id) {
        log.info("Deleting job: {}", id);
        jobSearchRepository.deleteById(id);
    }

    @Override
    public Optional<JobDto> findById(String id) {
        return jobSearchRepository.findById(id)
                .map(jobMapper::domainToDto);
    }

    public static class JobNotFoundException extends RuntimeException {
        public JobNotFoundException(String message) {
            super(message);
        }
    }
}
