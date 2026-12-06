package com.careerforge.backend.service;

import com.careerforge.backend.entity.Skill;
import com.careerforge.backend.entity.Student;
import com.careerforge.backend.entity.User;
import com.careerforge.backend.repository.SkillRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class SkillService {

    private final SkillRepository skillRepository;
    private final StudentAccessService studentAccessService;

    public SkillService(
            SkillRepository skillRepository,
            StudentAccessService studentAccessService) {
        this.skillRepository = skillRepository;
        this.studentAccessService = studentAccessService;
    }

    @Transactional
    public Skill createSkill(Long studentId, Skill skill) {
        Student student =
                studentAccessService.requireStudentAccess(studentId);

        skill.setId(null);
        skill.setStudent(student);

        return skillRepository.save(skill);
    }

    public List<Skill> getAllSkills() {
        User currentUser = studentAccessService.getCurrentUser();

        if (currentUser.getRole() != User.Role.ADMIN) {
            throw new AccessDeniedException(
                    "Only administrators can view all skills"
            );
        }

        return skillRepository.findAll();
    }

    public Optional<Skill> getSkillById(Long id) {
        Optional<Skill> optionalSkill = skillRepository.findById(id);

        optionalSkill.ifPresent(skill ->
                studentAccessService.requireStudentAccess(
                        skill.getStudent().getId()
                )
        );

        return optionalSkill;
    }

    @Transactional
    public Skill updateSkill(Long id, Skill skillDetails) {
        Optional<Skill> optionalSkill = skillRepository.findById(id);

        if (optionalSkill.isEmpty()) {
            return null;
        }

        Skill skill = optionalSkill.get();

        studentAccessService.requireStudentAccess(
                skill.getStudent().getId()
        );

        skill.setName(skillDetails.getName());
        skill.setLevel(skillDetails.getLevel());

        return skillRepository.save(skill);
    }

    @Transactional
    public void deleteSkill(Long id) {
        Optional<Skill> optionalSkill = skillRepository.findById(id);

        if (optionalSkill.isEmpty()) {
            return;
        }

        Skill skill = optionalSkill.get();

        studentAccessService.requireStudentAccess(
                skill.getStudent().getId()
        );

        skillRepository.delete(skill);
    }
}