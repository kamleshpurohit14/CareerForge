package com.careerforge.backend.service;

import com.careerforge.backend.entity.Certification;
import com.careerforge.backend.entity.Student;
import com.careerforge.backend.entity.User;
import com.careerforge.backend.exception.CertificationNotFoundException;
import com.careerforge.backend.repository.CertificationRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CertificationService {

    private final CertificationRepository certificationRepository;
    private final StudentAccessService studentAccessService;

    public CertificationService(
            CertificationRepository certificationRepository,
            StudentAccessService studentAccessService) {
        this.certificationRepository = certificationRepository;
        this.studentAccessService = studentAccessService;
    }

    @Transactional
    public Certification createCertification(
            Long studentId, Certification certification) {

        Student student =
                studentAccessService.requireStudentAccess(studentId);

        certification.setId(null);
        certification.setStudent(student);

        return certificationRepository.save(certification);
    }

    public List<Certification> getAllCertifications() {
        User currentUser = studentAccessService.getCurrentUser();

        if (currentUser.getRole() != User.Role.ADMIN) {
            throw new AccessDeniedException(
                    "Only administrators can view all certifications"
            );
        }

        return certificationRepository.findAll();
    }

    public Certification getCertificationById(Long id) {
        Certification certification = certificationRepository.findById(id)
                .orElseThrow(() ->
                        new CertificationNotFoundException(
                                "Certification not found"
                        ));

        studentAccessService.requireStudentAccess(
                certification.getStudent().getId()
        );

        return certification;
    }

    public List<Certification> getCertificationsByStudentId(Long studentId) {
        studentAccessService.requireStudentAccess(studentId);
        return certificationRepository.findByStudentId(studentId);
    }

    @Transactional
    public Certification updateCertification(
            Long id, Certification updatedCertification) {

        Certification existingCertification =
                certificationRepository.findById(id)
                        .orElseThrow(() ->
                                new CertificationNotFoundException(
                                        "Certification not found"
                                ));

        studentAccessService.requireStudentAccess(
                existingCertification.getStudent().getId()
        );

        existingCertification.setName(updatedCertification.getName());
        existingCertification.setIssuingOrganization(
                updatedCertification.getIssuingOrganization()
        );
        existingCertification.setIssueDate(
                updatedCertification.getIssueDate()
        );
        existingCertification.setCredentialId(
                updatedCertification.getCredentialId()
        );
        existingCertification.setCredentialUrl(
                updatedCertification.getCredentialUrl()
        );

        return certificationRepository.save(existingCertification);
    }

    @Transactional
    public void deleteCertification(Long id) {
        Certification certification = certificationRepository.findById(id)
                .orElseThrow(() ->
                        new CertificationNotFoundException(
                                "Certification not found"
                        ));

        studentAccessService.requireStudentAccess(
                certification.getStudent().getId()
        );

        certificationRepository.delete(certification);
    }
}