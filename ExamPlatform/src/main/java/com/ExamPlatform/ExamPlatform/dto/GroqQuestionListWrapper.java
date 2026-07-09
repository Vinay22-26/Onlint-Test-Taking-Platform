package com.ExamPlatform.ExamPlatform.dto;



import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GroqQuestionListWrapper {
    private List<GroqQuestionDTO> questions;
}