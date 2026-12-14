package com.careerforge.backend.repository;

import com.careerforge.backend.entity.AICareerGuidance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AICareerGuidanceRepository extends JpaRepository<AICareerGuidance, Long> {

    List<AICareerGuidance> findByStudent_IdOrderByCreatedAtDesc(Long studentId);
}
