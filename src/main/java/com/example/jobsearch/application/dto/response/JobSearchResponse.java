package com.example.jobsearch.application.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobSearchResponse {
    private List<JobDto> jobs;
    private long totalHits;
    private int page;
    private int size;
    private int totalPages;
    private long took;
}
