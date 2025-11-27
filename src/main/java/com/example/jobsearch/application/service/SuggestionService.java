package com.example.jobsearch.application.service;

import com.example.jobsearch.application.dto.response.SuggestionResponse;
import com.example.jobsearch.application.dto.response.SuggestionResponse.Suggestion;
import com.example.jobsearch.domain.port.in.GetSuggestionsUseCase;
import com.example.jobsearch.domain.port.out.JobSearchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SuggestionService implements GetSuggestionsUseCase {

    private final JobSearchRepository jobSearchRepository;

    @Override
    public SuggestionResponse getSuggestions(String prefix, String field, int limit) {
        log.debug("Getting suggestions for prefix: '{}', field: {}", prefix, field);

        List<String> suggestions = jobSearchRepository.suggest(prefix, field, limit);

        List<Suggestion> suggestionList = suggestions.stream()
                .map(text -> Suggestion.builder()
                        .text(text)
                        .count(0) // Count not used in simple suggestion
                        .build())
                .toList();

        return SuggestionResponse.builder()
                .suggestions(suggestionList)
                .field(field)
                .build();
    }
}
