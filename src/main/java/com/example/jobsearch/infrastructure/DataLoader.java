package com.example.jobsearch.infrastructure;

import com.example.jobsearch.adapter.out.persistence.document.JobDocument;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexOperations;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@Profile("!test")
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final ElasticsearchOperations elasticsearchOperations;

    @Override
    public void run(String... args) {
        IndexOperations indexOps = elasticsearchOperations.indexOps(JobDocument.class);

        // Create index if not exists
        if (!indexOps.exists()) {
            indexOps.createWithMapping();
            log.info("Created index 'jobs' with mappings");
            loadSampleData();
        } else {
            // Check if index is empty and load sample data
            long count = elasticsearchOperations.count(
                    org.springframework.data.elasticsearch.core.query.Query.findAll(),
                    JobDocument.class
            );
            if (count == 0) {
                log.info("Index 'jobs' exists but is empty. Loading sample data...");
                loadSampleData();
            } else {
                log.info("Index 'jobs' already exists with {} documents", count);
            }
        }
    }

    private void loadSampleData() {
        List<JobDocument> sampleJobs = List.of(
                createJob("Senior Java Developer",
                        "Ищем опытного Java разработчика для работы над высоконагруженными системами. Требуется опыт работы с Spring Boot, микросервисной архитектурой и Kafka.",
                        "Яндекс", List.of("Java", "Spring Boot", "Kafka", "PostgreSQL", "Docker"),
                        "Москва", true, 250000, 400000, "SENIOR", "IT"),

                createJob("Middle Backend Developer",
                        "Разработка серверной части финтех приложения. Работа с платежными системами и интеграциями.",
                        "Тинькофф", List.of("Java", "Spring", "REST API", "MySQL"),
                        "Москва", true, 180000, 280000, "MIDDLE", "IT"),

                createJob("Junior Python Developer",
                        "Начинающий Python разработчик для команды Data Engineering. Участие в проектах по обработке данных.",
                        "Сбер", List.of("Python", "Pandas", "SQL", "Git"),
                        "Санкт-Петербург", false, 80000, 130000, "JUNIOR", "IT"),

                createJob("DevOps Engineer",
                        "Настройка и поддержка CI/CD пайплайнов, работа с Kubernetes кластерами.",
                        "VK", List.of("Kubernetes", "Docker", "GitLab CI", "Terraform", "AWS"),
                        "Remote", true, 280000, 450000, "SENIOR", "IT"),

                createJob("Frontend React Developer",
                        "Разработка пользовательских интерфейсов на React. Работа с TypeScript и современными практиками.",
                        "Озон", List.of("React", "TypeScript", "Redux", "CSS", "Jest"),
                        "Москва", true, 150000, 250000, "MIDDLE", "IT"),

                createJob("QA Automation Engineer",
                        "Автоматизация тестирования веб-приложений. Написание и поддержка автотестов.",
                        "Авито", List.of("Java", "Selenium", "TestNG", "REST Assured"),
                        "Москва", false, 160000, 240000, "MIDDLE", "IT"),

                createJob("Data Analyst",
                        "Аналитик данных для команды маркетинга. Построение отчетов и визуализация данных.",
                        "Wildberries", List.of("SQL", "Python", "Tableau", "Excel"),
                        "Москва", true, 120000, 200000, "MIDDLE", "ANALYTICS"),

                createJob("Product Manager",
                        "Управление продуктом в сфере электронной коммерции. Работа с командой разработки.",
                        "Lamoda", List.of("Product Management", "Agile", "Jira", "Analytics"),
                        "Москва", false, 200000, 350000, "SENIOR", "MANAGEMENT"),

                createJob("Golang Backend Developer",
                        "Разработка высоконагруженных сервисов на Go. Опыт работы с gRPC и микросервисами.",
                        "Kaspersky", List.of("Golang", "gRPC", "PostgreSQL", "Redis", "Docker"),
                        "Москва", true, 220000, 380000, "SENIOR", "IT"),

                createJob("Machine Learning Engineer",
                        "Разработка и внедрение ML моделей в продакшн. Работа с рекомендательными системами.",
                        "Яндекс", List.of("Python", "TensorFlow", "PyTorch", "Kubernetes", "MLOps"),
                        "Москва", true, 300000, 500000, "SENIOR", "IT"),

                createJob("iOS Developer",
                        "Разработка мобильного приложения для iOS. Работа с Swift и UIKit.",
                        "Альфа-Банк", List.of("Swift", "UIKit", "Core Data", "REST API"),
                        "Москва", false, 200000, 320000, "MIDDLE", "IT"),

                createJob("Technical Writer",
                        "Написание технической документации для API и внутренних систем.",
                        "Positive Technologies", List.of("Technical Writing", "API Documentation", "Markdown", "Git"),
                        "Санкт-Петербург", true, 100000, 160000, "MIDDLE", "IT"),

                createJob("Database Administrator",
                        "Администрирование PostgreSQL кластеров. Оптимизация запросов и настройка репликации.",
                        "МТС", List.of("PostgreSQL", "Linux", "Patroni", "Backup"),
                        "Москва", false, 180000, 280000, "SENIOR", "IT"),

                createJob("Security Engineer",
                        "Обеспечение безопасности инфраструктуры и приложений. Проведение аудитов безопасности.",
                        "Kaspersky", List.of("Security", "Penetration Testing", "SIEM", "Linux"),
                        "Москва", true, 250000, 400000, "SENIOR", "IT"),

                createJob("Системный аналитик",
                        "Анализ требований и проектирование IT решений. Написание технических заданий.",
                        "Сбер", List.of("System Analysis", "UML", "BPMN", "SQL"),
                        "Москва", false, 170000, 260000, "MIDDLE", "ANALYTICS")
        );

        sampleJobs.forEach(job -> {
            elasticsearchOperations.save(job);
            log.debug("Indexed job: {}", job.getTitle());
        });

        log.info("Loaded {} sample jobs", sampleJobs.size());
    }

    private JobDocument createJob(String title, String description, String companyName,
                                   List<String> skills, String city, boolean remote,
                                   Integer salaryMin, Integer salaryMax,
                                   String experienceLevel, String category) {
        return JobDocument.builder()
                .id(java.util.UUID.randomUUID().toString())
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
                .category(category)
                .publishedAt(LocalDateTime.now().minusDays((int) (Math.random() * 30)))
                .active(true)
                .build();
    }
}
