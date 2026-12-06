package com.careerforge.backend.service;

import com.careerforge.backend.dto.UpdateEmailRequest;
import com.careerforge.backend.entity.Student;
import com.careerforge.backend.entity.User;
import com.careerforge.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AccountService {

    private final UserRepository userRepository;
    private final StudentAccessService studentAccessService;

    public AccountService(
            UserRepository userRepository,
            StudentAccessService studentAccessService) {
        this.userRepository = userRepository;
        this.studentAccessService = studentAccessService;
    }

    @Transactional
    public User updateEmail(UpdateEmailRequest request) {

        User user = studentAccessService.getCurrentUser();

        if (user.getRole() != User.Role.STUDENT) {
            throw new AccessDeniedException(
                    "Only student accounts can update email"
            );
        }

        String newEmail = request.getNewEmail().trim();
        String currentEmail = user.getEmail();

        if (currentEmail.equalsIgnoreCase(newEmail)) {
            return user;
        }

        if (userRepository.existsByEmailIgnoreCase(newEmail)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This email is already registered"
            );
        }

        user.setEmail(newEmail);

        Student student = user.getStudent();

        if (student != null) {
            student.setEmail(newEmail);
        }

        return userRepository.save(user);
    }
}

