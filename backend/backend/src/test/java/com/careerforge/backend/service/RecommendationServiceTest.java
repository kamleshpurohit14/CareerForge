package com.careerforge.backend.service;

import com.careerforge.backend.dto.RecommendationResponse;
import com.careerforge.backend.entity.CareerAssessment;
import com.careerforge.backend.entity.Skill;
import com.careerforge.backend.entity.Student;
import com.careerforge.backend.repository.CareerAssessmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {

    @Mock
    private StudentAccessService studentAccessService;

    @Mock
    private CareerAssessmentRepository careerAssessmentRepository;

    @InjectMocks
    private RecommendationService recommendationService;

    private Student createStudent(Long id) {
        Student student = new Student();
        student.setId(id);
        student.setCareerGoal("Java Developer");
        return student;
    }

    private CareerAssessment createAssessment(String domain, Integer score) {
        CareerAssessment assessment = new CareerAssessment();
        assessment.setPreferredDomain(domain);
        assessment.setAssessmentScore(score);
        return assessment;
    }

    private Skill createSkill(String name) {
        Skill skill = new Skill();
        skill.setName(name);
        return skill;
    }

    @Test
    void studentCanGenerateOwnRecommendation() {
        Student student = createStudent(10L);

        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(student);
        when(careerAssessmentRepository.findByStudentId(10L))
                .thenReturn(Optional.empty());

        RecommendationResponse result =
                recommendationService.generateRecommendation(10L);

        assertEquals(10L, result.getStudentId());
        assertEquals("Software Developer", result.getPrimaryCareer());
        assertTrue(result.getRecommendedCareers()
                .contains("Java Backend Developer"));

        verify(studentAccessService).requireStudentAccess(10L);
    }

    @Test
    void studentCannotGenerateAnotherStudentsRecommendation() {
        when(studentAccessService.requireStudentAccess(20L))
                .thenThrow(new AccessDeniedException("Access denied"));

        assertThrows(
                AccessDeniedException.class,
                () -> recommendationService.generateRecommendation(20L)
        );

        verifyNoInteractions(careerAssessmentRepository);
    }

    @Test
    void adminCanGenerateRecommendationForAnotherStudent() {
        Student student = createStudent(20L);

        when(studentAccessService.requireStudentAccess(20L))
                .thenReturn(student);
        when(careerAssessmentRepository.findByStudentId(20L))
                .thenReturn(Optional.empty());

        RecommendationResponse result =
                recommendationService.generateRecommendation(20L);

        assertEquals(20L, result.getStudentId());
        assertEquals("Software Developer", result.getPrimaryCareer());
    }

    @Test
    void assessmentPreferredDomainDeterminesPrimaryCareer() {
        Student student = createStudent(10L);
        CareerAssessment assessment =
                createAssessment("Artificial Intelligence", 85);

        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(student);
        when(careerAssessmentRepository.findByStudentId(10L))
                .thenReturn(Optional.of(assessment));

        RecommendationResponse result =
                recommendationService.generateRecommendation(10L);

        assertEquals("AI / Data Scientist", result.getPrimaryCareer());
        assertTrue(result.getRecommendedSkills().contains("Python"));
        assertTrue(result.getReason().contains("85/100"));
    }

    @Test
    void careerGoalDeterminesFallbackRecommendation() {
        Student student = createStudent(10L);
        student.setCareerGoal("Full Stack Developer");

        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(student);
        when(careerAssessmentRepository.findByStudentId(10L))
                .thenReturn(Optional.empty());

        RecommendationResponse result =
                recommendationService.generateRecommendation(10L);

        assertEquals("Full Stack Developer", result.getPrimaryCareer());
        assertTrue(result.getRecommendedCareers()
                .contains("Frontend Developer"));
    }

    @Test
    void existingSkillsAreExcludedFromSkillGaps() {
        Student student = createStudent(10L);
        student.setSkills(List.of(
                createSkill("Java"),
                createSkill("Spring Boot"),
                createSkill("SQL")
        ));

        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(student);
        when(careerAssessmentRepository.findByStudentId(10L))
                .thenReturn(Optional.empty());

        RecommendationResponse result =
                recommendationService.generateRecommendation(10L);

        assertFalse(result.getSkillGaps().contains("Java"));
        assertFalse(result.getSkillGaps().contains("Spring Boot"));
        assertFalse(result.getSkillGaps().contains("SQL"));
        assertTrue(result.getSkillGaps().contains("DSA"));
    }

    @Test
    void nullSkillsListDoesNotCauseNullPointerException() {
        Student student = createStudent(10L);
        student.setSkills(null);

        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(student);
        when(careerAssessmentRepository.findByStudentId(10L))
                .thenReturn(Optional.empty());

        RecommendationResponse result = assertDoesNotThrow(
                () -> recommendationService.generateRecommendation(10L)
        );

        assertNotNull(result);
        assertFalse(result.getSkillGaps().isEmpty());
    }

    @Test
    void nullSkillEntryDoesNotCauseNullPointerException() {
        Student student = createStudent(10L);
        student.setSkills(java.util.Arrays.asList(
                null,
                createSkill(null),
                createSkill("Java")
        ));

        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(student);
        when(careerAssessmentRepository.findByStudentId(10L))
                .thenReturn(Optional.empty());

        RecommendationResponse result = assertDoesNotThrow(
                () -> recommendationService.generateRecommendation(10L)
        );

        assertNotNull(result);
        assertFalse(result.getSkillGaps().contains("Java"));
    }
}