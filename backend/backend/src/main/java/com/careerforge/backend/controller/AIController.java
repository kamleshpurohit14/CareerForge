
package com.careerforge.backend.controller;

import com.careerforge.backend.dto.ResumeSummaryRequest;
import com.careerforge.backend.dto.ProjectDescriptionRequest;
import com.careerforge.backend.dto.AICareerGuidanceResponse;
import com.careerforge.backend.service.AIService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AIController {

    private final AIService aiService;

    public AIController(AIService aiService) {
        this.aiService = aiService;
    }

    // Existing AI Career Guidance API — kept unchanged
    @GetMapping("/{studentId}")
    public ResponseEntity<String> generateCareerInsight(
            @PathVariable Long studentId) {

        String response =
                aiService.generateCareerInsight(studentId);

        return ResponseEntity.ok(response);
    }

    // Retrieve saved AI Career Guidance history
    @GetMapping("/{studentId}/history")
    public ResponseEntity<java.util.List<AICareerGuidanceResponse>> getCareerGuidanceHistory(
            @PathVariable Long studentId) {

        return ResponseEntity.ok(
                aiService.getCareerGuidanceHistory(studentId)
        );
    }
    // Existing AI Resume Summary API — kept unchanged
    @PostMapping("/resume-summary")
    public ResponseEntity<String> generateResumeSummary(
            @RequestBody ResumeSummaryRequest request) {

        String summary =
                aiService.generateResumeSummary(request);

        return ResponseEntity.ok(summary);
    }

    // New AI Project Description Improver API
    @PostMapping("/project-description")
    public ResponseEntity<String> improveProjectDescription(
            @RequestBody ProjectDescriptionRequest request) {

        String description =
                aiService.improveProjectDescription(request);

        return ResponseEntity.ok(description);
    }
}
