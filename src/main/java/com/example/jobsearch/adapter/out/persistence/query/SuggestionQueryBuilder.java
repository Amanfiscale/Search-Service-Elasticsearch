package com.example.jobsearch.adapter.out.persistence.query;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class SuggestionQueryBuilder {

    public Query buildPrefixQuery(String field, String prefix) {
        String searchField = getSearchField(field);

        return Query.of(q -> q
            .bool(b -> b
                .must(m -> m
                    .match(mt -> mt
                        .field(searchField)
                        .query(prefix.toLowerCase())
                    )
                )
                .filter(f -> f
                    .term(t -> t.field("active").value(true))
                )
            )
        );
    }

    public Map<String, Aggregation> buildSuggestionAggregation(String field, int limit) {
        String aggField = getAggregationField(field);

        return Map.of(
            "suggestions",
            Aggregation.of(a -> a
                .terms(t -> t
                    .field(aggField)
                    .size(limit)
                )
            )
        );
    }

    private String getSearchField(String field) {
        return switch (field.toLowerCase()) {
            case "title" -> "title.autocomplete";
            case "skills" -> "skills.text";
            case "company", "companyname" -> "companyName.autocomplete";
            case "city" -> "location.city.text";
            default -> field;
        };
    }

    private String getAggregationField(String field) {
        return switch (field.toLowerCase()) {
            case "title" -> "title.keyword";
            case "skills" -> "skills";
            case "company", "companyname" -> "companyName.keyword";
            case "city" -> "location.city";
            default -> field;
        };
    }
}
