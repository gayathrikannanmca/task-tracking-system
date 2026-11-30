# Task Tracking System — Spring Boot REST API

![Java CI](https://github.com/gayathrikannanmca/task-tracking-system/actions/workflows/ci.yml/badge.svg)
![Java](https://img.shields.io/badge/Java-17-blue)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-brightgreen)
![Database](https://img.shields.io/badge/Database-MySQL%20%7C%20H2-orange)

A RESTful task-management backend built with **Java 17**, **Spring Boot**, **Spring Data JPA**, and **MySQL**, structured around a clean **Controller–Service–Repository** layered architecture with DTO validation, global exception handling, interactive **Swagger / OpenAPI** docs, **JUnit 5 + Mockito + MockMvc** tests, and an automated **Postman** test suite.

---

## Key Features

- **Full CRUD + Workflow Status Transitions:** Create, list, fetch, fully update (`PUT`), transition status (`PATCH`), and delete tasks.
- **Filtering, Search & Pagination:** Filter by `status` (`TODO`, `IN_PROGRESS`, `COMPLETED`), `priority` (`LOW`, `MEDIUM`, `HIGH`), keyword search (`q`), and standard Spring Data pagination/sorting.
- **DTO Separation & Bean Validation:** Dedicated Java 17 `record` DTOs (`CreateTaskRequest`, `UpdateTaskRequest`, `UpdateTaskStatusRequest`, `TaskResponse`) validated via Jakarta Bean Validation (`@Valid`, `@NotBlank`, `@Size`, `@NotNull`).
- **Centralized Error Handling:** `@RestControllerAdvice` (`GlobalExceptionHandler`) returns structured JSON error payloads (`400 Bad Request`, `404 Not Found`, `500 Internal Server Error`).
- **Interactive API Documentation:** OpenAPI 3 / Swagger UI available at `/swagger-ui.html`.
- **Zero-Setup Local Demo + Production MySQL Config:** Run instantly with the in-memory `h2` profile or connect to MySQL via environment variables.
- **Automated Testing & CI:** Unit tests (`TaskServiceTest`), controller slice tests (`TaskControllerTest`), full-lifecycle integration test (`TasktrackerApplicationTests`), exported Postman collection with automated assertions, and GitHub Actions CI.

---

## Architecture

```text
Client / Postman / Swagger UI
            │
            ▼
  TaskController (/api/v1/tasks)   ──► DTO Validation (@Valid)
            │                      ──► GlobalExceptionHandler (@RestControllerAdvice)
            ▼
      TaskService (@Service)       ──► Business Logic & @Transactional
            │
            ▼
    TaskRepository (JpaRepository) ──► Filtered & Paginated JPQL Queries
            │
            ▼
       MySQL / H2 Database
```

---

## API Endpoints

Base URL: `http://localhost:8081/api/v1/tasks`

| Method | Endpoint | Description | Success Status |
| :--- | :--- | :--- | :---: |
| `POST` | `/api/v1/tasks` | Create a new task | `201 Created` |
| `GET` | `/api/v1/tasks` | List tasks (`status`, `priority`, `q`, `page`, `size`, `sort`) | `200 OK` |
| `GET` | `/api/v1/tasks/{id}` | Retrieve a task by ID | `200 OK` |
| `PUT` | `/api/v1/tasks/{id}` | Update all fields of an existing task | `200 OK` |
| `PATCH` | `/api/v1/tasks/{id}/status` | Update only the task status | `200 OK` |
| `DELETE` | `/api/v1/tasks/{id}` | Delete a task by ID | `204 No Content` |
| `GET` | `/api/v1/tasks/health` | Service health check | `200 OK` |

### Sample Request (`POST /api/v1/tasks`)
```json
{
  "title": "Implement Spring Boot REST API",
  "description": "Add validation, Swagger docs, and unit tests",
  "priority": "HIGH",
  "dueDate": "2026-12-15"
}
```

### Sample Response (`201 Created`)
```json
{
  "id": 1,
  "title": "Implement Spring Boot REST API",
  "description": "Add validation, Swagger docs, and unit tests",
  "status": "TODO",
  "priority": "HIGH",
  "dueDate": "2026-12-15",
  "createdAt": "2026-11-30T12:30:00",
  "updatedAt": "2026-11-30T12:30:00"
}
```

---

## Getting Started

### Option 1: Zero-Setup Quick Start (In-Memory H2)
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```
Open Swagger UI at: `http://localhost:8081/swagger-ui.html`  
H2 Console: `http://localhost:8081/h2-console` (JDBC URL: `jdbc:h2:mem:task_tracker_db`, user: `sa`, empty password)

### Option 2: Run with MySQL
Set your database environment variables (or update `application.properties` locally):
```bash
export DB_URL="jdbc:mysql://localhost:3306/task_tracker_db?createDatabaseIfNotExist=true"
export DB_USERNAME="taskuser"
export DB_PASSWORD="your_password"
./mvnw spring-boot:run
```

---

## Running Automated Tests

### JUnit 5, Mockito & MockMvc Suite
```bash
./mvnw test
```
Tests run automatically against an isolated H2 test profile (`application-test.properties`), requiring no external database setup.

### Postman API Test Suite
1. Import [`postman/task-tracking-system.postman_collection.json`](postman/task-tracking-system.postman_collection.json) into Postman.
2. Start the app (`h2` or `mysql` profile).
3. Run the collection using **Postman Collection Runner** — all 9 requests include automated `pm.test(...)` assertions covering positive CRUD flows, `400` validation errors, and `404` missing-resource errors.

---

## Author

**Gayathri Kannan**  
[LinkedIn](https://www.linkedin.com/in/gayathri-kannan0203/) | [GitHub](https://github.com/gayathrikannanmca) | `gayathrikannan.mca@gmail.com`
