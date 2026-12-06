package com.careerforge.backend.service;

import com.careerforge.backend.entity.Student;
import com.careerforge.backend.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

@Service
public class ProfilePhotoService {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    private static final Map<String, String> ALLOWED_TYPES = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/gif", ".gif"
    );

    private final StudentRepository studentRepository;
    private final StudentAccessService studentAccessService;

    private final Path uploadDirectory =
            Paths.get("uploads/profile-photos");

    public ProfilePhotoService(
            StudentRepository studentRepository,
            StudentAccessService studentAccessService) {
        this.studentRepository = studentRepository;
        this.studentAccessService = studentAccessService;
    }

    @Transactional
    public Student uploadProfilePhoto(
            Long studentId,
            MultipartFile file) throws IOException {

        // Verify that the authenticated user owns this student profile.
        Student student =
                studentAccessService.requireStudentAccess(studentId);

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please select a profile photo"
            );
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "Profile photo must not exceed 5 MB"
            );
        }

        String contentType = file.getContentType();

        if (contentType == null ||
                !ALLOWED_TYPES.containsKey(contentType.toLowerCase())) {
            throw new IllegalArgumentException(
                    "Only JPG, PNG and GIF images are allowed"
            );
        }

        // Verify actual image content, not only the supplied MIME type.
        BufferedImage image =
                ImageIO.read(file.getInputStream());

        if (image == null
                || image.getWidth() > 6000
                || image.getHeight() > 6000) {
            throw new IllegalArgumentException(
                    "Invalid image or image dimensions exceed the limit"
            );
        }

        Files.createDirectories(uploadDirectory);

        String extension =
                ALLOWED_TYPES.get(contentType.toLowerCase());

        String filename = UUID.randomUUID() + extension;

        Path targetPath = uploadDirectory.resolve(filename);

        Files.copy(file.getInputStream(), targetPath);

        student.setProfilePhotoUrl(
                "/uploads/profile-photos/" + filename
        );

        return studentRepository.save(student);
    }
}
