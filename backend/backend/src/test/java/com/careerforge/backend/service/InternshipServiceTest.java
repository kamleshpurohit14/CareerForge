package com.careerforge.backend.service;

import com.careerforge.backend.entity.Internship;
import com.careerforge.backend.entity.Student;
import com.careerforge.backend.entity.User;
import com.careerforge.backend.exception.InternshipNotFoundException;
import com.careerforge.backend.repository.InternshipRepository;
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
class InternshipServiceTest {

    @Mock
    private InternshipRepository internshipRepository;

    @Mock
    private StudentAccessService studentAccessService;

    @InjectMocks
    private InternshipService internshipService;

    private Student createStudent(Long id) {
        Student student = new Student();
        student.setId(id);
        return student;
    }

    private Internship createInternship(Long id, Student student) {
        Internship internship = new Internship();
        internship.setId(id);
        internship.setCompanyName("ABC Technologies");
        internship.setRole("Java Developer");
        internship.setLocation("Dehradun");
        internship.setStudent(student);
        return internship;
    }

    @Test
    void studentCanCreateOwnInternship() {
        Student student = createStudent(10L);
        Internship internship = new Internship();
        internship.setId(99L);

        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(student);
        when(internshipRepository.save(internship))
                .thenReturn(internship);

        Internship result = internshipService.createInternship(10L, internship);

        assertSame(internship, result);
        assertNull(internship.getId());
        assertSame(student, internship.getStudent());
        verify(internshipRepository).save(internship);
    }

    @Test
    void studentCannotCreateInternshipForAnotherStudent() {
        Internship internship = new Internship();

        when(studentAccessService.requireStudentAccess(20L))
                .thenThrow(new AccessDeniedException("Access denied"));

        assertThrows(AccessDeniedException.class,
                () -> internshipService.createInternship(20L, internship));

        verifyNoInteractions(internshipRepository);
    }

    @Test
    void adminCanCreateInternshipForAnotherStudent() {
        Student student = createStudent(20L);
        Internship internship = new Internship();

        when(studentAccessService.requireStudentAccess(20L))
                .thenReturn(student);
        when(internshipRepository.save(internship)).thenReturn(internship);

        Internship result = internshipService.createInternship(20L, internship);

        assertSame(student, result.getStudent());
        verify(internshipRepository).save(internship);
    }

    @Test
    void adminCanViewAllInternships() {
        User admin = new User();
        admin.setRole(User.Role.ADMIN);
        List<Internship> internships = List.of(new Internship());

        when(studentAccessService.getCurrentUser()).thenReturn(admin);
        when(internshipRepository.findAll()).thenReturn(internships);

        assertEquals(internships, internshipService.getAllInternships());
        verify(internshipRepository).findAll();
    }

    @Test
    void studentCannotViewAllInternships() {
        User student = new User();
        student.setRole(User.Role.STUDENT);

        when(studentAccessService.getCurrentUser()).thenReturn(student);

        assertThrows(AccessDeniedException.class,
                () -> internshipService.getAllInternships());

        verify(internshipRepository, never()).findAll();
    }

    @Test
    void studentCanViewOwnInternshipById() {
        Student student = createStudent(10L);
        Internship internship = createInternship(1L, student);

        when(internshipRepository.findById(1L))
                .thenReturn(Optional.of(internship));
        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(student);

        assertSame(internship, internshipService.getInternshipById(1L));
    }

    @Test
    void studentCannotViewAnotherStudentsInternshipById() {
        Student student = createStudent(20L);
        Internship internship = createInternship(1L, student);

        when(internshipRepository.findById(1L))
                .thenReturn(Optional.of(internship));
        when(studentAccessService.requireStudentAccess(20L))
                .thenThrow(new AccessDeniedException("Access denied"));

        assertThrows(AccessDeniedException.class,
                () -> internshipService.getInternshipById(1L));
    }

    @Test
    void studentCanViewOwnInternshipList() {
        Student student = createStudent(10L);
        List<Internship> internships =
                List.of(createInternship(1L, student));

        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(student);
        when(internshipRepository.findByStudentId(10L))
                .thenReturn(internships);

        assertEquals(internships,
                internshipService.getInternshipsByStudentId(10L));
    }

    @Test
    void studentCannotViewAnotherStudentsInternshipList() {
        when(studentAccessService.requireStudentAccess(20L))
                .thenThrow(new AccessDeniedException("Access denied"));

        assertThrows(AccessDeniedException.class,
                () -> internshipService.getInternshipsByStudentId(20L));

        verify(internshipRepository, never()).findByStudentId(20L);
    }

    @Test
    void studentCanUpdateOwnInternship() {
        Student student = createStudent(10L);
        Internship existing = createInternship(1L, student);

        Internship updated = new Internship();
        updated.setCompanyName("New Company");
        updated.setRole("Backend Developer");
        updated.setLocation("Remote");
        updated.setStartDate("2026-01-01");
        updated.setEndDate("2026-03-01");
        updated.setDescription("Backend internship");
        updated.setTechnologies("Java, Spring Boot");
        updated.setCertificateUrl("https://example.com/certificate");

        when(internshipRepository.findById(1L))
                .thenReturn(Optional.of(existing));
        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(student);
        when(internshipRepository.save(existing)).thenReturn(existing);

        Internship result = internshipService.updateInternship(1L, updated);

        assertSame(existing, result);
        assertEquals("New Company", result.getCompanyName());
        assertEquals("Backend Developer", result.getRole());
        assertEquals("Remote", result.getLocation());
        assertEquals("2026-01-01", result.getStartDate());
        assertEquals("2026-03-01", result.getEndDate());
        assertEquals("Backend internship", result.getDescription());
        assertEquals("Java, Spring Boot", result.getTechnologies());
        assertEquals("https://example.com/certificate",
                result.getCertificateUrl());

        assertEquals(1L, result.getId());
        assertSame(student, result.getStudent());
    }

    @Test
    void studentCannotUpdateAnotherStudentsInternship() {
        Student student = createStudent(20L);
        Internship existing = createInternship(1L, student);

        when(internshipRepository.findById(1L))
                .thenReturn(Optional.of(existing));
        when(studentAccessService.requireStudentAccess(20L))
                .thenThrow(new AccessDeniedException("Access denied"));

        assertThrows(AccessDeniedException.class,
                () -> internshipService.updateInternship(1L, new Internship()));

        verify(internshipRepository, never()).save(any());
    }

    @Test
    void studentCanDeleteOwnInternship() {
        Student student = createStudent(10L);
        Internship internship = createInternship(1L, student);

        when(internshipRepository.findById(1L))
                .thenReturn(Optional.of(internship));
        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(student);

        internshipService.deleteInternship(1L);

        verify(internshipRepository).delete(internship);
    }

    @Test
    void studentCannotDeleteAnotherStudentsInternship() {
        Student student = createStudent(20L);
        Internship internship = createInternship(1L, student);

        when(internshipRepository.findById(1L))
                .thenReturn(Optional.of(internship));
        when(studentAccessService.requireStudentAccess(20L))
                .thenThrow(new AccessDeniedException("Access denied"));

        assertThrows(AccessDeniedException.class,
                () -> internshipService.deleteInternship(1L));

        verify(internshipRepository, never()).delete(any());
    }

    @Test
    void missingInternshipThrowsNotFoundException() {
        when(internshipRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(InternshipNotFoundException.class,
                () -> internshipService.getInternshipById(99L));
    }
}