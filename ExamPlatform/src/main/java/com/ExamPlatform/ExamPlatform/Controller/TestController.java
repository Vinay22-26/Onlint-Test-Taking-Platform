package com.ExamPlatform.ExamPlatform.Controller;




import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ExamPlatform.ExamPlatform.Service.TestService;
import com.ExamPlatform.ExamPlatform.dto.QuestionResponseDTO;
import com.ExamPlatform.ExamPlatform.dto.StartTestRequest;
import com.ExamPlatform.ExamPlatform.dto.SubmitAnswerRequest;
import com.ExamPlatform.ExamPlatform.dto.SubmitAnswerResponse;
import com.ExamPlatform.ExamPlatform.dto.TestResultDTO;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/test")
 
public class TestController {

    private final TestService testService;

    public TestController(TestService testService) {
        this.testService = testService;
    }

    @PostMapping("/start")
    public ResponseEntity<QuestionResponseDTO> startTest(@Valid @RequestBody StartTestRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(testService.startTest(request));
    }

    @PostMapping("/{sessionId}/answer")
    public ResponseEntity<SubmitAnswerResponse> submitAnswer(
            @PathVariable Long sessionId,
            @Valid @RequestBody SubmitAnswerRequest request) {
        return ResponseEntity.ok(testService.submitAnswer(sessionId, request));
    }

    @GetMapping("/{sessionId}/current-question")
    public ResponseEntity<QuestionResponseDTO> getCurrentQuestion(@PathVariable Long sessionId) {
        return ResponseEntity.ok(testService.getCurrentQuestion(sessionId));
    }

    @GetMapping("/{sessionId}/result")
    public ResponseEntity<TestResultDTO> getResult(@PathVariable Long sessionId) {
        return ResponseEntity.ok(testService.getResult(sessionId));
    }
}