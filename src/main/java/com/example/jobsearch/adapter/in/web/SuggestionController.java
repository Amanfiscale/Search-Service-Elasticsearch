package com.example.jobsearch.adapter.in.web;

import com.example.jobsearch.application.dto.response.SuggestionResponse;
import com.example.jobsearch.domain.port.in.GetSuggestionsUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/suggestions")
@RequiredArgsConstructor
@Validated
@Tag(name = "Suggestions", description = "API for autocomplete suggestions")
public class SuggestionController {

    private final GetSuggestionsUseCase getSuggestionsUseCase;

    @GetMapping
    @Operation(
            summary = "Get autocomplete suggestions",
            description = "Returns suggestions for job titles, skills, or company names based on prefix"
    )
    public ResponseEntity<SuggestionResponse> getSuggestions(
            @Parameter(description = "Search prefix (min 2 characters)")
            @RequestParam @Size(min = 2, max = 100) String prefix,

            @Parameter(description = "Field to search: title, skills, company, city")
            @RequestParam(defaultValue = "title") String field,

            @Parameter(description = "Maximum number of suggestions")
            @RequestParam(defaultValue = "10") @Min(1) @Max(20) int limit) {

        log.debug("Getting suggestions: prefix='{}', field='{}', limit={}",
                prefix, field, limit);

        SuggestionResponse response = getSuggestionsUseCase.getSuggestions(prefix, field, limit);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/titles")
    @Operation(summary = "Get job title suggestions")
    public ResponseEntity<SuggestionResponse> getTitleSuggestions(
            @RequestParam @Size(min = 2, max = 100) String prefix,
            @RequestParam(defaultValue = "10") @Min(1) @Max(20) int limit) {

        return ResponseEntity.ok(
                getSuggestionsUseCase.getSuggestions(prefix, "title", limit));
    }

    @GetMapping("/skills")
    @Operation(summary = "Get skill suggestions")
    public ResponseEntity<SuggestionResponse> getSkillSuggestions(
            @RequestParam @Size(min = 2, max = 100) String prefix,
            @RequestParam(defaultValue = "10") @Min(1) @Max(20) int limit) {

        return ResponseEntity.ok(
                getSuggestionsUseCase.getSuggestions(prefix, "skills", limit));
    }

    @GetMapping("/companies")
    @Operation(summary = "Get company name suggestions")
    public ResponseEntity<SuggestionResponse> getCompanySuggestions(
            @RequestParam @Size(min = 2, max = 100) String prefix,
            @RequestParam(defaultValue = "10") @Min(1) @Max(20) int limit) {

        return ResponseEntity.ok(
                getSuggestionsUseCase.getSuggestions(prefix, "company", limit));
    }
}
