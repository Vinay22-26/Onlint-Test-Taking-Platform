package com.ExamPlatform.ExamPlatform.dto;



import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class StartTestRequest {

    @NotBlank(message = "studentName is required")
    private String studentName;

    @NotBlank(message = "studentEmail is required")
    @Email(message = "studentEmail must be a valid email")
    private String studentEmail;

    @NotBlank(message = "topic is required")
    private String topic;

    @Min(value = 1, message = "numberOfQuestions must be at least 1")
    @Max(value = 25, message = "numberOfQuestions must not exceed 25")
    private int numberOfQuestions = 10;
}