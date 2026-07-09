package com.ExamPlatform.ExamPlatform.Repository;




import org.springframework.data.jpa.repository.JpaRepository;

import com.ExamPlatform.ExamPlatform.Entity.TestSession;

public interface TestSessionRepository extends JpaRepository<TestSession, Long> {
}