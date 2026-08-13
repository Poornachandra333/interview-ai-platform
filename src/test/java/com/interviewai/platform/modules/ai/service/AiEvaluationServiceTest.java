package com.interviewai.platform.modules.ai.service;

import com.interviewai.platform.modules.ai.dto.AiEvaluationResult;
import com.interviewai.platform.modules.ai.dto.GeneratedQuestionDto;
import com.interviewai.platform.modules.ai.dto.HintResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.model.ChatModel;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AiEvaluationServiceTest {

    @Mock
    private ChatModel chatModel;

    private AiEvaluationService aiEvaluationService;

    @BeforeEach
    void setUp() {
        aiEvaluationService = new AiEvaluationService(chatModel);
    }

    @Test
    @DisplayName("Should evaluate candidate detailed answer using intelligent fallback when mock API key is set")
    void evaluateCandidateAnswer_FallbackDetailedAnswer() {
        String title = "Java Memory Model & Garbage Collection";
        String description = "Explain how JVM garbage collection works and the difference between Heap and Stack.";
        String expectedKeyPoints = "Heap vs Stack memory allocation, Eden space, Survivor spaces, Tenured generation, G1 GC algorithm.";
        String userAnswer = "JVM memory is split into Heap and Stack. Stack stores primitive variables and method frames, while Heap stores object instances. Garbage Collection reclaims unreferenced objects in Heap memory using algorithms like G1 GC.";

        AiEvaluationResult result = aiEvaluationService.evaluateCandidateAnswer(title, description, expectedKeyPoints, userAnswer);

        assertNotNull(result);
        assertEquals(85, result.getScore());
        assertFalse(result.getStrengths().isEmpty());
        assertFalse(result.getImprovements().isEmpty());
        assertTrue(result.getFeedback().contains("Automated evaluation completed"));
    }

    @Test
    @DisplayName("Should evaluate candidate brief answer with lower score")
    void evaluateCandidateAnswer_BriefAnswer() {
        String title = "Java Interfaces vs Abstract Classes";
        String description = "Differentiate interface from abstract class in Java.";
        String keyPoints = "Multiple inheritance, default methods, abstract methods";
        String briefAnswer = "Interfaces allow multiple inheritance.";

        AiEvaluationResult result = aiEvaluationService.evaluateCandidateAnswer(title, description, keyPoints, briefAnswer);

        assertNotNull(result);
        assertEquals(45, result.getScore());
        assertTrue(result.getImprovements().stream().anyMatch(i -> i.contains("Response is too brief")));
    }

    @Test
    @DisplayName("Should generate contextual hint for interview question")
    void generateHint_Success() {
        HintResponse hint = aiEvaluationService.generateHint(10L, "Binary Tree Traversal", "Inorder tree traversal using recursion or stack", "I am thinking about using recursion");

        assertNotNull(hint);
        assertEquals(10L, hint.getQuestionId());
        assertNotNull(hint.getHint());
        assertTrue(hint.getHint().contains("Binary Tree Traversal"));
    }

    @Test
    @DisplayName("Should generate similar interview question")
    void generateSimilarQuestion_Success() {
        GeneratedQuestionDto question = aiEvaluationService.generateSimilarQuestion("Spring Boot Dependency Injection", "How @Autowired works", "Spring Framework", "MEDIUM");

        assertNotNull(question);
        assertNotNull(question.getTitle());
        assertEquals("MEDIUM", question.getDifficulty());
    }
}
