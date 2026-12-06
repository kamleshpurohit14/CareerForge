package com.careerforge.backend.service;

import com.careerforge.backend.entity.Project;
import com.careerforge.backend.entity.Student;
import com.careerforge.backend.entity.User;
import com.careerforge.backend.repository.ProjectRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final StudentAccessService studentAccessService;

    public ProjectService(
            ProjectRepository projectRepository,
            StudentAccessService studentAccessService) {
        this.projectRepository = projectRepository;
        this.studentAccessService = studentAccessService;
    }

    @Transactional
    public Project createProject(Long studentId, Project project) {
        Student student =
                studentAccessService.requireStudentAccess(studentId);

        project.setId(null);
        project.setStudent(student);

        return projectRepository.save(project);
    }

    public List<Project> getAllProjects() {
        User currentUser = studentAccessService.getCurrentUser();

        if (currentUser.getRole() != User.Role.ADMIN) {
            throw new AccessDeniedException(
                    "Only administrators can view all projects"
            );
        }

        return projectRepository.findAll();
    }

    public Optional<Project> getProjectById(Long id) {
        Optional<Project> optionalProject =
                projectRepository.findById(id);

        optionalProject.ifPresent(project ->
                studentAccessService.requireStudentAccess(
                        project.getStudent().getId()
                )
        );

        return optionalProject;
    }

    public List<Project> getProjectsByStudentId(Long studentId) {
        studentAccessService.requireStudentAccess(studentId);
        return projectRepository.findByStudentId(studentId);
    }

    @Transactional
    public Project updateProject(Long id, Project projectDetails) {
        Optional<Project> optionalProject =
                projectRepository.findById(id);

        if (optionalProject.isEmpty()) {
            return null;
        }

        Project project = optionalProject.get();

        studentAccessService.requireStudentAccess(
                project.getStudent().getId()
        );

        project.setTitle(projectDetails.getTitle());
        project.setDescription(projectDetails.getDescription());
        project.setTechnologies(projectDetails.getTechnologies());
        project.setGithubUrl(projectDetails.getGithubUrl());
        project.setLiveUrl(projectDetails.getLiveUrl());

        return projectRepository.save(project);
    }

    @Transactional
    public void deleteProject(Long id) {
        Optional<Project> optionalProject =
                projectRepository.findById(id);

        if (optionalProject.isEmpty()) {
            return;
        }

        Project project = optionalProject.get();

        studentAccessService.requireStudentAccess(
                project.getStudent().getId()
        );

        projectRepository.delete(project);
    }
}