package com.example.jobsearch.adapter.out.persistence.repository;

import com.example.jobsearch.adapter.out.persistence.document.JobDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JobElasticsearchRepository extends ElasticsearchRepository<JobDocument, String> {
}
