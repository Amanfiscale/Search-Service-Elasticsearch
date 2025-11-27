package com.example.jobsearch.domain.port.out;

import com.example.jobsearch.domain.model.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface JobSearchRepository {

    Page<Job> search(String query, JobSearchFilters filters, Pageable pageable);

    Optional<Job> findById(String id);

    Job save(Job job);

    void deleteById(String id);

    List<String> suggest(String prefix, String field, int limit);

    record JobSearchFilters(
            List<String> skills,
            List<String> experienceLevels,
            List<String> employmentTypes,
            List<String> cities,
            Boolean remoteOnly,
            Integer salaryMin,
            Integer salaryMax
    ) {
        public static JobSearchFilters empty() {
            return new JobSearchFilters(null, null, null, null, null, null, null);
        }
    }
}
