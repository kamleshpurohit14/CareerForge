package com.careerforge.backend.service;

import com.careerforge.backend.entity.Student;
import com.careerforge.backend.entity.User;
import com.careerforge.backend.repository.StudentRepository;
import com.careerforge.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StudentAccessService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;

    public StudentAccessService(
            UserRepository userRepository,
            StudentRepository studentRepository) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
    }

    public User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new AccessDeniedException("Authentication required");
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new AccessDeniedException("User account not found"));
    }

    public Student getCurrentStudent() {

        User user = getCurrentUser();

        if (user.getRole() != User.Role.STUDENT) {
            throw new AccessDeniedException("Student account required");
        }

        if (user.getStudent() == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Student profile not found"
            );
        }

        return user.getStudent();
    }

    public Student requireStudentAccess(Long studentId) {

        User user = getCurrentUser();

        // Explicit ADMIN permission
        if (user.getRole() == User.Role.ADMIN) {
            return studentRepository.findById(studentId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Student not found"
                    ));
        }

        Student ownStudent = user.getStudent();

        if (ownStudent == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Student profile not found"
            );
        }

        if (!ownStudent.getId().equals(studentId)) {
            throw new AccessDeniedException(
                    "You are not allowed to access this student's data"
            );
        }

        return ownStudent;
    }
}
