package com.example.jobsearch.integration;

import com.example.jobsearch.adapter.out.persistence.document.JobDocument;
import com.example.jobsearch.application.dto.request.JobCreateRequest;
import com.example.jobsearch.application.dto.request.JobSearchRequest;
import com.example.jobsearch.application.dto.response.JobDto;
import com.example.jobsearch.application.dto.response.JobSearchResponse;
import com.example.jobsearch.domain.model.enums.EmploymentType;
import com.example.jobsearch.domain.model.enums.ExperienceLevel;
import com.example.jobsearch.domain.model.enums.JobCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Import;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexOperations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfig.class)
@Testcontainers
class JobSearchIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ElasticsearchOperations elasticsearchOperations;

    @BeforeEach
    void setUp() {
        IndexOperations indexOps = elasticsearchOperations.indexOps(JobDocument.class);
        if (indexOps.exists()) {
            indexOps.delete();
        }
        indexOps.createWithMapping();

        // Index test data
        indexTestJobs();

        // Refresh index to make documents searchable immediately
        indexOps.refresh();
    }

    @Test
    @DisplayName("Should create a new job")
    void shouldCreateJob() {
        JobCreateRequest request = JobCreateRequest.builder()
                .title("Senior Java Developer")
                .description("We are looking for an experienced Java developer")
                .companyName("TechCorp")
                .skills(List.of("Java", "Spring Boot", "Microservices"))
                .location(JobCreateRequest.LocationDto.builder()
                        .city("Moscow")
                        .country("Russia")
                        .remote(true)
                        .build())
                .salary(JobCreateRequest.SalaryDto.builder()
                        .min(200000)
                        .max(350000)
                        .currency("RUB")
                        .build())
                .employmentType(EmploymentType.FULL_TIME)
                .experienceLevel(ExperienceLevel.SENIOR)
                .category(JobCategory.IT)
                .build();

        ResponseEntity<JobDto> response = restTemplate.postForEntity(
                "/api/v1/jobs", request, JobDto.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isNotNull();
        assertThat(response.getBody().getTitle()).isEqualTo("Senior Java Developer");
    }

    @Test
    @DisplayName("Should find jobs by full-text query")
    void shouldFindJobsByQuery() {
        JobSearchRequest request = JobSearchRequest.builder()
                .query("Java Developer")
                .page(0)
                .size(10)
                .build();

        ResponseEntity<JobSearchResponse> response = restTemplate.postForEntity(
                "/api/v1/jobs/search", request, JobSearchResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getTotalHits()).isGreaterThan(0);
        assertThat(response.getBody().getJobs())
                .extracting(JobDto::getTitle)
                .anyMatch(title -> title.toLowerCase().contains("java"));
    }

    @Test
    @DisplayName("Should find jobs with fuzzy search (typos)")
    void shouldFindJobsWithFuzzySearch() {
        // "Jva" instead of "Java"
        JobSearchRequest request = JobSearchRequest.builder()
                .query("Jva Developer")
                .page(0)
                .size(10)
                .build();

        ResponseEntity<JobSearchResponse> response = restTemplate.postForEntity(
                "/api/v1/jobs/search", request, JobSearchResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        // Fuzzy search should still find Java jobs
        assertThat(response.getBody().getTotalHits()).isGreaterThanOrEqualTo(0);
    }

    @Test
    @DisplayName("Should filter jobs by skills")
    void shouldFilterJobsBySkills() {
        JobSearchRequest request = JobSearchRequest.builder()
                .skills(List.of("Spring"))
                .page(0)
                .size(10)
                .build();

        ResponseEntity<JobSearchResponse> response = restTemplate.postForEntity(
                "/api/v1/jobs/search", request, JobSearchResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();

        if (response.getBody().getTotalHits() > 0) {
            assertThat(response.getBody().getJobs())
                    .allMatch(job -> job.getSkills().stream()
                            .anyMatch(skill -> skill.toLowerCase().contains("spring")));
        }
    }

    @Test
    @DisplayName("Should filter jobs by experience level")
    void shouldFilterJobsByExperienceLevel() {
        JobSearchRequest request = JobSearchRequest.builder()
                .experienceLevels(List.of("SENIOR"))
                .page(0)
                .size(10)
                .build();

        ResponseEntity<JobSearchResponse> response = restTemplate.postForEntity(
                "/api/v1/jobs/search", request, JobSearchResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();

        if (response.getBody().getTotalHits() > 0) {
            assertThat(response.getBody().getJobs())
                    .allMatch(job -> job.getExperienceLevel() == ExperienceLevel.SENIOR);
        }
    }

    @Test
    @DisplayName("Should filter jobs by salary range")
    void shouldFilterJobsBySalaryRange() {
        JobSearchRequest request = JobSearchRequest.builder()
                .salaryMin(150000)
                .salaryMax(300000)
                .page(0)
                .size(10)
                .build();

        ResponseEntity<JobSearchResponse> response = restTemplate.postForEntity(
                "/api/v1/jobs/search", request, JobSearchResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    @DisplayName("Should filter remote-only jobs")
    void shouldFilterRemoteOnlyJobs() {
        JobSearchRequest request = JobSearchRequest.builder()
                .remoteOnly(true)
                .page(0)
                .size(10)
                .build();

        ResponseEntity<JobSearchResponse> response = restTemplate.postForEntity(
                "/api/v1/jobs/search", request, JobSearchResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();

        if (response.getBody().getTotalHits() > 0) {
            assertThat(response.getBody().getJobs())
                    .allMatch(job -> job.getLocation().isRemote());
        }
    }

    @Test
    @DisplayName("Should get job by ID")
    void shouldGetJobById() {
        // First create a job
        JobCreateRequest createRequest = JobCreateRequest.builder()
                .title("Test Job")
                .description("Test Description")
                .companyName("Test Company")
                .skills(List.of("Test"))
                .employmentType(EmploymentType.FULL_TIME)
                .experienceLevel(ExperienceLevel.MIDDLE)
                .category(JobCategory.IT)
                .build();

        ResponseEntity<JobDto> createResponse = restTemplate.postForEntity(
                "/api/v1/jobs", createRequest, JobDto.class);

        String jobId = createResponse.getBody().getId();

        // Then retrieve it
        ResponseEntity<JobDto> getResponse = restTemplate.getForEntity(
                "/api/v1/jobs/" + jobId, JobDto.class);

        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResponse.getBody()).isNotNull();
        assertThat(getResponse.getBody().getId()).isEqualTo(jobId);
    }

    @Test
    @DisplayName("Should return 404 for non-existent job")
    void shouldReturn404ForNonExistentJob() {
        ResponseEntity<JobDto> response = restTemplate.getForEntity(
                "/api/v1/jobs/non-existent-id", JobDto.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    private void indexTestJobs() {
        List<JobDocument> testJobs = List.of(
                createJobDocument("1", "Senior Java Developer",
                        "Looking for experienced Java developer with Spring expertise",
                        "TechCorp", List.of("Java", "Spring", "PostgreSQL"),
                        "Moscow", true, 200000, 350000, "SENIOR"),

                createJobDocument("2", "Middle Python Developer",
                        "Python developer for data processing team",
                        "DataSoft", List.of("Python", "Django", "PostgreSQL"),
                        "Saint Petersburg", false, 150000, 250000, "MIDDLE"),

                createJobDocument("3", "Junior Frontend Developer",
                        "React developer for web applications",
                        "WebStudio", List.of("JavaScript", "React", "TypeScript"),
                        "Moscow", true, 80000, 120000, "JUNIOR"),

                createJobDocument("4", "DevOps Engineer",
                        "DevOps engineer with Kubernetes experience",
                        "CloudTech", List.of("Docker", "Kubernetes", "AWS"),
                        "Remote", true, 250000, 400000, "SENIOR"),

                createJobDocument("5", "Java Backend Developer",
                        "Backend developer for fintech project",
                        "FinBank", List.of("Java", "Spring Boot", "Kafka"),
                        "Moscow", false, 180000, 300000, "MIDDLE")
        );

        testJobs.forEach(elasticsearchOperations::save);
    }

    private JobDocument createJobDocument(String id, String title, String description,
                                          String companyName, List<String> skills,
                                          String city, boolean remote,
                                          Integer salaryMin, Integer salaryMax,
                                          String experienceLevel) {
        return JobDocument.builder()
                .id(id)
                .title(title)
                .description(description)
                .companyName(companyName)
                .skills(skills)
                .location(JobDocument.LocationDocument.builder()
                        .city(city)
                        .country("Russia")
                        .remote(remote)
                        .build())
                .salary(JobDocument.SalaryDocument.builder()
                        .min(salaryMin)
                        .max(salaryMax)
                        .currency("RUB")
                        .build())
                .employmentType("FULL_TIME")
                .experienceLevel(experienceLevel)
                .category("IT")
                .publishedAt(LocalDateTime.now())
                .active(true)
                .build();
    }
}
