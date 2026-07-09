package com.ExamPlatform.ExamPlatform.dto;



import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class SubmitAnswerRequest {

    @NotNull(message = "questionOrder is required")
    private Integer questionOrder;

    @Pattern(regexp = "[ABCD]", message = "selectedOption must be one of A, B, C, D")
    private String selectedOption;
}