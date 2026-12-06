package com.careerforge.backend.service;

import com.careerforge.backend.entity.Student;
import com.careerforge.backend.entity.User;
import com.careerforge.backend.repository.StudentRepository;
import com.careerforge.backend.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentAccessServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentAccessService studentAccessService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private void authenticate(String email) {
        var authentication =
                UsernamePasswordAuthenticationToken.authenticated(
                        email,
                        "N/A",
                        List.of()
                );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);
    }

    @Test
    void studentCanAccessOwnProfile() {

        authenticate("student@example.com");

        Student student = new Student();
        student.setId(10L);

        User user = new User();
        user.setEmail("student@example.com");
        user.setRole(User.Role.STUDENT);
        user.setStudent(student);

        when(userRepository.findByEmail("student@example.com"))
                .thenReturn(Optional.of(user));

        Student result =
                studentAccessService.requireStudentAccess(10L);

        assertSame(student, result);
        verify(studentRepository, never()).findById(anyLong());
    }

    @Test
    void studentCannotAccessAnotherStudentsProfile() {

        authenticate("student@example.com");

        Student ownStudent = new Student();
        ownStudent.setId(10L);

        User user = new User();
        user.setEmail("student@example.com");
        user.setRole(User.Role.STUDENT);
        user.setStudent(ownStudent);

        when(userRepository.findByEmail("student@example.com"))
                .thenReturn(Optional.of(user));

        assertThrows(
                AccessDeniedException.class,
                () -> studentAccessService.requireStudentAccess(20L)
        );

        verify(studentRepository, never()).findById(anyLong());
    }

    @Test
    void adminCanAccessAnotherStudentsProfile() {

        authenticate("admin@example.com");

        User admin = new User();
        admin.setEmail("admin@example.com");
        admin.setRole(User.Role.ADMIN);

        Student targetStudent = new Student();
        targetStudent.setId(20L);

        when(userRepository.findByEmail("admin@example.com"))
                .thenReturn(Optional.of(admin));

        when(studentRepository.findById(20L))
                .thenReturn(Optional.of(targetStudent));

        Student result =
                studentAccessService.requireStudentAccess(20L);

        assertSame(targetStudent, result);
    }

    @Test
    void unauthenticatedUserCannotAccessProfile() {

        SecurityContextHolder.clearContext();

        assertThrows(
                AccessDeniedException.class,
                () -> studentAccessService.getCurrentUser()
        );

        verifyNoInteractions(userRepository);
    }
}
