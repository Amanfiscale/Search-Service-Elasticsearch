package com.example.jobsearch.adapter.in.web;

import com.example.jobsearch.application.dto.request.JobSearchRequest;
import com.example.jobsearch.application.dto.response.JobSearchResponse;
import com.example.jobsearch.domain.port.in.SearchJobsUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/jobs")
@RequiredArgsConstructor
@Tag(name = "Job Search", description = "API for searching jobs")
public class JobSearchController {

    private final SearchJobsUseCase searchJobsUseCase;

    @PostMapping("/search")
    @Operation(
            summary = "Search jobs",
            description = "Full-text search with filters, fuzzy matching, and pagination"
    )
    public ResponseEntity<JobSearchResponse> search(
            @Valid @RequestBody JobSearchRequest request) {

        log.info("Search request: query='{}', page={}, size={}",
                request.getQuery(), request.getPage(), request.getSize());

        JobSearchResponse response = searchJobsUseCase.search(request);

        log.info("Search completed: {} results found in {} ms",
                response.getTotalHits(), response.getTook());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/suggest")
    @Operation(
            summary = "Get autocomplete suggestions",
            description = "Returns autocomplete suggestions for a given prefix and field"
    )
    public ResponseEntity<List<String>> suggest(
            @RequestParam String prefix,
            @RequestParam(defaultValue = "title") String field,
            @RequestParam(defaultValue = "10") int limit) {

        log.info("Suggest request: prefix='{}', field='{}', limit={}", prefix, field, limit);

        List<String> suggestions = searchJobsUseCase.suggest(prefix, field, limit);

        log.info("Suggest completed: {} suggestions found", suggestions.size());

        return ResponseEntity.ok(suggestions);
    }
}
