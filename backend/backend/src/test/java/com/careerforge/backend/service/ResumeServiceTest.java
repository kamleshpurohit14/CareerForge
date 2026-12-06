package com.careerforge.backend.service;

import com.careerforge.backend.dto.ResumeRequest;
import com.careerforge.backend.dto.ResumeResponse;
import com.careerforge.backend.entity.Resume;
import com.careerforge.backend.entity.Student;
import com.careerforge.backend.entity.User;
import com.careerforge.backend.repository.ResumeRepository;
import com.careerforge.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResumeServiceTest {

    @Mock
    private ResumeRepository resumeRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ResumeService resumeService;

    private Student createStudent(Long id) {
        Student student = new Student();
        student.setId(id);
        student.setFullName("Test Student");
        student.setEmail("student@example.com");
        return student;
    }

    private User createUser(Student student) {
        User user = new User();
        user.setEmail("student@example.com");
        user.setRole(User.Role.STUDENT);
        user.setStudent(student);
        return user;
    }

    private ResumeRequest createRequest() {
        ResumeRequest request = new ResumeRequest();
        request.setFullName("Test Student");
        request.setEmail("student@example.com");
        request.setPhone("9876543210");
        request.setLocation("Dehradun");
        request.setLinkedin("https://linkedin.com/in/test");
        request.setGithub("https://github.com/test");
        request.setSummary("Java Backend Developer");
        request.setDegree("B.Tech CSE");
        request.setCollege("Test University");
        request.setGraduationYear("2027");
        request.setCgpa("8.5");
        request.setSkills("Java, Spring Boot, SQL");
        request.setProjects("CareerForge");
        request.setExperience("Java Internship");
        request.setCertifications("Oracle Java Foundations");
        return request;
    }

    private Resume createResume(Student student) {
        Resume resume = new Resume();
        resume.setStudent(student);
        resume.setFullName("Test Student");
        resume.setEmail("student@example.com");
        resume.setPhone("9876543210");
        resume.setSummary("Java Developer");
        resume.setSkills("Java, Spring Boot");
        return resume;
    }

    @Test
    void studentCanCreateOwnResume() {
        Student student = createStudent(10L);
        User user = createUser(student);
        ResumeRequest request = createRequest();

        when(userRepository.findByEmail("student@example.com"))
                .thenReturn(Optional.of(user));
        when(resumeRepository.save(any(Resume.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ResumeResponse result =
                resumeService.saveResume("student@example.com", request);

        assertEquals("Test Student", result.getFullName());
        assertEquals("Java, Spring Boot, SQL", result.getSkills());

        verify(resumeRepository).save(argThat(resume ->
                resume.getStudent() == student
                        && "Test Student".equals(resume.getFullName())
                        && "B.Tech CSE".equals(resume.getDegree())
        ));
    }

    @Test
    void studentCanUpdateOwnResume() {
        Student student = createStudent(10L);
        User user = createUser(student);
        Resume existing = createResume(student);
        ResumeRequest request = createRequest();
        request.setFullName("Updated Student");
        request.setSummary("Updated Java Developer");

        when(userRepository.findByEmail("student@example.com"))
                .thenReturn(Optional.of(user));
        when(resumeRepository.findByIdAndStudentId(1L, 10L))
                .thenReturn(Optional.of(existing));
        when(resumeRepository.save(any(Resume.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ResumeResponse result = resumeService.updateResume(
                1L, "student@example.com", request
        );

        assertEquals("Updated Student", result.getFullName());
        assertEquals("Updated Java Developer", result.getSummary());
        assertSame(student, existing.getStudent());

        verify(resumeRepository).findByIdAndStudentId(1L, 10L);
        verify(resumeRepository).save(existing);
    }

    @Test
    void studentCannotUpdateAnotherStudentsResume() {
        Student student = createStudent(10L);
        User user = createUser(student);

        when(userRepository.findByEmail("student@example.com"))
                .thenReturn(Optional.of(user));
        when(resumeRepository.findByIdAndStudentId(1L, 10L))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                resumeService.updateResume(
                        1L, "student@example.com", createRequest()
                )
        );

        verify(resumeRepository, never()).save(any(Resume.class));
    }

    @Test
    void studentCanGetOwnResumes() {
        Student student = createStudent(10L);
        User user = createUser(student);
        List<Resume> resumes = List.of(createResume(student));

        when(userRepository.findByEmail("student@example.com"))
                .thenReturn(Optional.of(user));
        when(resumeRepository.findByStudentId(10L))
                .thenReturn(resumes);

        List<ResumeResponse> result =
                resumeService.getStudentResumes("student@example.com");

        assertEquals(1, result.size());
        assertEquals("Test Student", result.get(0).getFullName());

        verify(resumeRepository).findByStudentId(10L);
    }

    @Test
    void studentCanGetOwnResumeById() {
        Student student = createStudent(10L);
        User user = createUser(student);
        Resume resume = createResume(student);

        when(userRepository.findByEmail("student@example.com"))
                .thenReturn(Optional.of(user));
        when(resumeRepository.findByIdAndStudentId(1L, 10L))
                .thenReturn(Optional.of(resume));

        ResumeResponse result =
                resumeService.getResume(1L, "student@example.com");

        assertEquals("Test Student", result.getFullName());
        verify(resumeRepository).findByIdAndStudentId(1L, 10L);
    }

    @Test
    void studentCannotGetAnotherStudentsResume() {
        Student student = createStudent(10L);
        User user = createUser(student);

        when(userRepository.findByEmail("student@example.com"))
                .thenReturn(Optional.of(user));
        when(resumeRepository.findByIdAndStudentId(1L, 10L))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                resumeService.getResume(1L, "student@example.com")
        );
    }

    @Test
    void studentCanDeleteOwnResume() {
        Student student = createStudent(10L);
        User user = createUser(student);
        Resume resume = createResume(student);

        when(userRepository.findByEmail("student@example.com"))
                .thenReturn(Optional.of(user));
        when(resumeRepository.findByIdAndStudentId(1L, 10L))
                .thenReturn(Optional.of(resume));

        assertDoesNotThrow(() ->
                resumeService.deleteResume(1L, "student@example.com")
        );

        verify(resumeRepository).delete(resume);
    }

    @Test
    void studentCannotDeleteAnotherStudentsResume() {
        Student student = createStudent(10L);
        User user = createUser(student);

        when(userRepository.findByEmail("student@example.com"))
                .thenReturn(Optional.of(user));
        when(resumeRepository.findByIdAndStudentId(1L, 10L))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                resumeService.deleteResume(1L, "student@example.com")
        );

        verify(resumeRepository, never()).delete(any(Resume.class));
    }

    @Test
    void shouldThrowExceptionWhenUserDoesNotExist() {
        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                resumeService.getStudentResumes("unknown@example.com")
        );

        verifyNoInteractions(resumeRepository);
    }

    @Test
    void shouldThrowExceptionWhenStudentProfileDoesNotExist() {
        User user = createUser(null);

        when(userRepository.findByEmail("student@example.com"))
                .thenReturn(Optional.of(user));

        assertThrows(IllegalStateException.class, () ->
                resumeService.saveResume(
                        "student@example.com", createRequest()
                )
        );

        verifyNoInteractions(resumeRepository);
    }
}