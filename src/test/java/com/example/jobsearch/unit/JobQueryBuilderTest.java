package com.example.jobsearch.unit;

import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import com.example.jobsearch.adapter.out.persistence.query.JobQueryBuilder;
import com.example.jobsearch.domain.port.out.JobSearchRepository.JobSearchFilters;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JobQueryBuilderTest {

    private JobQueryBuilder queryBuilder;

    @BeforeEach
    void setUp() {
        queryBuilder = new JobQueryBuilder();
    }

    @Test
    @DisplayName("Should build query with text search only")
    void shouldBuildQueryWithTextSearchOnly() {
        Query query = queryBuilder.buildSearchQuery("Java Developer", null);

        assertThat(query).isNotNull();
        assertThat(query.bool()).isNotNull();
        assertThat(query.bool().must()).isNotEmpty();
    }

    @Test
    @DisplayName("Should build query with filters only")
    void shouldBuildQueryWithFiltersOnly() {
        JobSearchFilters filters = new JobSearchFilters(
                List.of("Java", "Spring"),
                List.of("SENIOR"),
                List.of("FULL_TIME"),
                List.of("Moscow"),
                false,
                100000,
                300000
        );

        Query query = queryBuilder.buildSearchQuery(null, filters);

        assertThat(query).isNotNull();
        assertThat(query.bool()).isNotNull();
        assertThat(query.bool().filter()).isNotEmpty();
    }

    @Test
    @DisplayName("Should build query with both text and filters")
    void shouldBuildQueryWithTextAndFilters() {
        JobSearchFilters filters = new JobSearchFilters(
                List.of("Java"),
                List.of("SENIOR"),
                null, null, null, null, null
        );

        Query query = queryBuilder.buildSearchQuery("Developer", filters);

        assertThat(query).isNotNull();
        assertThat(query.bool()).isNotNull();
        assertThat(query.bool().must()).isNotEmpty();
        assertThat(query.bool().filter()).hasSizeGreaterThanOrEqualTo(2); // skills + active
    }

    @Test
    @DisplayName("Should build query with remote only filter")
    void shouldBuildQueryWithRemoteOnlyFilter() {
        JobSearchFilters filters = new JobSearchFilters(
                null, null, null, null, true, null, null
        );

        Query query = queryBuilder.buildSearchQuery(null, filters);

        assertThat(query).isNotNull();
        assertThat(query.bool()).isNotNull();
        assertThat(query.bool().filter()).hasSizeGreaterThanOrEqualTo(2); // remote + active
    }

    @Test
    @DisplayName("Should build query with salary range filter")
    void shouldBuildQueryWithSalaryRangeFilter() {
        JobSearchFilters filters = new JobSearchFilters(
                null, null, null, null, null, 100000, 250000
        );

        Query query = queryBuilder.buildSearchQuery(null, filters);

        assertThat(query).isNotNull();
        assertThat(query.bool()).isNotNull();
        assertThat(query.bool().filter()).hasSizeGreaterThanOrEqualTo(2); // salary + active
    }

    @Test
    @DisplayName("Should include active filter by default")
    void shouldIncludeActiveFilterByDefault() {
        Query query = queryBuilder.buildSearchQuery(null, null);

        assertThat(query).isNotNull();
        assertThat(query.bool()).isNotNull();
        // At minimum, should have the active=true filter
        assertThat(query.bool().filter()).isNotEmpty();
    }
}
