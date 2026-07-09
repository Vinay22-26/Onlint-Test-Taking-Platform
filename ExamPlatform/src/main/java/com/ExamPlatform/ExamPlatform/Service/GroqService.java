package com.ExamPlatform.ExamPlatform.Service;


import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import com.ExamPlatform.ExamPlatform.dto.GroqQuestionDTO;
import com.ExamPlatform.ExamPlatform.dto.GroqQuestionListWrapper;
import com.ExamPlatform.ExamPlatform.exception.GroqApiException;

import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

@Service
@Slf4j
public class GroqService {

    private final RestTemplate restTemplate;
    private final Object objectMapper;

    @Value("${groq.api.key}")
    private String apiKey;

    @Value("${groq.api.url}")
    private String apiUrl;

    @Value("${groq.model}")
    private String model;

    public GroqService(RestTemplate groqRestTemplate, ObjectMapper objectMapper) {
        this.restTemplate = groqRestTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * Asks Groq to generate `count` MCQ aptitude questions on `topic` and
     * returns them fully parsed. This is called ONCE per test (not once per
     * question) so a single, moderately sized request replaces the test's
     * question bank up front -- the "one question at a time" UX the frontend
     * offers is just pagination over data we already have, which avoids
     * having to make a live Groq call (and risk a timeout/crash) every time
     * a student submits an answer.
     */
    public List<GroqQuestionDTO> generateQuestions(String topic, int count) {
        String prompt = buildPrompt(topic, count);

        Map<String, Object> requestBody = Map.of(
                "model", model,
                "temperature", 0.7,
                "response_format", Map.of("type", "json_object"),
                "messages", List.of(
                        Map.of(
                                "role", "system",
                                "content", "You are an expert aptitude test question setter. " +
                                        "You always respond with strict, valid JSON only -- no markdown, no commentary."
                        ),
                        Map.of("role", "user", "content", prompt)
                )
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        Map<String, Object> response;
        try {
            ResponseEntity<Map> raw = restTemplate.postForEntity(apiUrl, entity, Map.class);
            response = raw.getBody();
        } catch (HttpStatusCodeException ex) {
            log.error("Groq API returned {}: {}", ex.getStatusCode(), ex.getResponseBodyAsString());
            throw new GroqApiException("Groq API call failed with status " + ex.getStatusCode());
        } catch (Exception ex) {
            log.error("Groq API call failed", ex);
            throw new GroqApiException("Could not reach Groq API: " + ex.getMessage(), ex);
        }

        String content = extractContent(response);
        List<GroqQuestionDTO> questions = parseQuestions(content);

        if (questions.isEmpty()) {
            throw new GroqApiException("Groq returned no usable questions");
        }
        return questions;
    }

    @SuppressWarnings("unchecked")
    private String extractContent(Map<String, Object> response) {
        try {
            List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
            Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
            return (String) message.get("content");
        } catch (Exception ex) {
            log.error("Unexpected Groq response shape: {}", response);
            throw new GroqApiException("Could not parse Groq response structure");
        }
    }

    private List<GroqQuestionDTO> parseQuestions(String content) {
        try {
            GroqQuestionListWrapper wrapper = ((ObjectMapper) objectMapper).readValue(content, GroqQuestionListWrapper.class);
            return wrapper.getQuestions() != null ? wrapper.getQuestions() : List.of();
        } catch (Exception ex) {
            log.error("Failed to parse Groq JSON content: {}", content, ex);
            throw new GroqApiException("Groq returned malformed JSON: " + ex.getMessage());
        }
    }

    private String buildPrompt(String topic, int count) {
        return """
                Generate exactly %d multiple-choice aptitude test questions on the topic: "%s".

                Rules:
                - Each question must have exactly 4 options (A, B, C, D).
                - Only one option is correct.
                - Vary the difficulty from easy to moderately hard.
                - Do not repeat questions.
                - Keep each question and option concise (plain text, no markdown).

                Respond with ONLY valid JSON in exactly this shape, no extra text:
                {
                  "questions": [
                    {
                      "questionText": "string",
                      "optionA": "string",
                      "optionB": "string",
                      "optionC": "string",
                      "optionD": "string",
                      "correctOption": "A"
                    }
                  ]
                }
                """.formatted(count, topic);
    }
}