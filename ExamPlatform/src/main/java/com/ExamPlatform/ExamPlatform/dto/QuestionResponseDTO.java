package com.ExamPlatform.ExamPlatform.dto;



import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuestionResponseDTO {
    private Long sessionId;
    private int questionOrder;
    private int totalQuestions;
    private String questionText;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
}
