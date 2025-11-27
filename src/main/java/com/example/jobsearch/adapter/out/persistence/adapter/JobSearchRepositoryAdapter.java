package com.example.jobsearch.adapter.out.persistence.adapter;

import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsBucket;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import com.example.jobsearch.adapter.out.persistence.document.JobDocument;
import com.example.jobsearch.adapter.out.persistence.mapper.JobMapper;
import com.example.jobsearch.adapter.out.persistence.query.JobQueryBuilder;
import com.example.jobsearch.adapter.out.persistence.query.SuggestionQueryBuilder;
import com.example.jobsearch.adapter.out.persistence.repository.JobElasticsearchRepository;
import com.example.jobsearch.domain.model.Job;
import com.example.jobsearch.domain.port.out.JobSearchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchAggregation;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchAggregations;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.NativeQueryBuilder;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class JobSearchRepositoryAdapter implements JobSearchRepository {

    private final JobElasticsearchRepository repository;
    private final ElasticsearchOperations elasticsearchOperations;
    private final JobQueryBuilder queryBuilder;
    private final SuggestionQueryBuilder suggestionQueryBuilder;
    private final JobMapper mapper;

    @Override
    public Page<Job> search(String query, JobSearchFilters filters, Pageable pageable) {
        Query esQuery = queryBuilder.buildSearchQuery(query, filters);

        NativeQuery searchQuery = NativeQuery.builder()
                .withQuery(esQuery)
                .withPageable(pageable)
                .withSort(s -> s
                        .field(f -> f
                                .field("publishedAt")
                                .order(SortOrder.Desc)
                        )
                )
                .build();

        log.debug("Executing search query: {}", searchQuery);

        SearchHits<JobDocument> searchHits = elasticsearchOperations.search(searchQuery, JobDocument.class);

        List<Job> jobs = searchHits.getSearchHits().stream()
                .map(SearchHit::getContent)
                .map(mapper::documentToDomain)
                .toList();

        return new PageImpl<>(jobs, pageable, searchHits.getTotalHits());
    }

    @Override
    public Optional<Job> findById(String id) {
        return repository.findById(id)
                .map(mapper::documentToDomain);
    }

    @Override
    public Job save(Job job) {
        JobDocument document = mapper.domainToDocument(job);
        JobDocument saved = repository.save(document);
        return mapper.documentToDomain(saved);
    }

    @Override
    public void deleteById(String id) {
        repository.deleteById(id);
    }

    @Override
    public List<String> suggest(String prefix, String field, int limit) {
        Query query = suggestionQueryBuilder.buildPrefixQuery(field, prefix);
        Map<String, Aggregation> aggregations = suggestionQueryBuilder.buildSuggestionAggregation(field, limit);

        NativeQueryBuilder queryBuilder = NativeQuery.builder()
                .withQuery(query)
                .withMaxResults(0);

        // Add aggregations one by one
        aggregations.forEach(queryBuilder::withAggregation);

        NativeQuery searchQuery = queryBuilder.build();

        SearchHits<JobDocument> searchHits = elasticsearchOperations.search(searchQuery, JobDocument.class);

        if (searchHits.getAggregations() == null) {
            return List.of();
        }

        ElasticsearchAggregations esAggregations = (ElasticsearchAggregations) searchHits.getAggregations();

        return esAggregations.aggregations().stream()
                .filter(a -> "suggestions".equals(a.aggregation().getName()))
                .flatMap(a -> a.aggregation().getAggregate().sterms().buckets().array().stream())
                .map(StringTermsBucket::key)
                .map(k -> k._get().toString())
                .toList();
    }
}
