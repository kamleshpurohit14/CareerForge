package com.careerforge.backend.service;

import com.careerforge.backend.entity.Project;
import com.careerforge.backend.entity.Student;
import com.careerforge.backend.entity.User;
import com.careerforge.backend.repository.ProjectRepository;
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
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private StudentAccessService studentAccessService;

    @InjectMocks
    private ProjectService projectService;

    private Student createStudent(Long id) {
        Student student = new Student();
        student.setId(id);
        return student;
    }

    private Project createProject(Long id, Student student) {
        Project project = new Project();
        project.setId(id);
        project.setTitle("CareerForge");
        project.setDescription("Career guidance platform");
        project.setTechnologies("Java, Spring Boot, React");
        project.setGithubUrl("https://github.com/test/project");
        project.setLiveUrl("https://example.com");
        project.setStudent(student);
        return project;
    }

    @Test
    void studentCanCreateOwnProject() {
        Student student = createStudent(10L);
        Project project = createProject(99L, student);

        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(student);
        when(projectRepository.save(any(Project.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Project result = projectService.createProject(10L, project);

        assertNull(result.getId());
        assertSame(student, result.getStudent());
        verify(projectRepository).save(project);
    }

    @Test
    void studentCannotCreateProjectForAnotherStudent() {
        Project project = createProject(1L, createStudent(20L));

        when(studentAccessService.requireStudentAccess(20L))
                .thenThrow(new AccessDeniedException("Access denied"));

        assertThrows(
                AccessDeniedException.class,
                () -> projectService.createProject(20L, project)
        );

        verify(projectRepository, never()).save(any());
    }

    @Test
    void adminCanCreateProjectForAnyStudent() {
        Student student = createStudent(20L);
        Project project = createProject(1L, student);

        when(studentAccessService.requireStudentAccess(20L))
                .thenReturn(student);
        when(projectRepository.save(any(Project.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Project result = projectService.createProject(20L, project);

        assertSame(student, result.getStudent());
        assertNull(result.getId());
        verify(projectRepository).save(project);
    }

    @Test
    void studentCannotAccessAllProjects() {
        User user = new User();
        user.setRole(User.Role.STUDENT);

        when(studentAccessService.getCurrentUser()).thenReturn(user);

        assertThrows(
                AccessDeniedException.class,
                () -> projectService.getAllProjects()
        );

        verify(projectRepository, never()).findAll();
    }

    @Test
    void adminCanAccessAllProjects() {
        User user = new User();
        user.setRole(User.Role.ADMIN);

        List<Project> projects =
                List.of(createProject(1L, createStudent(10L)));

        when(studentAccessService.getCurrentUser()).thenReturn(user);
        when(projectRepository.findAll()).thenReturn(projects);

        assertEquals(projects, projectService.getAllProjects());
    }

    @Test
    void studentCannotReadAnotherStudentsProject() {
        Project project = createProject(1L, createStudent(20L));

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(project));
        when(studentAccessService.requireStudentAccess(20L))
                .thenThrow(new AccessDeniedException("Access denied"));

        assertThrows(
                AccessDeniedException.class,
                () -> projectService.getProjectById(1L)
        );
    }

    @Test
    void studentCanReadOwnProject() {
        Project project = createProject(1L, createStudent(10L));

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(project));
        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(project.getStudent());

        Optional<Project> result = projectService.getProjectById(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
    }

    @Test
    void studentCannotListAnotherStudentsProjects() {
        when(studentAccessService.requireStudentAccess(20L))
                .thenThrow(new AccessDeniedException("Access denied"));

        assertThrows(
                AccessDeniedException.class,
                () -> projectService.getProjectsByStudentId(20L)
        );

        verify(projectRepository, never()).findByStudentId(any());
    }

    @Test
    void studentCanListOwnProjects() {
        Student student = createStudent(10L);
        List<Project> projects =
                List.of(createProject(1L, student));

        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(student);
        when(projectRepository.findByStudentId(10L))
                .thenReturn(projects);

        assertEquals(projects, projectService.getProjectsByStudentId(10L));
    }

    @Test
    void adminCanListAnyStudentsProjects() {
        Student student = createStudent(20L);
        List<Project> projects =
                List.of(createProject(1L, student));

        when(studentAccessService.requireStudentAccess(20L))
                .thenReturn(student);
        when(projectRepository.findByStudentId(20L))
                .thenReturn(projects);

        assertEquals(projects, projectService.getProjectsByStudentId(20L));
    }

    @Test
    void studentCannotUpdateAnotherStudentsProject() {
        Project existing = createProject(1L, createStudent(20L));
        Project details = createProject(null, createStudent(10L));

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(existing));
        when(studentAccessService.requireStudentAccess(20L))
                .thenThrow(new AccessDeniedException("Access denied"));

        assertThrows(
                AccessDeniedException.class,
                () -> projectService.updateProject(1L, details)
        );

        verify(projectRepository, never()).save(any());
    }

    @Test
    void studentCanUpdateOwnProject() {
        Student student = createStudent(10L);
        Project existing = createProject(1L, student);

        Project details = new Project();
        details.setTitle("Updated Project");
        details.setDescription("Updated description");
        details.setTechnologies("Java, Spring Boot");
        details.setGithubUrl("https://github.com/test/updated");
        details.setLiveUrl("https://updated.example.com");

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(existing));
        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(student);
        when(projectRepository.save(any(Project.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Project result = projectService.updateProject(1L, details);

        assertEquals("Updated Project", result.getTitle());
        assertEquals("Updated description", result.getDescription());
        assertEquals("Java, Spring Boot", result.getTechnologies());
        assertSame(student, result.getStudent());
        verify(projectRepository).save(existing);
    }

    @Test
    void studentCannotDeleteAnotherStudentsProject() {
        Project project = createProject(1L, createStudent(20L));

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(project));
        when(studentAccessService.requireStudentAccess(20L))
                .thenThrow(new AccessDeniedException("Access denied"));

        assertThrows(
                AccessDeniedException.class,
                () -> projectService.deleteProject(1L)
        );

        verify(projectRepository, never()).delete(any(Project.class));
    }

    @Test
    void studentCanDeleteOwnProject() {
        Project project = createProject(1L, createStudent(10L));

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(project));
        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(project.getStudent());

        assertDoesNotThrow(() -> projectService.deleteProject(1L));

        verify(projectRepository).delete(project);
    }

    @Test
    void shouldReturnNullWhenProjectDoesNotExistDuringUpdate() {
        when(projectRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertNull(projectService.updateProject(99L, new Project()));

        verifyNoInteractions(studentAccessService);
        verify(projectRepository, never()).save(any());
    }

    @Test
    void shouldReturnEmptyWhenProjectDoesNotExist() {
        when(projectRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertTrue(projectService.getProjectById(99L).isEmpty());

        verifyNoInteractions(studentAccessService);
    }

    @Test
    void shouldNotDeleteWhenProjectDoesNotExist() {
        when(projectRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertDoesNotThrow(() -> projectService.deleteProject(99L));

        verifyNoInteractions(studentAccessService);
        verify(projectRepository, never()).delete(any(Project.class));
    }
}