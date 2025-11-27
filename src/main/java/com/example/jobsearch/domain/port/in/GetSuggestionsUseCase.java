package com.example.jobsearch.domain.port.in;

import com.example.jobsearch.application.dto.response.SuggestionResponse;

public interface GetSuggestionsUseCase {
    SuggestionResponse getSuggestions(String prefix, String field, int limit);
}
