# Job Search Service

Поисковый сервис для вакансий с full-text поиском, фильтрами и автодополнением на базе Elasticsearch.

## Технологии

- **Java 17** + **Spring Boot 3.3.5**
- **Elasticsearch 8.13** (Docker)
- **Spring Data Elasticsearch**
- **MapStruct** - маппинг объектов
- **Lombok** - сокращение boilerplate кода
- **Testcontainers** - интеграционные тесты
- **OpenAPI/Swagger** - документация API

## Архитектура

Проект построен на **Hexagonal Architecture** (Ports & Adapters):

```
src/main/java/com/example/jobsearch/
├── domain/           # Бизнес-логика (entities, ports)
├── application/      # Use Cases, DTOs, Services  
├── adapter/          # Web Controllers, Persistence
└── infrastructure/   # Конфигурация, DataLoader
```

## Возможности

- **Full-text поиск** с поддержкой русского и английского языков
- **Fuzzy search** - поиск с опечатками (fuzziness: AUTO)
- **Boosting** - title (×3), skills (×2), description (×1)
- **Фильтры**: навыки, уровень опыта, тип занятости, город, remote, зарплата
- **Autocomplete** - автодополнение для навыков и названий
- **Пагинация** - page, size, totalPages

## Быстрый старт

### 1. Запуск Elasticsearch

```bash
docker-compose up -d
```

Дождитесь запуска (проверка health):
```bash
curl http://localhost:9200/_cluster/health
```

### 2. Запуск приложения

```bash
./gradlew bootRun
```

Приложение запустится на `http://localhost:8080`

### 3. Проверка работы

```bash
# Health check
curl http://localhost:8080/actuator/health

# Поиск вакансий
curl -X POST http://localhost:8080/api/v1/jobs/search \
  -H "Content-Type: application/json" \
  -d '{"query": "Java", "page": 0, "size": 5}'
```

## API Endpoints

| Метод | Endpoint | Описание |
|-------|----------|----------|
| POST | `/api/v1/jobs/search` | Поиск вакансий |
| GET | `/api/v1/jobs/suggest` | Автодополнение |
| GET | `/api/v1/jobs/{id}` | Получить вакансию |
| POST | `/api/v1/jobs` | Создать вакансию |
| PUT | `/api/v1/jobs/{id}` | Обновить вакансию |
| DELETE | `/api/v1/jobs/{id}` | Удалить вакансию |

## Примеры запросов

### Поиск с фильтрами

```bash
curl -X POST http://localhost:8080/api/v1/jobs/search \
  -H "Content-Type: application/json" \
  -d '{
    "query": "Java разработчик",
    "experienceLevels": ["MIDDLE", "SENIOR"],
    "skills": ["Spring"],
    "salaryMin": 150000,
    "remoteOnly": true,
    "page": 0,
    "size": 10
  }'
```

### Автодополнение навыков

```bash
curl "http://localhost:8080/api/v1/jobs/suggest?prefix=Spr&field=skills&limit=5"
```

### Поиск на русском языке

```bash
curl -X POST http://localhost:8080/api/v1/jobs/search \
  -H "Content-Type: application/json" \
  -d '{"query": "разработчик", "page": 0, "size": 5}'
```

## Swagger UI

Документация API доступна по адресу:
```
http://localhost:8080/swagger-ui/index.html
```

## Тестирование

```bash
# Запуск всех тестов
./gradlew test

# Только интеграционные тесты (требуется Docker)
./gradlew test --tests "*IntegrationTest"
```

## Конфигурация

### application.yml

```yaml
spring:
  elasticsearch:
    uris: http://localhost:9200
```

### Docker Compose

- **Elasticsearch**: `localhost:9200`
- **Kibana**: `localhost:5601`

## Структура проекта

```
job-search-service/
├── src/
│   ├── main/
│   │   ├── java/com/example/jobsearch/
│   │   │   ├── domain/model/          # Job, Location, Salary
│   │   │   ├── domain/port/           # Use Case interfaces
│   │   │   ├── application/service/   # Service implementations
│   │   │   ├── application/dto/       # Request/Response DTOs
│   │   │   ├── adapter/in/web/        # REST Controllers
│   │   │   ├── adapter/out/persistence/ # Elasticsearch
│   │   │   └── infrastructure/        # Config, DataLoader
│   │   └── resources/
│   │       ├── application.yml
│   │       └── elasticsearch/         # Index settings
│   └── test/
├── docker-compose.yml
├── Dockerfile
├── build.gradle
└── README.md
```

## Лицензия

MIT
