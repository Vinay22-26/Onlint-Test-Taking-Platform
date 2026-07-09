package com.ExamPlatform.ExamPlatform.Entity;



import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;





@Entity
@Table(name = "test_sessions")
@Data
@NoArgsConstructor
public class TestSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String studentName;

    // Comes from your Gmail+OTP login on the frontend (localStorage for now).
    // Not validated against any User table since you aren't persisting users yet.
    @Column(nullable = false)
    private String studentEmail;

    @Column(nullable = false)
    private String topic;

    @Column(nullable = false)
    private int totalQuestions;

    // Index (0-based) of the question the student should see next
    @Column(nullable = false)
    private int currentQuestionIndex = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TestStatus status = TestStatus.IN_PROGRESS;

    @Column(nullable = false)
    private LocalDateTime startTime = LocalDateTime.now();

    private LocalDateTime endTime;

    @OneToMany(mappedBy = "testSession", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("questionOrder ASC")
    private List<Question> questions = new ArrayList<>();

    public enum TestStatus {
        IN_PROGRESS, COMPLETED
    }
}
