package com.ExamPlatform.ExamPlatform.dto;



import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TestResultDTO {
    private Long sessionId;
    private String studentName;
    private String studentEmail;
    private String topic;
    private int totalQuestions;
    private int correctAnswers;
    private double scorePercentage;
    private String status;
    private List<QuestionReviewDTO> review; // full breakdown, revealed only now
}