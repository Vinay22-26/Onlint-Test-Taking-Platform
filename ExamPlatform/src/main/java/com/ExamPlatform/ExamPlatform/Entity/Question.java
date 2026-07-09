package com.ExamPlatform.ExamPlatform.Entity;



import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "questions")
@Data
@NoArgsConstructor
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_session_id", nullable = false)
    private TestSession testSession;

    @Column(nullable = false)
    private int questionOrder; // 0-based position in the test

    @Lob
    @Column(nullable = false, columnDefinition = "TEXT")
    private String questionText;

    @Column(nullable = false)
    private String optionA;

    @Column(nullable = false)
    private String optionB;

    @Column(nullable = false)
    private String optionC;

    @Column(nullable = false)
    private String optionD;

    // Never sent to the frontend until the test is over
    @Column(nullable = false, length = 1)
    private String correctOption;

    // Filled in as the student answers, but NOT graded/revealed until the end
    @Column(length = 1)
    private String selectedOption;

    @Column(nullable = false)
    private boolean answered = false;
}