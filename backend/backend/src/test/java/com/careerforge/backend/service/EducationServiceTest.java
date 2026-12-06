package com.careerforge.backend.service;

import com.careerforge.backend.entity.Education;
import com.careerforge.backend.entity.Student;
import com.careerforge.backend.entity.User;
import com.careerforge.backend.repository.EducationRepository;
import com.careerforge.backend.repository.StudentRepository;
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
class EducationServiceTest {

    @Mock
    private EducationRepository educationRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private StudentAccessService studentAccessService;

    @InjectMocks
    private EducationService educationService;

    private Student createStudent(Long id) {
        Student student = new Student();
        student.setId(id);
        return student;
    }

    private Education createEducation(Long id, Student student) {
        Education education = new Education();
        education.setId(id);
        education.setDegree("B.Tech");
        education.setInstitution("Test University");
        education.setSpecialization("CSE");
        education.setPassingYear(2027);
        education.setStudent(student);
        return education;
    }

    @Test
    void studentCanCreateOwnEducation() {
        Student student = createStudent(10L);
        Education education = new Education();

        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(student);
        when(educationRepository.save(education))
                .thenReturn(education);

        Education result =
                educationService.createEducation(10L, education);

        assertSame(student, result.getStudent());
        verify(studentAccessService).requireStudentAccess(10L);
        verify(educationRepository).save(education);
    }

    @Test
    void studentCannotAccessAllEducationRecords() {
        User user = new User();
        user.setRole(User.Role.STUDENT);

        when(studentAccessService.getCurrentUser())
                .thenReturn(user);

        assertThrows(
                AccessDeniedException.class,
                () -> educationService.getAllEducation()
        );

        verify(educationRepository, never()).findAll();
    }

    @Test
    void adminCanAccessAllEducationRecords() {
        User admin = new User();
        admin.setRole(User.Role.ADMIN);

        List<Education> records = List.of(new Education());

        when(studentAccessService.getCurrentUser())
                .thenReturn(admin);
        when(educationRepository.findAll())
                .thenReturn(records);

        assertEquals(records, educationService.getAllEducation());
    }

    @Test
    void studentCannotReadAnotherStudentsEducation() {
        Student anotherStudent = createStudent(20L);
        Education education = createEducation(5L, anotherStudent);

        when(educationRepository.findById(5L))
                .thenReturn(Optional.of(education));

        when(studentAccessService.requireStudentAccess(20L))
                .thenThrow(new AccessDeniedException("Access denied"));

        assertThrows(
                AccessDeniedException.class,
                () -> educationService.getEducationById(5L)
        );
    }

    @Test
    void studentCannotUpdateAnotherStudentsEducation() {
        Student anotherStudent = createStudent(20L);
        Education existing = createEducation(5L, anotherStudent);

        when(educationRepository.findById(5L))
                .thenReturn(Optional.of(existing));

        when(studentAccessService.requireStudentAccess(20L))
                .thenThrow(new AccessDeniedException("Access denied"));

        Education updated = new Education();
        updated.setDegree("Updated Degree");

        assertThrows(
                AccessDeniedException.class,
                () -> educationService.updateEducation(5L, updated)
        );

        verify(educationRepository, never()).save(any());
    }

    @Test
    void studentCannotDeleteAnotherStudentsEducation() {
        Student anotherStudent = createStudent(20L);
        Education existing = createEducation(5L, anotherStudent);

        when(educationRepository.findById(5L))
                .thenReturn(Optional.of(existing));

        when(studentAccessService.requireStudentAccess(20L))
                .thenThrow(new AccessDeniedException("Access denied"));

        assertThrows(
                AccessDeniedException.class,
                () -> educationService.deleteEducation(5L)
        );

        verify(educationRepository, never()).delete(any());
    }

    @Test
    void studentCanUpdateOwnEducation() {
        Student ownStudent = createStudent(10L);
        Education existing = createEducation(5L, ownStudent);

        when(educationRepository.findById(5L))
                .thenReturn(Optional.of(existing));
        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(ownStudent);
        when(educationRepository.save(existing))
                .thenReturn(existing);

        Education changes = new Education();
        changes.setDegree("M.Tech");
        changes.setInstitution("Updated University");
        changes.setSpecialization("AI");
        changes.setPassingYear(2028);

        Education result =
                educationService.updateEducation(5L, changes);

        assertEquals("M.Tech", result.getDegree());
        assertSame(ownStudent, result.getStudent());
    }

    @Test
    void studentCanDeleteOwnEducation() {
        Student ownStudent = createStudent(10L);
        Education existing = createEducation(5L, ownStudent);

        when(educationRepository.findById(5L))
                .thenReturn(Optional.of(existing));
        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(ownStudent);

        educationService.deleteEducation(5L);

        verify(educationRepository).delete(existing);
    }
}
