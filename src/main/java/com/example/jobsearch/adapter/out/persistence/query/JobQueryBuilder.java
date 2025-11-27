package com.example.jobsearch.adapter.out.persistence.query;

import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.TextQueryType;
import co.elastic.clients.json.JsonData;
import com.example.jobsearch.domain.port.out.JobSearchRepository.JobSearchFilters;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.List;

@Component
public class JobQueryBuilder {

    private static final float TITLE_BOOST = 3.0f;
    private static final float SKILLS_BOOST = 2.0f;
    private static final float DESCRIPTION_BOOST = 1.0f;
    private static final float COMPANY_BOOST = 1.5f;

    public Query buildSearchQuery(String queryText, JobSearchFilters filters) {
        BoolQuery.Builder boolQuery = new BoolQuery.Builder();

        // Full-text search with fuzzy matching
        if (StringUtils.hasText(queryText)) {
            boolQuery.must(buildFullTextQuery(queryText));
        }

        // Apply filters
        addFilters(boolQuery, filters);

        // Only active jobs
        boolQuery.filter(f -> f.term(t -> t.field("active").value(true)));

        return Query.of(q -> q.bool(boolQuery.build()));
    }

    private Query buildFullTextQuery(String queryText) {
        return Query.of(q -> q
            .bool(b -> b
                // Exact phrase match - highest priority
                .should(s -> s
                    .multiMatch(m -> m
                        .query(queryText)
                        .type(TextQueryType.Phrase)
                        .fields(
                            "title^" + (TITLE_BOOST * 2),
                            "companyName^" + COMPANY_BOOST
                        )
                        .boost(2.0f)
                    )
                )
                // Fuzzy match for typos
                .should(s -> s
                    .multiMatch(m -> m
                        .query(queryText)
                        .type(TextQueryType.BestFields)
                        .fields(
                            "title^" + TITLE_BOOST,
                            "skills.text^" + SKILLS_BOOST,
                            "description^" + DESCRIPTION_BOOST,
                            "companyName^" + COMPANY_BOOST
                        )
                        .fuzziness("AUTO")
                        .prefixLength(2)
                        .maxExpansions(50)
                    )
                )
                // Cross-field match
                .should(s -> s
                    .multiMatch(m -> m
                        .query(queryText)
                        .type(TextQueryType.CrossFields)
                        .fields(
                            "title^" + TITLE_BOOST,
                            "description^" + DESCRIPTION_BOOST
                        )
                        .operator(co.elastic.clients.elasticsearch._types.query_dsl.Operator.And)
                    )
                )
                .minimumShouldMatch("1")
            )
        );
    }

    private void addFilters(BoolQuery.Builder boolQuery, JobSearchFilters filters) {
        if (filters == null) {
            return;
        }

        // Skills filter
        if (!CollectionUtils.isEmpty(filters.skills())) {
            boolQuery.filter(f -> f
                .terms(t -> t
                    .field("skills")
                    .terms(tv -> tv.value(toFieldValues(filters.skills())))
                )
            );
        }

        // Experience level filter
        if (!CollectionUtils.isEmpty(filters.experienceLevels())) {
            boolQuery.filter(f -> f
                .terms(t -> t
                    .field("experienceLevel")
                    .terms(tv -> tv.value(toFieldValues(filters.experienceLevels())))
                )
            );
        }

        // Employment type filter
        if (!CollectionUtils.isEmpty(filters.employmentTypes())) {
            boolQuery.filter(f -> f
                .terms(t -> t
                    .field("employmentType")
                    .terms(tv -> tv.value(toFieldValues(filters.employmentTypes())))
                )
            );
        }

        // City filter
        if (!CollectionUtils.isEmpty(filters.cities())) {
            boolQuery.filter(f -> f
                .terms(t -> t
                    .field("location.city")
                    .terms(tv -> tv.value(toFieldValues(filters.cities())))
                )
            );
        }

        // Remote only filter
        if (Boolean.TRUE.equals(filters.remoteOnly())) {
            boolQuery.filter(f -> f
                .term(t -> t.field("location.remote").value(true))
            );
        }

        // Salary range filter
        addSalaryFilter(boolQuery, filters.salaryMin(), filters.salaryMax());
    }

    private void addSalaryFilter(BoolQuery.Builder boolQuery, Integer salaryMin, Integer salaryMax) {
        if (salaryMin != null || salaryMax != null) {
            BoolQuery.Builder salaryBool = new BoolQuery.Builder();

            if (salaryMin != null) {
                // Job's max salary should be >= requested min
                salaryBool.must(m -> m
                    .range(r -> r
                        .field("salary.max")
                        .gte(JsonData.of(salaryMin))
                    )
                );
            }

            if (salaryMax != null) {
                // Job's min salary should be <= requested max
                salaryBool.must(m -> m
                    .range(r -> r
                        .field("salary.min")
                        .lte(JsonData.of(salaryMax))
                    )
                );
            }

            boolQuery.filter(f -> f.bool(salaryBool.build()));
        }
    }

    private List<FieldValue> toFieldValues(List<String> values) {
        return values.stream()
                .map(FieldValue::of)
                .toList();
    }
}
