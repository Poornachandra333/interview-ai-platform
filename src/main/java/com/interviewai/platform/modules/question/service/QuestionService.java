package com.interviewai.platform.modules.question.service;

import com.interviewai.platform.common.api.PageResponse;
import com.interviewai.platform.common.exception.ResourceNotFoundException;
import com.interviewai.platform.modules.question.dto.QuestionRequest;
import com.interviewai.platform.modules.question.dto.QuestionResponse;
import com.interviewai.platform.modules.question.entity.Category;
import com.interviewai.platform.modules.question.entity.DifficultyLevel;
import com.interviewai.platform.modules.question.entity.Question;
import com.interviewai.platform.modules.question.entity.Tag;
import com.interviewai.platform.modules.question.mapper.QuestionMapper;
import com.interviewai.platform.modules.question.repository.CategoryRepository;
import com.interviewai.platform.modules.question.repository.QuestionRepository;
import com.interviewai.platform.modules.question.repository.TagRepository;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final QuestionMapper questionMapper;

    @Transactional
    public QuestionResponse createQuestion(QuestionRequest request) {
        log.info("Creating question with title: {}", request.getTitle());

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));

        Set<Tag> tags = getOrCreateTags(request.getTags());

        Question question = Question.builder()
                .title(request.getTitle())
                .problemDescription(request.getProblemDescription())
                .expectedKeyPoints(request.getExpectedKeyPoints())
                .difficulty(request.getDifficulty())
                .category(category)
                .tags(tags)
                .build();

        Question saved = questionRepository.save(question);
        return questionMapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public QuestionResponse getQuestionById(Long id) {
        Question question = questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question", "id", id));
        return questionMapper.toDto(question);
    }

    @Transactional(readOnly = true)
    public PageResponse<QuestionResponse> getQuestions(
            Long categoryId,
            DifficultyLevel difficulty,
            String tag,
            String search,
            Pageable pageable) {

        Specification<Question> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }

            if (difficulty != null) {
                predicates.add(cb.equal(root.get("difficulty"), difficulty));
            }

            if (StringUtils.hasText(tag)) {
                Join<Question, Tag> tagJoin = root.join("tags");
                predicates.add(cb.equal(cb.lower(tagJoin.get("name")), tag.toLowerCase()));
            }

            if (StringUtils.hasText(search)) {
                String searchPattern = "%" + search.toLowerCase() + "%";
                Predicate titlePredicate = cb.like(cb.lower(root.get("title")), searchPattern);
                Predicate descPredicate = cb.like(cb.lower(root.get("problemDescription")), searchPattern);
                predicates.add(cb.or(titlePredicate, descPredicate));
            }

            if (query != null) {
                query.distinct(true);
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Question> page = questionRepository.findAll(spec, pageable);
        List<QuestionResponse> dtos = page.getContent().stream()
                .map(questionMapper::toDto)
                .toList();

        return PageResponse.from(page, dtos);
    }

    @Transactional
    public QuestionResponse updateQuestion(Long id, QuestionRequest request) {
        log.info("Updating question ID: {}", id);

        Question existing = questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question", "id", id));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));

        Set<Tag> tags = getOrCreateTags(request.getTags());

        existing.setTitle(request.getTitle());
        existing.setProblemDescription(request.getProblemDescription());
        existing.setExpectedKeyPoints(request.getExpectedKeyPoints());
        existing.setDifficulty(request.getDifficulty());
        existing.setCategory(category);
        existing.setTags(tags);

        Question updated = questionRepository.save(existing);
        return questionMapper.toDto(updated);
    }

    @Transactional
    public void deleteQuestion(Long id) {
        log.info("Deleting question ID: {}", id);
        Question question = questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question", "id", id));
        questionRepository.delete(question);
    }

    private Set<Tag> getOrCreateTags(Set<String> tagNames) {
        Set<Tag> tags = new HashSet<>();
        if (tagNames == null || tagNames.isEmpty()) {
            return tags;
        }

        for (String name : tagNames) {
            String cleanName = name.trim().toLowerCase();
            if (StringUtils.hasText(cleanName)) {
                Tag tag = tagRepository.findByName(cleanName)
                        .orElseGet(() -> tagRepository.save(Tag.builder().name(cleanName).build()));
                tags.add(tag);
            }
        }
        return tags;
    }
}
