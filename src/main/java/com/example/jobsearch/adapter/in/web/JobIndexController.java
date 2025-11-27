package com.example.jobsearch.adapter.in.web;

import com.example.jobsearch.application.dto.request.JobCreateRequest;
import com.example.jobsearch.application.dto.response.JobDto;
import com.example.jobsearch.domain.port.in.IndexJobUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/jobs")
@RequiredArgsConstructor
@Tag(name = "Job Index", description = "API for managing job listings")
public class JobIndexController {

    private final IndexJobUseCase indexJobUseCase;

    @GetMapping("/{id}")
    @Operation(summary = "Get job by ID")
    public ResponseEntity<JobDto> getById(@PathVariable String id) {
        log.info("Getting job by id: {}", id);

        return indexJobUseCase.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Create a new job listing")
    public ResponseEntity<JobDto> create(@Valid @RequestBody JobCreateRequest request) {
        log.info("Creating new job: {}", request.getTitle());

        JobDto created = indexJobUseCase.index(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing job listing")
    public ResponseEntity<JobDto> update(
            @PathVariable String id,
            @Valid @RequestBody JobCreateRequest request) {

        log.info("Updating job: {}", id);

        JobDto updated = indexJobUseCase.update(id, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a job listing")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        log.info("Deleting job: {}", id);

        indexJobUseCase.delete(id);
        return ResponseEntity.noContent().build();
    }
}
