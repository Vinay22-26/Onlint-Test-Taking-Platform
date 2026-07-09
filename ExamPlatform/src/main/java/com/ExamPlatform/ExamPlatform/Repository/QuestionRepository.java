package com.ExamPlatform.ExamPlatform.Repository;


import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

import com.ExamPlatform.ExamPlatform.Entity.Question;
import com.ExamPlatform.ExamPlatform.Entity.TestSession;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    Optional<Question> findByTestSessionAndQuestionOrder(TestSession testSession, int questionOrder);

    List<Question> findByTestSessionOrderByQuestionOrderAsc(TestSession testSession);
}