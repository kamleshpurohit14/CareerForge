package com.careerforge.backend.service;

import com.careerforge.backend.entity.Student;
import com.careerforge.backend.entity.User;
import com.careerforge.backend.exception.StudentNotFoundException;
import com.careerforge.backend.repository.StudentRepository;
import com.careerforge.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final StudentAccessService studentAccessService;

    public StudentService(
            StudentRepository studentRepository,
            UserRepository userRepository,
            StudentAccessService studentAccessService) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.studentAccessService = studentAccessService;
    }

    @Transactional
    public Student saveStudent(Student student) {

        User user = studentAccessService.getCurrentUser();

        if (user.getRole() != User.Role.STUDENT) {
            throw new AccessDeniedException("Only students can create student profiles");
        }

        if (user.getStudent() != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Student profile already exists"
            );
        }

        Student newStudent = new Student();

        newStudent.setFullName(student.getFullName());
        newStudent.setEmail(user.getEmail());
        newStudent.setPhone(student.getPhone());
        newStudent.setCollege(student.getCollege());
        newStudent.setBranch(student.getBranch());
        newStudent.setSemester(student.getSemester());
        newStudent.setCgpa(student.getCgpa());
        newStudent.setCareerGoal(student.getCareerGoal());

        Student savedStudent = studentRepository.save(newStudent);

        user.setStudent(savedStudent);
        userRepository.save(user);

        return savedStudent;
    }

    @Transactional(readOnly = true)
    public List<Student> getAllStudents() {

        User user = studentAccessService.getCurrentUser();

        if (user.getRole() != User.Role.ADMIN) {
            throw new AccessDeniedException("Admin permission required");
        }

        return studentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Student getStudentById(Long id) {
        return studentAccessService.requireStudentAccess(id);
    }

    @Transactional(readOnly = true)
    public Student getStudentByEmail(String email) {

        User user = studentAccessService.getCurrentUser();

        if (user.getRole() != User.Role.ADMIN
                && !user.getEmail().equalsIgnoreCase(email)) {
            throw new AccessDeniedException(
                    "You are not allowed to access this student's profile"
            );
        }

        return studentRepository.findByEmail(email)
                .orElseThrow(() -> new StudentNotFoundException(
                        "Student not found"
                ));
    }

    @Transactional
    public Student updateStudent(Long id, Student student) {

        Student existingStudent =
                studentAccessService.requireStudentAccess(id);

        existingStudent.setFullName(student.getFullName());
        existingStudent.setPhone(student.getPhone());
        existingStudent.setCollege(student.getCollege());
        existingStudent.setBranch(student.getBranch());
        existingStudent.setSemester(student.getSemester());
        existingStudent.setCgpa(student.getCgpa());
        existingStudent.setCareerGoal(student.getCareerGoal());

        return studentRepository.save(existingStudent);
    }

    @Transactional
    public void deleteStudent(Long id) {

        User user = studentAccessService.getCurrentUser();

        if (user.getRole() != User.Role.ADMIN) {
            throw new AccessDeniedException("Admin permission required");
        }

        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(
                        "Student not found with id: " + id
                ));

        userRepository.findByStudent_Id(id).ifPresent(owner -> {
            owner.setStudent(null);
            userRepository.save(owner);
        });

        studentRepository.delete(student);
    }
}
