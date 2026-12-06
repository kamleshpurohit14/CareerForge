package com.careerforge.backend.service;

import com.careerforge.backend.entity.Certification;
import com.careerforge.backend.entity.Student;
import com.careerforge.backend.entity.User;
import com.careerforge.backend.exception.CertificationNotFoundException;
import com.careerforge.backend.repository.CertificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CertificationServiceTest {

    @Mock
    private CertificationRepository certificationRepository;

    @Mock
    private StudentAccessService studentAccessService;

    @InjectMocks
    private CertificationService certificationService;

    private Student createStudent(Long id) {
        Student student = new Student();
        student.setId(id);
        return student;
    }

    private Certification createCertification(Long id, Student student) {
        Certification certification = new Certification();
        certification.setId(id);
        certification.setName("Java Certification");
        certification.setIssuingOrganization("Oracle");
        certification.setIssueDate("2026-01-01");
        certification.setCredentialId("CERT-123");
        certification.setCredentialUrl("https://example.com/certificate");
        certification.setStudent(student);
        return certification;
    }

    @Test
    void studentCanCreateOwnCertification() {
        Student student = createStudent(10L);
        Certification certification =
                createCertification(99L, student);

        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(student);
        when(certificationRepository.save(any(Certification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Certification result =
                certificationService.createCertification(10L, certification);

        assertNull(result.getId());
        assertSame(student, result.getStudent());
        verify(certificationRepository).save(certification);
    }

    @Test
    void studentCannotCreateCertificationForAnotherStudent() {
        Certification certification =
                createCertification(1L, createStudent(20L));

        when(studentAccessService.requireStudentAccess(20L))
                .thenThrow(new AccessDeniedException("Access denied"));

        assertThrows(
                AccessDeniedException.class,
                () -> certificationService.createCertification(20L, certification)
        );

        verify(certificationRepository, never()).save(any());
    }

    @Test
    void adminCanCreateCertificationForAnyStudent() {
        Student student = createStudent(20L);
        Certification certification =
                createCertification(1L, student);

        when(studentAccessService.requireStudentAccess(20L))
                .thenReturn(student);
        when(certificationRepository.save(any(Certification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Certification result =
                certificationService.createCertification(20L, certification);

        assertNull(result.getId());
        assertSame(student, result.getStudent());
        verify(certificationRepository).save(certification);
    }

    @Test
    void studentCannotAccessAllCertifications() {
        User user = new User();
        user.setRole(User.Role.STUDENT);

        when(studentAccessService.getCurrentUser()).thenReturn(user);

        assertThrows(
                AccessDeniedException.class,
                () -> certificationService.getAllCertifications()
        );

        verify(certificationRepository, never()).findAll();
    }

    @Test
    void adminCanAccessAllCertifications() {
        User user = new User();
        user.setRole(User.Role.ADMIN);

        List<Certification> certifications =
                List.of(createCertification(1L, createStudent(10L)));

        when(studentAccessService.getCurrentUser()).thenReturn(user);
        when(certificationRepository.findAll()).thenReturn(certifications);

        assertEquals(certifications, certificationService.getAllCertifications());
    }

    @Test
    void studentCannotReadAnotherStudentsCertification() {
        Certification certification =
                createCertification(1L, createStudent(20L));

        when(certificationRepository.findById(1L))
                .thenReturn(Optional.of(certification));
        when(studentAccessService.requireStudentAccess(20L))
                .thenThrow(new AccessDeniedException("Access denied"));

        assertThrows(
                AccessDeniedException.class,
                () -> certificationService.getCertificationById(1L)
        );
    }

    @Test
    void studentCanReadOwnCertification() {
        Certification certification =
                createCertification(1L, createStudent(10L));

        when(certificationRepository.findById(1L))
                .thenReturn(Optional.of(certification));
        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(certification.getStudent());

        Certification result =
                certificationService.getCertificationById(1L);

        assertSame(certification, result);
    }

    @Test
    void studentCannotListAnotherStudentsCertifications() {
        when(studentAccessService.requireStudentAccess(20L))
                .thenThrow(new AccessDeniedException("Access denied"));

        assertThrows(
                AccessDeniedException.class,
                () -> certificationService.getCertificationsByStudentId(20L)
        );

        verify(certificationRepository, never()).findByStudentId(any());
    }

    @Test
    void studentCanListOwnCertifications() {
        Student student = createStudent(10L);
        List<Certification> certifications =
                List.of(createCertification(1L, student));

        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(student);
        when(certificationRepository.findByStudentId(10L))
                .thenReturn(certifications);

        assertEquals(
                certifications,
                certificationService.getCertificationsByStudentId(10L)
        );
    }

    @Test
    void adminCanListAnyStudentsCertifications() {
        Student student = createStudent(20L);
        List<Certification> certifications =
                List.of(createCertification(1L, student));

        when(studentAccessService.requireStudentAccess(20L))
                .thenReturn(student);
        when(certificationRepository.findByStudentId(20L))
                .thenReturn(certifications);

        assertEquals(
                certifications,
                certificationService.getCertificationsByStudentId(20L)
        );
    }

    @Test
    void studentCannotUpdateAnotherStudentsCertification() {
        Certification existing =
                createCertification(1L, createStudent(20L));
        Certification details = createCertification(null, createStudent(10L));

        when(certificationRepository.findById(1L))
                .thenReturn(Optional.of(existing));
        when(studentAccessService.requireStudentAccess(20L))
                .thenThrow(new AccessDeniedException("Access denied"));

        assertThrows(
                AccessDeniedException.class,
                () -> certificationService.updateCertification(1L, details)
        );

        verify(certificationRepository, never()).save(any());
    }

    @Test
    void studentCanUpdateOwnCertification() {
        Student student = createStudent(10L);
        Certification existing =
                createCertification(1L, student);

        Certification details = new Certification();
        details.setName("Updated Java Certification");
        details.setIssuingOrganization("Updated Oracle");
        details.setIssueDate("2026-02-01");
        details.setCredentialId("CERT-456");
        details.setCredentialUrl("https://example.com/updated");

        when(certificationRepository.findById(1L))
                .thenReturn(Optional.of(existing));
        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(student);
        when(certificationRepository.save(any(Certification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Certification result =
                certificationService.updateCertification(1L, details);

        assertEquals("Updated Java Certification", result.getName());
        assertEquals("Updated Oracle", result.getIssuingOrganization());
        assertEquals("2026-02-01", result.getIssueDate());
        assertEquals("CERT-456", result.getCredentialId());
        assertEquals("https://example.com/updated", result.getCredentialUrl());
        assertSame(student, result.getStudent());

        verify(certificationRepository).save(existing);
    }

    @Test
    void studentCannotDeleteAnotherStudentsCertification() {
        Certification certification =
                createCertification(1L, createStudent(20L));

        when(certificationRepository.findById(1L))
                .thenReturn(Optional.of(certification));
        when(studentAccessService.requireStudentAccess(20L))
                .thenThrow(new AccessDeniedException("Access denied"));

        assertThrows(
                AccessDeniedException.class,
                () -> certificationService.deleteCertification(1L)
        );

        verify(certificationRepository, never())
                .delete(any(Certification.class));
    }

    @Test
    void studentCanDeleteOwnCertification() {
        Certification certification =
                createCertification(1L, createStudent(10L));

        when(certificationRepository.findById(1L))
                .thenReturn(Optional.of(certification));
        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(certification.getStudent());

        assertDoesNotThrow(
                () -> certificationService.deleteCertification(1L)
        );

        verify(certificationRepository).delete(certification);
    }

    @Test
    void shouldThrowWhenCertificationDoesNotExistDuringRead() {
        when(certificationRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                CertificationNotFoundException.class,
                () -> certificationService.getCertificationById(99L)
        );

        verifyNoInteractions(studentAccessService);
    }

    @Test
    void shouldThrowWhenCertificationDoesNotExistDuringUpdate() {
        when(certificationRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                CertificationNotFoundException.class,
                () -> certificationService.updateCertification(
                        99L, new Certification()
                )
        );

        verifyNoInteractions(studentAccessService);
        verify(certificationRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenCertificationDoesNotExistDuringDelete() {
        when(certificationRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                CertificationNotFoundException.class,
                () -> certificationService.deleteCertification(99L)
        );

        verifyNoInteractions(studentAccessService);
        verify(certificationRepository, never())
                .delete(any(Certification.class));
    }
}