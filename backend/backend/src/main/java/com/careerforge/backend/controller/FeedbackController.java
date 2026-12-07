package com.careerforge.backend.controller;

import com.careerforge.backend.entity.Feedback;
import com.careerforge.backend.service.FeedbackService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @PostMapping
    public ResponseEntity<String> submitFeedback(
            @Valid @RequestBody FeedbackRequest request) {

        Feedback feedback = new Feedback();
        feedback.setName(request.getName().trim());
        feedback.setEmail(request.getEmail().trim().toLowerCase());
        feedback.setFeedbackType(request.getFeedbackType());
        feedback.setMessage(request.getMessage().trim());

        feedbackService.submitFeedback(feedback);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Thank you! Your feedback has been submitted successfully.");
    }

    public static class FeedbackRequest {

        @NotBlank
        @Size(max = 100)
        private String name;

        @NotBlank
        @Email
        @Size(max = 150)
        private String email;

        @NotBlank
        @Pattern(regexp = "Suggestion|Bug Report|General Feedback|Collaboration")
        private String feedbackType;

        @NotBlank
        @Size(max = 2000)
        private String message;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getFeedbackType() { return feedbackType; }
        public void setFeedbackType(String feedbackType) {
            this.feedbackType = feedbackType;
        }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }
}
