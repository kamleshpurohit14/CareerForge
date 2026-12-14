package com.careerforge.backend.dto;

import java.time.LocalDateTime;

public class AICareerGuidanceResponse {

    private Long id;
    private String guidanceText;
    private LocalDateTime createdAt;

    public AICareerGuidanceResponse() {
    }

    public AICareerGuidanceResponse(
            Long id,
            String guidanceText,
            LocalDateTime createdAt) {

        this.id = id;
        this.guidanceText = guidanceText;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getGuidanceText() {
        return guidanceText;
    }

    public void setGuidanceText(String guidanceText) {
        this.guidanceText = guidanceText;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}