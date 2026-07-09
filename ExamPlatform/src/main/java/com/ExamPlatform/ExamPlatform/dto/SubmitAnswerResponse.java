package com.ExamPlatform.ExamPlatform.dto;



import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubmitAnswerResponse {
    private boolean testCompleted;
    private QuestionResponseDTO nextQuestion; // null when testCompleted = true
    private TestResultDTO result;             // null until testCompleted = true
}