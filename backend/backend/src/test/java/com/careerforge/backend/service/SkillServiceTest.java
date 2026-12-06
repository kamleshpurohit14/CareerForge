package com.careerforge.backend.service;

import com.careerforge.backend.entity.Skill;
import com.careerforge.backend.entity.Student;
import com.careerforge.backend.entity.User;
import com.careerforge.backend.repository.SkillRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SkillServiceTest {

    @Mock
    private SkillRepository skillRepository;

    @Mock
    private StudentAccessService studentAccessService;

    @InjectMocks
    private SkillService skillService;

    private Student createStudent(Long id) {
        Student student = new Student();
        student.setId(id);
        return student;
    }

    private Skill createSkill(Long id, Student student) {
        Skill skill = new Skill();
        skill.setId(id);
        skill.setName("Java");
        skill.setLevel("Advanced");
        skill.setStudent(student);
        return skill;
    }

    @Test
    void studentCanCreateOwnSkill() {
        Student student = createStudent(10L);
        Skill skill = new Skill();

        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(student);
        when(skillRepository.save(skill)).thenReturn(skill);

        Skill result = skillService.createSkill(10L, skill);

        assertSame(student, result.getStudent());
        assertNull(result.getId());
        verify(studentAccessService).requireStudentAccess(10L);
        verify(skillRepository).save(skill);
    }

    @Test
    void studentCannotCreateSkillForAnotherStudent() {
        when(studentAccessService.requireStudentAccess(20L))
                .thenThrow(new AccessDeniedException("Access denied"));

        Skill skill = new Skill();

        assertThrows(
                AccessDeniedException.class,
                () -> skillService.createSkill(20L, skill)
        );

        verify(skillRepository, never()).save(any());
    }

    @Test
    void studentCannotAccessAllSkills() {
        User user = new User();
        user.setRole(User.Role.STUDENT);

        when(studentAccessService.getCurrentUser()).thenReturn(user);

        assertThrows(
                AccessDeniedException.class,
                () -> skillService.getAllSkills()
        );

        verify(skillRepository, never()).findAll();
    }

    @Test
    void adminCanAccessAllSkills() {
        User admin = new User();
        admin.setRole(User.Role.ADMIN);

        List<Skill> skills = List.of(new Skill());

        when(studentAccessService.getCurrentUser()).thenReturn(admin);
        when(skillRepository.findAll()).thenReturn(skills);

        assertEquals(skills, skillService.getAllSkills());
    }

    @Test
    void studentCannotReadAnotherStudentsSkill() {
        Student anotherStudent = createStudent(20L);
        Skill skill = createSkill(5L, anotherStudent);

        when(skillRepository.findById(5L))
                .thenReturn(Optional.of(skill));

        when(studentAccessService.requireStudentAccess(20L))
                .thenThrow(new AccessDeniedException("Access denied"));

        assertThrows(
                AccessDeniedException.class,
                () -> skillService.getSkillById(5L)
        );
    }

    @Test
    void studentCannotUpdateAnotherStudentsSkill() {
        Student anotherStudent = createStudent(20L);
        Skill existing = createSkill(5L, anotherStudent);

        when(skillRepository.findById(5L))
                .thenReturn(Optional.of(existing));

        when(studentAccessService.requireStudentAccess(20L))
                .thenThrow(new AccessDeniedException("Access denied"));

        Skill changes = new Skill();
        changes.setName("Spring Boot");

        assertThrows(
                AccessDeniedException.class,
                () -> skillService.updateSkill(5L, changes)
        );

        verify(skillRepository, never()).save(any());
    }

    @Test
    void studentCannotDeleteAnotherStudentsSkill() {
        Student anotherStudent = createStudent(20L);
        Skill existing = createSkill(5L, anotherStudent);

        when(skillRepository.findById(5L))
                .thenReturn(Optional.of(existing));

        when(studentAccessService.requireStudentAccess(20L))
                .thenThrow(new AccessDeniedException("Access denied"));

        assertThrows(
                AccessDeniedException.class,
                () -> skillService.deleteSkill(5L)
        );

        verify(skillRepository, never()).delete(any());
    }

    @Test
    void studentCanUpdateOwnSkill() {
        Student ownStudent = createStudent(10L);
        Skill existing = createSkill(5L, ownStudent);

        when(skillRepository.findById(5L))
                .thenReturn(Optional.of(existing));
        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(ownStudent);
        when(skillRepository.save(existing)).thenReturn(existing);

        Skill changes = new Skill();
        changes.setName("Spring Boot");
        changes.setLevel("Intermediate");

        Skill result = skillService.updateSkill(5L, changes);

        assertEquals("Spring Boot", result.getName());
        assertEquals("Intermediate", result.getLevel());
        assertSame(ownStudent, result.getStudent());
    }

    @Test
    void studentCanDeleteOwnSkill() {
        Student ownStudent = createStudent(10L);
        Skill existing = createSkill(5L, ownStudent);

        when(skillRepository.findById(5L))
                .thenReturn(Optional.of(existing));
        when(studentAccessService.requireStudentAccess(10L))
                .thenReturn(ownStudent);

        skillService.deleteSkill(5L);

        verify(skillRepository).delete(existing);
    }

    @Test
    void shouldReturnEmptyWhenSkillDoesNotExist() {
        when(skillRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertTrue(skillService.getSkillById(99L).isEmpty());

        verifyNoInteractions(studentAccessService);
    }

    @Test
    void shouldNotDeleteWhenSkillDoesNotExist() {
        when(skillRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertDoesNotThrow(() -> skillService.deleteSkill(99L));

        verify(skillRepository, never()).delete(any());
        verifyNoInteractions(studentAccessService);
    }
}