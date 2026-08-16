# 🚀 AI-Powered Mock Interview Platform

[![Java 21](https://img.shields.io/badge/Java-21-orange.svg?style=for-the-badge&logo=openjdk)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring--Boot-3.3.2-brightgreen.svg?style=for-the-badge&logo=spring)](https://spring.io/projects/spring-boot)
[![Spring AI](https://img.shields.io/badge/Spring--AI-1.0.0--M1-blue.svg?style=for-the-badge&logo=spring)](https://spring.io/projects/spring-ai)
[![Build Status](https://img.shields.io/badge/Build-Passing-success.svg?style=for-the-badge&logo=githubactions)](#-testing--code-quality)
[![Docker Container](https://img.shields.io/badge/Docker-Ready-2496ED.svg?style=for-the-badge&logo=docker)](https://www.docker.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg?style=for-the-badge)](LICENSE)

An enterprise-grade, production-ready **Java 21 & Spring Boot 3.3.x** RESTful backend platform designed for automated candidate technical interview practice, Spring AI evaluations, and performance analytics.

---

## 📐 System Architecture & Workflow

### 1. General System Architecture
```mermaid
graph TD
    Client[Client / Swagger UI / Mobile / Postman] -->|HTTP / Bearer JWT| SecurityFilter[Spring Security 6 & JwtAuthenticationFilter]
    SecurityFilter -->|Authorized Request| REST[REST Controllers]
    
    subgraph Core Modules
        REST --> AuthController[Auth Module]
        REST --> QuestionController[Question & Category Module]
        REST --> InterviewController[Interview Session Module]
        REST --> DashboardController[Dashboard Module]
    end
    
    InterviewController --> Service[InterviewSessionService]
    Service --> AI[AiEvaluationService]
    
    AI -->|Spring AI ChatModel| OpenAI[OpenAI API / Ollama]
    AI -->|Fallback Engine| Fallback[Intelligent Heuristic Scoring]
    
    Service --> JPA[Spring Data JPA Repositories]
    JPA --> DB[(MySQL 8.0 / H2 DB)]
```

### 2. Spring AI Evaluation & Fallback Flow
```mermaid
sequenceDiagram
    autonumber
    actor Candidate
    participant API as InterviewSessionController
    participant Service as InterviewSessionService
    participant AI as AiEvaluationService
    participant LLM as OpenAI ChatModel

    Candidate->>API: POST /api/v1/interviews/{id}/submit (Answer)
    API->>Service: submitAnswer(userId, sessionId, request)
    Service->>AI: evaluateCandidateAnswer(title, description, keyPoints, answer)
    alt Valid OpenAI Key Present
        AI->>LLM: call(PromptTemplate with BeanOutputConverter)
        LLM-->>AI: Structured AiEvaluationResult JSON
    else Mock / Missing API Key
        AI-->>AI: Fallback Heuristic Evaluation Engine
    end
    AI-->>Service: AiEvaluationResult (Score, Feedback, Improvements)
    Service->>Service: Update Question Score & Save to DB
    Service-->>API: InterviewQuestionDto
    API-->>Candidate: 200 OK Response
```

---

## 🛠 Tech Stack & Key Features

- **Language & Runtime**: Java 21 LTS
- **Core Framework**: Spring Boot 3.3.2
- **AI Integration**: Spring AI (`ChatModel`, `PromptTemplate`, `BeanOutputConverter`) with resilient automated fallback scoring.
- **Security**: Spring Security 6, Stateless JWT (JJWT `0.12.5`), BCrypt Password Hashing, RBAC (`ROLE_ADMIN`, `ROLE_USER`).
- **Data & Persistence**: Spring Data JPA, Hibernate 6, MySQL 8.0, dynamic JPA `Specification` queries, native SQL random sampling.
- **Testing**: JUnit 5, Mockito, Spring Boot MockMvc, H2 in-memory database.
- **DevOps & Infrastructure**: Docker, Multi-stage `Dockerfile`, Docker Compose, GitHub Actions CI/CD pipeline.
- **Documentation**: Springdoc OpenAPI 3.0 (Swagger UI at `/swagger-ui.html`).

---

## ⚡ Quick Start Guide

### Prerequisites
- **Java 21 JDK**
- **Apache Maven 3.9+**
- **Docker & Docker Compose** (optional for containerized setup)

### Option A: Run via Docker Compose (Recommended)
Launch the MySQL database and the Spring Boot application in containerized isolation:
```bash
docker compose up -d
```
The API will be available immediately at `http://localhost:8081`.

### Option B: Local Maven Execution
1. Start local MySQL server or container:
   ```bash
   docker compose up -d mysql
   ```
2. Build and run the application:
   ```bash
   mvn clean package -DskipTests
   java -jar target/interview-ai-platform-0.0.1-SNAPSHOT.jar
   ```

3. Open Swagger API Documentation:
   Visit `http://localhost:8081/swagger-ui.html`

---

## 🔑 Default Seeded Credentials

Upon initial startup, `DataInitializer.java` automatically seeds the database:

- **Admin Account**:
  - Email: `admin@interviewai.com`
  - Password: `Admin@12345`
  - Role: `ROLE_ADMIN`

---

## 🛰 REST API Endpoint Reference

| Module | Method | Endpoint | Description | Auth Required |
| :--- | :--- | :--- | :--- | :--- |
| **Auth** | `POST` | `/api/v1/auth/register` | Register new user account | Public |
| **Auth** | `POST` | `/api/v1/auth/login` | Authenticate & get JWT Bearer token | Public |
| **Auth** | `GET` | `/api/v1/auth/me` | Fetch authenticated user profile | User / Admin |
| **Category** | `GET` | `/api/v1/categories` | List technical categories | Public |
| **Category** | `POST` | `/api/v1/categories` | Create new category | `ROLE_ADMIN` |
| **Question** | `GET` | `/api/v1/questions` | Search/filter questions by category, difficulty, tag | Public |
| **Question** | `POST` | `/api/v1/questions` | Create question with tags | `ROLE_ADMIN` |
| **Interview** | `POST` | `/api/v1/interviews/start` | Start N-question random mock interview | User / Admin |
| **Interview** | `POST` | `/api/v1/interviews/{id}/submit` | Submit candidate answer (triggers AI grading) | User / Admin |
| **Interview** | `POST` | `/api/v1/interviews/{id}/complete` | Finalize interview session & compute score | User / Admin |
| **Spring AI** | `GET` | `/api/v1/interviews/{sId}/questions/{qId}/hint` | Generate contextual AI hint | User / Admin |
| **Spring AI** | `POST` | `/api/v1/interviews/questions/{qId}/similar` | Synthesize similar interview question | User / Admin |
| **Dashboard** | `GET` | `/api/v1/dashboard/summary` | Get performance summary & weak/strong topics | User / Admin |

---

## 🧪 Testing & Code Quality

The repository includes unit test suites and integration tests powered by JUnit 5, Mockito, and Spring Boot MockMvc.

Run the test suite locally:
```bash
mvn clean test
```

### Test Results Summary:
- **`AuthServiceTest`**: Validates registration, duplicate email handling, and authentication.
- **`InterviewSessionServiceTest`**: Validates session initialization, answer submission, Spring AI grading integration, and score calculation.
- **`AiEvaluationServiceTest`**: Validates prompt execution and intelligent fallback evaluation mechanisms.
- **`AuthControllerTest`**: Validates HTTP status codes, security filters, and JSON serialization.

---

## 👨‍💻 Author

**Java Backend Developer Portfolio Project**  
Crafted by a **B.Tech Computer Science & Engineering (4th Year)** student focused on building scalable, production-grade Spring Boot microservices and AI-driven platforms.
