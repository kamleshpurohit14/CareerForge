package com.careerforge.backend.exception;

public class InternshipNotFoundException extends RuntimeException {

    public InternshipNotFoundException(String message) {
        super(message);
    }
}