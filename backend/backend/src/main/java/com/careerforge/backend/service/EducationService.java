package com.careerforge.backend.service;

import com.careerforge.backend.entity.Education;
import com.careerforge.backend.entity.Student;
import com.careerforge.backend.entity.User;
import com.careerforge.backend.repository.EducationRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class EducationService {

    private final EducationRepository educationRepository;
    private final StudentAccessService studentAccessService;

    public EducationService(
            EducationRepository educationRepository,
            StudentAccessService studentAccessService) {
        this.educationRepository = educationRepository;
        this.studentAccessService = studentAccessService;
    }

    @Transactional
    public Education createEducation(Long studentId, Education education) {
        Student student =
                studentAccessService.requireStudentAccess(studentId);

        education.setStudent(student);
        return educationRepository.save(education);
    }

    public List<Education> getAllEducation() {
        User currentUser = studentAccessService.getCurrentUser();

        if (currentUser.getRole() != User.Role.ADMIN) {
            throw new AccessDeniedException(
                    "Only admins can access all education records"
            );
        }

        return educationRepository.findAll();
    }

    public Optional<Education> getEducationById(Long id) {
        Optional<Education> optionalEducation =
                educationRepository.findById(id);

        optionalEducation.ifPresent(education ->
                studentAccessService.requireStudentAccess(
                        education.getStudent().getId()
                )
        );

        return optionalEducation;
    }

    @Transactional
    public Education updateEducation(Long id, Education educationDetails) {
        Optional<Education> optionalEducation =
                educationRepository.findById(id);

        if (optionalEducation.isEmpty()) {
            return null;
        }

        Education education = optionalEducation.get();

        studentAccessService.requireStudentAccess(
                education.getStudent().getId()
        );

        education.setDegree(educationDetails.getDegree());
        education.setInstitution(educationDetails.getInstitution());
        education.setSpecialization(educationDetails.getSpecialization());
        education.setPassingYear(educationDetails.getPassingYear());

        return educationRepository.save(education);
    }

    @Transactional
    public void deleteEducation(Long id) {
        Optional<Education> optionalEducation =
                educationRepository.findById(id);

        if (optionalEducation.isEmpty()) {
            return;
        }

        Education education = optionalEducation.get();

        studentAccessService.requireStudentAccess(
                education.getStudent().getId()
        );

        educationRepository.delete(education);
    }
}
