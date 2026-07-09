package com.ExamPlatform.ExamPlatform.Service;




import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ExamPlatform.ExamPlatform.Entity.Question;
import com.ExamPlatform.ExamPlatform.Entity.TestSession;
import com.ExamPlatform.ExamPlatform.Repository.QuestionRepository;
import com.ExamPlatform.ExamPlatform.Repository.TestSessionRepository;
import com.ExamPlatform.ExamPlatform.dto.GroqQuestionDTO;
import com.ExamPlatform.ExamPlatform.dto.QuestionResponseDTO;
import com.ExamPlatform.ExamPlatform.dto.QuestionReviewDTO;
import com.ExamPlatform.ExamPlatform.dto.StartTestRequest;
import com.ExamPlatform.ExamPlatform.dto.SubmitAnswerRequest;
import com.ExamPlatform.ExamPlatform.dto.SubmitAnswerResponse;
import com.ExamPlatform.ExamPlatform.dto.TestResultDTO;
import com.ExamPlatform.ExamPlatform.exception.ResourceNotFoundException;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class TestService {

    private final GroqService groqService;
    private final TestSessionRepository testSessionRepository;
    private final QuestionRepository questionRepository;

    public TestService(GroqService groqService,
                        TestSessionRepository testSessionRepository,
                        QuestionRepository questionRepository) {
        this.groqService = groqService;
        this.testSessionRepository = testSessionRepository;
        this.questionRepository = questionRepository;
    }

    @Transactional
    public QuestionResponseDTO startTest(StartTestRequest request) {
        List<GroqQuestionDTO> generated = groqService.generateQuestions(
                request.getTopic(), request.getNumberOfQuestions());

        TestSession session = new TestSession();
        session.setStudentName(request.getStudentName());
        session.setStudentEmail(request.getStudentEmail());
        session.setTopic(request.getTopic());
        session.setTotalQuestions(generated.size());
        session.setCurrentQuestionIndex(0);
        session.setStatus(TestSession.TestStatus.IN_PROGRESS);
        session = testSessionRepository.save(session);

        int order = 0;
        for (GroqQuestionDTO g : generated) {
            Question q = new Question();
            q.setTestSession(session);
            q.setQuestionOrder(order++);
            q.setQuestionText(g.getQuestionText());
            q.setOptionA(g.getOptionA());
            q.setOptionB(g.getOptionB());
            q.setOptionC(g.getOptionC());
            q.setOptionD(g.getOptionD());
            q.setCorrectOption(normalizeOption(g.getCorrectOption()));
            questionRepository.save(q);
        }

        Question first = questionRepository
                .findByTestSessionAndQuestionOrder(session, 0)
                .orElseThrow(() -> new ResourceNotFoundException("No questions were generated"));

        return toQuestionResponse(first, session);
    }

    /**
     * Just records the answer and advances the pointer. No grading, no
     * "correct/incorrect" reveal here -- that all happens once, at the end,
     * in buildResult().
     */
    @Transactional
    public SubmitAnswerResponse submitAnswer(Long sessionId, SubmitAnswerRequest request) {
        TestSession session = getSessionOrThrow(sessionId);

        if (session.getStatus() == TestSession.TestStatus.COMPLETED) {
            throw new IllegalStateException("This test has already been completed");
        }

        if (request.getQuestionOrder() != session.getCurrentQuestionIndex()) {
            throw new IllegalStateException(
                    "Expected an answer for question " + session.getCurrentQuestionIndex()
                            + " but received one for question " + request.getQuestionOrder());
        }

        Question question = questionRepository
                .findByTestSessionAndQuestionOrder(session, request.getQuestionOrder())
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));

        question.setSelectedOption(request.getSelectedOption());
        question.setAnswered(true);
        questionRepository.save(question);

        int nextIndex = session.getCurrentQuestionIndex() + 1;
        session.setCurrentQuestionIndex(nextIndex);

        boolean isLastQuestion = nextIndex >= session.getTotalQuestions();

        if (isLastQuestion) {
            session.setStatus(TestSession.TestStatus.COMPLETED);
            session.setEndTime(LocalDateTime.now());
            testSessionRepository.save(session);
            // Grading happens right here, once, now that every answer is in.
            return new SubmitAnswerResponse(true, null, buildResult(session));
        }

        testSessionRepository.save(session);
        Question next = questionRepository
                .findByTestSessionAndQuestionOrder(session, nextIndex)
                .orElseThrow(() -> new ResourceNotFoundException("Next question not found"));

        return new SubmitAnswerResponse(false, toQuestionResponse(next, session), null);
    }

    @Transactional(readOnly = true)
    public TestResultDTO getResult(Long sessionId) {
        TestSession session = getSessionOrThrow(sessionId);
        return buildResult(session);
    }

    @Transactional(readOnly = true)
    public QuestionResponseDTO getCurrentQuestion(Long sessionId) {
        TestSession session = getSessionOrThrow(sessionId);
        if (session.getStatus() == TestSession.TestStatus.COMPLETED) {
            throw new IllegalStateException("This test has already been completed");
        }
        Question current = questionRepository
                .findByTestSessionAndQuestionOrder(session, session.getCurrentQuestionIndex())
                .orElseThrow(() -> new ResourceNotFoundException("Current question not found"));
        return toQuestionResponse(current, session);
    }

    private TestSession getSessionOrThrow(Long sessionId) {
        return testSessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Test session not found: " + sessionId));
    }

    /**
     * The one place grading happens: walks every question, compares
     * selectedOption to correctOption, tallies the score, and builds the
     * full review list.
     */
    private TestResultDTO buildResult(TestSession session) {
        List<Question> questions = questionRepository.findByTestSessionOrderByQuestionOrderAsc(session);

        List<QuestionReviewDTO> review = questions.stream()
                .map(q -> new QuestionReviewDTO(
                        q.getQuestionOrder(),
                        q.getQuestionText(),
                        q.getOptionA(),
                        q.getOptionB(),
                        q.getOptionC(),
                        q.getOptionD(),
                        q.getCorrectOption(),
                        q.getSelectedOption(),
                        q.getSelectedOption() != null
                                && q.getSelectedOption().equalsIgnoreCase(q.getCorrectOption())
                ))
                .collect(Collectors.toList());

        int correctCount = (int) review.stream().filter(QuestionReviewDTO::isCorrect).count();
        double percentage = questions.isEmpty() ? 0 : (correctCount * 100.0) / questions.size();

        return new TestResultDTO(
                session.getId(),
                session.getStudentName(),
                session.getStudentEmail(),
                session.getTopic(),
                session.getTotalQuestions(),
                correctCount,
                Math.round(percentage * 100) / 100.0,
                session.getStatus().name(),
                review
        );
    }

    private QuestionResponseDTO toQuestionResponse(Question q, TestSession session) {
        return new QuestionResponseDTO(
                session.getId(),
                q.getQuestionOrder(),
                session.getTotalQuestions(),
                q.getQuestionText(),
                q.getOptionA(),
                q.getOptionB(),
                q.getOptionC(),
                q.getOptionD()
        );
    }

    private String normalizeOption(String option) {
        if (option == null || option.isBlank()) {
            throw new IllegalStateException("Groq returned a question with no correctOption");
        }
        return option.trim().substring(0, 1).toUpperCase();
    }
}