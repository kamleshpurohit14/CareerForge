package com.careerforge.backend.service;

import com.careerforge.backend.entity.CareerAssessment;
import com.careerforge.backend.entity.Student;
import com.careerforge.backend.repository.CareerAssessmentRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CareerAssessmentService {

    private final CareerAssessmentRepository careerAssessmentRepository;
    private final StudentAccessService studentAccessService;

    public CareerAssessmentService(
            CareerAssessmentRepository careerAssessmentRepository,
            StudentAccessService studentAccessService) {
        this.careerAssessmentRepository = careerAssessmentRepository;
        this.studentAccessService = studentAccessService;
    }

    public CareerAssessment createAssessment(
            Long studentId,
            CareerAssessment assessment) {

        Student student = studentAccessService.requireStudentAccess(studentId);

        assessment.setId(null);
        assessment.setStudent(student);

        return careerAssessmentRepository.save(assessment);
    }

    public Optional<CareerAssessment> getAssessmentByStudentId(Long studentId) {

        studentAccessService.requireStudentAccess(studentId);

        return careerAssessmentRepository.findByStudentId(studentId);
    }

    public CareerAssessment updateAssessment(
            Long studentId,
            CareerAssessment assessmentDetails) {

        studentAccessService.requireStudentAccess(studentId);

        CareerAssessment assessment =
                careerAssessmentRepository.findByStudentId(studentId)
                        .orElse(null);

        if (assessment == null) {
            return null;
        }

        assessment.setInterests(assessmentDetails.getInterests());
        assessment.setPreferredDomain(assessmentDetails.getPreferredDomain());
        assessment.setExperienceLevel(assessmentDetails.getExperienceLevel());
        assessment.setPreferredRole(assessmentDetails.getPreferredRole());
        assessment.setAssessmentScore(assessmentDetails.getAssessmentScore());

        assessment.setAnswersJson(assessmentDetails.getAnswersJson());
        assessment.setCareerSignalsJson(assessmentDetails.getCareerSignalsJson());
        assessment.setWorkingStyleJson(assessmentDetails.getWorkingStyleJson());
        assessment.setCareerPrioritiesJson(assessmentDetails.getCareerPrioritiesJson());
        assessment.setScenarioSignalsJson(assessmentDetails.getScenarioSignalsJson());

        return careerAssessmentRepository.save(assessment);
    }

    public void deleteAssessment(Long studentId) {

        studentAccessService.requireStudentAccess(studentId);

        CareerAssessment assessment =
                careerAssessmentRepository.findByStudentId(studentId)
                        .orElse(null);

        if (assessment != null) {
            careerAssessmentRepository.delete(assessment);
        }
    }
}