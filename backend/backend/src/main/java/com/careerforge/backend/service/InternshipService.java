package com.careerforge.backend.service;

import com.careerforge.backend.entity.Internship;
import com.careerforge.backend.entity.Student;
import com.careerforge.backend.entity.User;
import com.careerforge.backend.exception.InternshipNotFoundException;
import com.careerforge.backend.repository.InternshipRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InternshipService {

    private final InternshipRepository internshipRepository;
    private final StudentAccessService studentAccessService;

    public InternshipService(
            InternshipRepository internshipRepository,
            StudentAccessService studentAccessService
    ) {
        this.internshipRepository = internshipRepository;
        this.studentAccessService = studentAccessService;
    }

    @Transactional
    public Internship createInternship(Long studentId, Internship internship) {
        Student student = studentAccessService.requireStudentAccess(studentId);
        internship.setId(null);
        internship.setStudent(student);
        return internshipRepository.save(internship);
    }

    public List<Internship> getAllInternships() {
        User currentUser = studentAccessService.getCurrentUser();

        if (currentUser.getRole() != User.Role.ADMIN) {
            throw new AccessDeniedException(
                    "Only administrators can view all internships"
            );
        }

        return internshipRepository.findAll();
    }

    public Internship getInternshipById(Long id) {
        Internship internship = internshipRepository.findById(id)
                .orElseThrow(() ->
                        new InternshipNotFoundException("Internship not found")
                );

        studentAccessService.requireStudentAccess(
                internship.getStudent().getId()
        );

        return internship;
    }

    public List<Internship> getInternshipsByStudentId(Long studentId) {
        studentAccessService.requireStudentAccess(studentId);
        return internshipRepository.findByStudentId(studentId);
    }

    @Transactional
    public Internship updateInternship(Long id, Internship updatedInternship) {
        Internship existingInternship = internshipRepository.findById(id)
                .orElseThrow(() ->
                        new InternshipNotFoundException("Internship not found")
                );

        studentAccessService.requireStudentAccess(
                existingInternship.getStudent().getId()
        );

        existingInternship.setCompanyName(updatedInternship.getCompanyName());
        existingInternship.setRole(updatedInternship.getRole());
        existingInternship.setLocation(updatedInternship.getLocation());
        existingInternship.setStartDate(updatedInternship.getStartDate());
        existingInternship.setEndDate(updatedInternship.getEndDate());
        existingInternship.setDescription(updatedInternship.getDescription());
        existingInternship.setTechnologies(updatedInternship.getTechnologies());
        existingInternship.setCertificateUrl(
                updatedInternship.getCertificateUrl()
        );

        return internshipRepository.save(existingInternship);
    }

    @Transactional
    public void deleteInternship(Long id) {
        Internship internship = internshipRepository.findById(id)
                .orElseThrow(() ->
                        new InternshipNotFoundException("Internship not found")
                );

        studentAccessService.requireStudentAccess(
                internship.getStudent().getId()
        );

        internshipRepository.delete(internship);
    }
}