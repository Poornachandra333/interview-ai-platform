package com.interviewai.platform.config;

import com.interviewai.platform.modules.question.entity.Category;
import com.interviewai.platform.modules.question.entity.DifficultyLevel;
import com.interviewai.platform.modules.question.entity.Question;
import com.interviewai.platform.modules.question.entity.Tag;
import com.interviewai.platform.modules.question.repository.CategoryRepository;
import com.interviewai.platform.modules.question.repository.QuestionRepository;
import com.interviewai.platform.modules.question.repository.TagRepository;
import com.interviewai.platform.modules.user.entity.Role;
import com.interviewai.platform.modules.user.entity.User;
import com.interviewai.platform.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final QuestionRepository questionRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        log.info("Checking data initialization...");

        // 1. Initialize Admin User
        if (!userRepository.existsByEmail("admin@interviewai.com")) {
            User admin = User.builder()
                    .fullName("System Admin")
                    .email("admin@interviewai.com")
                    .password(passwordEncoder.encode("Admin@12345"))
                    .role(Role.ROLE_ADMIN)
                    .build();
            userRepository.save(admin);
            log.info("Initialized default admin user: admin@interviewai.com");
        }

        // 2. Initialize Categories & Questions if database is empty
        if (categoryRepository.count() == 0) {
            log.info("Seeding initial categories, tags, and interview questions...");

            Category javaCat = categoryRepository.save(Category.builder()
                    .name("Java")
                    .description("Core Java 21 LTS features, JVM, concurrency, and OOP principles")
                    .build());

            Category springCat = categoryRepository.save(Category.builder()
                    .name("Spring Boot & Microservices")
                    .description("Spring Boot 3, Dependency Injection, JPA, Security, and Microservices Architecture")
                    .build());

            Category sysDesignCat = categoryRepository.save(Category.builder()
                    .name("System Design & Architecture")
                    .description("Distributed systems, caching, database indexing, and scalability")
                    .build());

            Tag java21Tag = getOrCreateTag("java-21");
            Tag concurrencyTag = getOrCreateTag("concurrency");
            Tag springSecurityTag = getOrCreateTag("spring-security");
            Tag jpaTag = getOrCreateTag("jpa");
            Tag cachingTag = getOrCreateTag("caching");

            // Java Question 1
            questionRepository.save(Question.builder()
                    .title("Explain Virtual Threads (Project Loom) in Java 21 and how they differ from Platform Threads")
                    .problemDescription("Describe the architectural differences between JVM Virtual Threads and traditional OS-managed Platform Threads. Explain how Virtual Threads achieve high throughput in I/O-bound applications.")
                    .expectedKeyPoints("Carrier threads, unmounting during blocking I/O, lightweight memory footprint (few KB vs ~1MB stack), Continuation mechanism, ContinuationScope.")
                    .difficulty(DifficultyLevel.MEDIUM)
                    .category(javaCat)
                    .tags(Set.of(java21Tag, concurrencyTag))
                    .build());

            // Java Question 2
            questionRepository.save(Question.builder()
                    .title("What are Java Records and Sealed Classes? How do they improve domain modeling?")
                    .problemDescription("Explain how Records reduce boilerplate for immutable data carriers and how Sealed Classes enforce restricted class hierarchies in Java 21.")
                    .expectedKeyPoints("Immutable fields, automatic equals/hashCode/toString, pattern matching with switch, sealed permits clause, algebraic data types.")
                    .difficulty(DifficultyLevel.EASY)
                    .category(javaCat)
                    .tags(Set.of(java21Tag))
                    .build());

            // Spring Question 1
            questionRepository.save(Question.builder()
                    .title("Explain Spring Security 6 SecurityFilterChain and Stateless JWT Authentication Flow")
                    .problemDescription("Describe how Spring Security intercepts requests using standard filters. Explain how custom OncePerRequestFilter validates JWT Bearer tokens and establishes SecurityContext.")
                    .expectedKeyPoints("DelegatingFilterProxy, SecurityFilterChain bean, SecurityContextHolder, UsernamePasswordAuthenticationToken, SessionCreationPolicy.STATELESS, JwtAuthenticationEntryPoint.")
                    .difficulty(DifficultyLevel.HARD)
                    .category(springCat)
                    .tags(Set.of(springSecurityTag))
                    .build());

            // Spring Question 2
            questionRepository.save(Question.builder()
                    .title("How does Spring Data JPA manage Lazy vs Eager Loading and how to solve the N+1 Query Problem?")
                    .problemDescription("Explain the performance implications of fetch types in Hibernate. Demonstrate solutions to eliminate the N+1 SELECT query problem.")
                    .expectedKeyPoints("FetchType.LAZY vs EAGER, JPQL JOIN FETCH, EntityGraph, QueryHints, DTO Projection.")
                    .difficulty(DifficultyLevel.MEDIUM)
                    .category(springCat)
                    .tags(Set.of(jpaTag))
                    .build());

            // System Design Question 1
            questionRepository.save(Question.builder()
                    .title("Design a Distributed Caching Strategy using Redis for a High-Traffic REST API")
                    .problemDescription("Explain Cache-Aside, Write-Through, and Write-Behind strategies. Discuss handling cache stampede (thundering herd) and cache invalidation policies.")
                    .expectedKeyPoints("Cache-Aside pattern, TTL expiration, Distributed locks (Redlock), Redis cluster sharding, Eviction policies (LRU/LFU), Mutex locks.")
                    .difficulty(DifficultyLevel.HARD)
                    .category(sysDesignCat)
                    .tags(Set.of(cachingTag))
                    .build());

            log.info("Data seeding completed successfully!");
        }
    }

    private Tag getOrCreateTag(String name) {
        return tagRepository.findByName(name)
                .orElseGet(() -> tagRepository.save(Tag.builder().name(name).build()));
    }
}
