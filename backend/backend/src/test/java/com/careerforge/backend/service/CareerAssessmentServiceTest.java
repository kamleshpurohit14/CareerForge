package com.careerforge.backend.service;

import com.careerforge.backend.entity.CareerAssessment;
import com.careerforge.backend.entity.Student;
import com.careerforge.backend.repository.CareerAssessmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CareerAssessmentServiceTest {

    @Mock
    private CareerAssessmentRepository careerAssessmentRepository;

    @Mock
    private StudentAccessService studentAccessService;

    @InjectMocks
    private CareerAssessmentService careerAssessmentService;

    private Student createStudent(Long id) {
        Student student = new Student();
        student.setId(id);
        return student;
    }

    private CareerAssessment createAssessment(Student student) {
        CareerAssessment assessment = new CareerAssessment();
        assessment.setId(1L);
        assessment.setInterests("Programming");
        assessment.setPreferredDomain("Software Development");
        assessment.setExperienceLevel("Beginner");
        assessment.setPreferredRole("Java Developer");
        assessment.setAssessmentScore(80);
        assessment.setStudent(student);
        return assessment;
    }

    @Test
    void studentCanCreateOwnAssessment() {
        Student student = createStudent(10L);
        CareerAssessment assessment = new CareerAssessment();
        assessment.setId(99L);

        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(student);
        when(careerAssessmentRepository.save(assessment))
                .thenReturn(assessment);

        CareerAssessment result =
                careerAssessmentService.createAssessment(10L, assessment);

        assertSame(assessment, result);
        assertNull(result.getId());
        assertSame(student, result.getStudent());
        verify(careerAssessmentRepository).save(assessment);
    }

    @Test
    void studentCannotCreateAssessmentForAnotherStudent() {
        CareerAssessment assessment = new CareerAssessment();

        when(studentAccessService.requireStudentAccess(20L))
                .thenThrow(new AccessDeniedException("Access denied"));

        assertThrows(
                AccessDeniedException.class,
                () -> careerAssessmentService.createAssessment(20L, assessment)
        );

        verifyNoInteractions(careerAssessmentRepository);
    }

    @Test
    void studentCanReadOwnAssessment() {
        Student student = createStudent(10L);
        CareerAssessment assessment = createAssessment(student);

        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(student);
        when(careerAssessmentRepository.findByStudentId(10L))
                .thenReturn(Optional.of(assessment));

        Optional<CareerAssessment> result =
                careerAssessmentService.getAssessmentByStudentId(10L);

        assertTrue(result.isPresent());
        assertSame(assessment, result.get());
    }

    @Test
    void studentCannotReadAnotherStudentsAssessment() {
        when(studentAccessService.requireStudentAccess(20L))
                .thenThrow(new AccessDeniedException("Access denied"));

        assertThrows(
                AccessDeniedException.class,
                () -> careerAssessmentService.getAssessmentByStudentId(20L)
        );

        verify(careerAssessmentRepository, never()).findByStudentId(anyLong());
    }

    @Test
    void studentCanUpdateOwnAssessment() {
        Student student = createStudent(10L);
        CareerAssessment existing = createAssessment(student);

        CareerAssessment details = new CareerAssessment();
        details.setId(999L);
        details.setInterests("Backend Development");
        details.setPreferredDomain("Software");
        details.setExperienceLevel("Intermediate");
        details.setPreferredRole("Spring Boot Developer");
        details.setAssessmentScore(90);
        details.setAnswersJson("{\"answer\":\"updated\"}");
        details.setCareerSignalsJson("{\"signal\":\"backend\"}");
        details.setWorkingStyleJson("{\"style\":\"focused\"}");
        details.setCareerPrioritiesJson("{\"priority\":\"learning\"}");
        details.setScenarioSignalsJson("{\"scenario\":\"development\"}");
        details.setStudent(createStudent(99L));

        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(student);
        when(careerAssessmentRepository.findByStudentId(10L))
                .thenReturn(Optional.of(existing));
        when(careerAssessmentRepository.save(existing))
                .thenReturn(existing);

        CareerAssessment result =
                careerAssessmentService.updateAssessment(10L, details);

        assertSame(existing, result);
        assertEquals(1L, result.getId());
        assertSame(student, result.getStudent());
        assertEquals("Backend Development", result.getInterests());
        assertEquals("Software", result.getPreferredDomain());
        assertEquals("Intermediate", result.getExperienceLevel());
        assertEquals("Spring Boot Developer", result.getPreferredRole());
        assertEquals(90, result.getAssessmentScore());
        assertEquals("{\"answer\":\"updated\"}", result.getAnswersJson());
        assertEquals("{\"signal\":\"backend\"}", result.getCareerSignalsJson());
        assertEquals("{\"style\":\"focused\"}", result.getWorkingStyleJson());
        assertEquals("{\"priority\":\"learning\"}", result.getCareerPrioritiesJson());
        assertEquals("{\"scenario\":\"development\"}", result.getScenarioSignalsJson());

        verify(careerAssessmentRepository).save(existing);
    }

    @Test
    void studentCannotUpdateAnotherStudentsAssessment() {
        when(studentAccessService.requireStudentAccess(20L))
                .thenThrow(new AccessDeniedException("Access denied"));

        assertThrows(
                AccessDeniedException.class,
                () -> careerAssessmentService.updateAssessment(
                        20L, new CareerAssessment()
                )
        );

        verify(careerAssessmentRepository, never()).findByStudentId(anyLong());
        verify(careerAssessmentRepository, never()).save(any());
    }

    @Test
    void updateReturnsNullWhenAssessmentDoesNotExist() {
        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(createStudent(10L));
        when(careerAssessmentRepository.findByStudentId(10L))
                .thenReturn(Optional.empty());

        assertNull(careerAssessmentService.updateAssessment(
                10L, new CareerAssessment()
        ));

        verify(careerAssessmentRepository, never()).save(any());
    }

    @Test
    void studentCanDeleteOwnAssessment() {
        Student student = createStudent(10L);
        CareerAssessment assessment = createAssessment(student);

        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(student);
        when(careerAssessmentRepository.findByStudentId(10L))
                .thenReturn(Optional.of(assessment));

        careerAssessmentService.deleteAssessment(10L);

        verify(careerAssessmentRepository).delete(assessment);
    }

    @Test
    void studentCannotDeleteAnotherStudentsAssessment() {
        when(studentAccessService.requireStudentAccess(20L))
                .thenThrow(new AccessDeniedException("Access denied"));

        assertThrows(
                AccessDeniedException.class,
                () -> careerAssessmentService.deleteAssessment(20L)
        );

        verify(careerAssessmentRepository, never()).findByStudentId(anyLong());
        verify(careerAssessmentRepository, never()).delete(any());
    }

    @Test
    void deleteDoesNothingWhenAssessmentDoesNotExist() {
        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(createStudent(10L));
        when(careerAssessmentRepository.findByStudentId(10L))
                .thenReturn(Optional.empty());

        assertDoesNotThrow(
                () -> careerAssessmentService.deleteAssessment(10L)
        );

        verify(careerAssessmentRepository, never()).delete(any());
    }
}