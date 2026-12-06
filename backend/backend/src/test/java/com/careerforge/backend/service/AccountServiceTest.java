package com.careerforge.backend.service;

import com.careerforge.backend.dto.UpdateEmailRequest;
import com.careerforge.backend.entity.Student;
import com.careerforge.backend.entity.User;
import com.careerforge.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private StudentAccessService studentAccessService;

    @InjectMocks
    private AccountService accountService;

    @Test
    void studentCanUpdateEmailSuccessfully() {

        Student student = new Student();
        student.setId(10L);
        student.setEmail("old@example.com");

        User user = new User();
        user.setEmail("old@example.com");
        user.setRole(User.Role.STUDENT);
        user.setStudent(student);

        UpdateEmailRequest request = new UpdateEmailRequest();
        request.setNewEmail("new@example.com");

        when(studentAccessService.getCurrentUser()).thenReturn(user);
        when(userRepository.existsByEmailIgnoreCase("new@example.com"))
                .thenReturn(false);
        when(userRepository.save(user)).thenReturn(user);

        User result = accountService.updateEmail(request);

        assertEquals("new@example.com", result.getEmail());
        assertEquals("new@example.com", student.getEmail());

        verify(userRepository).existsByEmailIgnoreCase("new@example.com");
        verify(userRepository).save(user);
    }

    @Test
    void duplicateEmailCannotBeUsed() {

        User user = new User();
        user.setEmail("old@example.com");
        user.setRole(User.Role.STUDENT);

        UpdateEmailRequest request = new UpdateEmailRequest();
        request.setNewEmail("taken@example.com");

        when(studentAccessService.getCurrentUser()).thenReturn(user);
        when(userRepository.existsByEmailIgnoreCase("taken@example.com"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> accountService.updateEmail(request)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals("old@example.com", user.getEmail());

        verify(userRepository, never()).save(any());
    }

    @Test
    void sameEmailDoesNotTriggerDatabaseUpdate() {

        User user = new User();
        user.setEmail("student@example.com");
        user.setRole(User.Role.STUDENT);

        UpdateEmailRequest request = new UpdateEmailRequest();
        request.setNewEmail("STUDENT@example.com");

        when(studentAccessService.getCurrentUser()).thenReturn(user);

        User result = accountService.updateEmail(request);

        assertSame(user, result);

        verify(userRepository, never()).existsByEmailIgnoreCase(anyString());
        verify(userRepository, never()).save(any());
    }

    @Test
    void adminCannotUpdateEmail() {

        User admin = new User();
        admin.setEmail("admin@example.com");
        admin.setRole(User.Role.ADMIN);

        UpdateEmailRequest request = new UpdateEmailRequest();
        request.setNewEmail("new@example.com");

        when(studentAccessService.getCurrentUser()).thenReturn(admin);

        assertThrows(
                AccessDeniedException.class,
                () -> accountService.updateEmail(request)
        );

        verifyNoInteractions(userRepository);
    }
}