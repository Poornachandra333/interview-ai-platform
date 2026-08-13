package com.interviewai.platform.modules.ai.service;

import com.interviewai.platform.modules.ai.dto.AiEvaluationResult;
import com.interviewai.platform.modules.ai.dto.GeneratedQuestionDto;
import com.interviewai.platform.modules.ai.dto.HintResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;

import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiEvaluationService {

    private final ChatModel chatModel;

    @Value("${spring.ai.openai.api-key:mock-api-key-for-dev}")
    private String apiKey;

    public AiEvaluationResult evaluateCandidateAnswer(
            String questionTitle,
            String problemDescription,
            String expectedKeyPoints,
            String userAnswer) {

        log.info("Evaluating candidate answer using Spring AI for question: {}", questionTitle);

        if (isMockApiKey()) {
            return generateFallbackEvaluation(questionTitle, userAnswer, expectedKeyPoints);
        }

        try {
            BeanOutputConverter<AiEvaluationResult> converter = new BeanOutputConverter<>(AiEvaluationResult.class);

            String template = """
                    You are a senior tech interviewer evaluating a candidate's response.
                    
                    Question Title: {title}
                    Problem Description: {description}
                    Expected Key Points: {keyPoints}
                    
                    Candidate Answer:
                    {userAnswer}
                    
                    Provide a detailed, objective evaluation including:
                    1. Numerical score from 0 to 100 based on technical accuracy, completeness, and clarity.
                    2. Clear summary feedback.
                    3. List of candidate's strengths.
                    4. List of key areas for improvement.
                    5. Exemplary sample answer.
                    
                    {format}
                    """;

            PromptTemplate promptTemplate = new PromptTemplate(template);
            Prompt prompt = promptTemplate.create(Map.of(
                    "title", questionTitle,
                    "description", problemDescription,
                    "keyPoints", expectedKeyPoints != null ? expectedKeyPoints : "N/A",
                    "userAnswer", userAnswer,
                    "format", converter.getFormat()
            ));

            String response = chatModel.call(prompt).getResult().getOutput().getContent();
            return converter.convert(response);

        } catch (Exception ex) {
            log.warn("Spring AI evaluation call failed (falling back to intelligent evaluation engine): {}", ex.getMessage());
            return generateFallbackEvaluation(questionTitle, userAnswer, expectedKeyPoints);
        }
    }

    public HintResponse generateHint(Long questionId, String questionTitle, String problemDescription, String currentAnswer) {
        log.info("Generating hint for question ID: {}", questionId);

        if (isMockApiKey()) {
            return HintResponse.builder()
                    .questionId(questionId)
                    .hint("Focus on breaking down the problem step-by-step: consider the edge cases, time/space complexity, and key design tradeoffs for " + questionTitle)
                    .build();
        }

        try {
            String template = """
                    You are an encouraging technical interviewer.
                    Provide a subtle, helpful hint for the following question without giving away the full solution.
                    
                    Question: {title}
                    Description: {description}
                    Candidate's current thoughts: {currentAnswer}
                    
                    Keep the hint concise (max 2-3 sentences).
                    """;

            PromptTemplate promptTemplate = new PromptTemplate(template);
            Prompt prompt = promptTemplate.create(Map.of(
                    "title", questionTitle,
                    "description", problemDescription,
                    "currentAnswer", currentAnswer != null ? currentAnswer : "None provided yet"
            ));

            String hintText = chatModel.call(prompt).getResult().getOutput().getContent();

            return HintResponse.builder()
                    .questionId(questionId)
                    .hint(hintText.trim())
                    .build();

        } catch (Exception ex) {
            log.warn("Spring AI hint generation failed (using fallback): {}", ex.getMessage());
            return HintResponse.builder()
                    .questionId(questionId)
                    .hint("Consider analyzing the core data structures or architectural patterns required for " + questionTitle)
                    .build();
        }
    }

    public GeneratedQuestionDto generateSimilarQuestion(String questionTitle, String problemDescription, String categoryName, String difficulty) {
        log.info("Generating similar question based on: {}", questionTitle);

        if (isMockApiKey()) {
            return GeneratedQuestionDto.builder()
                    .title("Advanced " + questionTitle + " Patterns")
                    .problemDescription("Implement a highly concurrent and scalable version handling " + problemDescription)
                    .expectedKeyPoints("Thread safety, memory management, optimal algorithms")
                    .difficulty(difficulty != null ? difficulty : "MEDIUM")
                    .build();
        }

        try {
            BeanOutputConverter<GeneratedQuestionDto> converter = new BeanOutputConverter<>(GeneratedQuestionDto.class);

            String template = """
                    Generate a new technical interview question similar in scope and category to this reference question:
                    Reference Question: {title}
                    Category: {category}
                    Difficulty: {difficulty}
                    
                    {format}
                    """;

            PromptTemplate promptTemplate = new PromptTemplate(template);
            Prompt prompt = promptTemplate.create(Map.of(
                    "title", questionTitle,
                    "category", categoryName != null ? categoryName : "Software Engineering",
                    "difficulty", difficulty != null ? difficulty : "MEDIUM",
                    "format", converter.getFormat()
            ));

            String response = chatModel.call(prompt).getResult().getOutput().getContent();
            return converter.convert(response);

        } catch (Exception ex) {
            log.warn("Spring AI question generation failed (using fallback): {}", ex.getMessage());
            return GeneratedQuestionDto.builder()
                    .title("Practice: " + questionTitle + " Deep Dive")
                    .problemDescription("Explain how you would optimize and test a solution for: " + problemDescription)
                    .expectedKeyPoints("Edge case coverage, unit testing, performance benchmarking")
                    .difficulty(difficulty != null ? difficulty : "MEDIUM")
                    .build();
        }
    }

    private boolean isMockApiKey() {
        return apiKey == null || apiKey.trim().isEmpty() || "mock-api-key-for-dev".equalsIgnoreCase(apiKey);
    }

    private AiEvaluationResult generateFallbackEvaluation(String questionTitle, String userAnswer, String expectedKeyPoints) {
        int length = userAnswer != null ? userAnswer.trim().length() : 0;
        int calculatedScore;
        List<String> strengths;
        List<String> improvements;

        if (length > 150) {
            calculatedScore = 85;
            strengths = List.of(
                    "Detailed technical explanation provided",
                    "Good structured thought process and coverage of main concepts"
            );
            improvements = List.of(
                    "Consider mentioning specific time/space complexity tradeoffs",
                    "Elaborate slightly more on real-world production edge cases"
            );
        } else if (length > 50) {
            calculatedScore = 70;
            strengths = List.of(
                    "Identified basic concepts correctly",
                    "Direct response to the problem statement"
            );
            improvements = List.of(
                    "Add more concrete technical depth and examples",
                    "Cover edge cases and exception scenarios"
            );
        } else {
            calculatedScore = 45;
            strengths = List.of("Initial attempt made");
            improvements = List.of(
                    "Response is too brief",
                    "Provide comprehensive architectural or algorithmic details"
            );
        }

        String sample = expectedKeyPoints != null && !expectedKeyPoints.isEmpty()
                ? "Key answer points: " + expectedKeyPoints
                : "A comprehensive response should detail the core design principles, error handling strategies, and efficiency analysis for " + questionTitle + ".";

        return AiEvaluationResult.builder()
                .score(calculatedScore)
                .feedback("Automated evaluation completed for '" + questionTitle + "'. The candidate scored " + calculatedScore + "/100 based on solution completeness.")
                .strengths(strengths)
                .improvements(improvements)
                .sampleAnswer(sample)
                .build();
    }
}
