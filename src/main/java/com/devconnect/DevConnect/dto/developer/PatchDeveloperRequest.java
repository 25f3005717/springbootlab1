package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;

import java.util.List;

/**
 * Body of PATCH /api/v1/developers/{id} (partial update).
 * Omitted fields AND fields sent as explicit null are left unchanged.
 * "skills": [] clears all skills; "skills": ["Java"] replaces them.
 */
public record PatchDeveloperRequest(

        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        String name,

        @Email(message = "Email must be a valid email address")
        @Size(max = 100, message = "Email must not exceed 100 characters")
        String email,

        @Size(max = 20, message = "Phone number must not exceed 20 characters")
        String phoneNumber,

        @Size(max = 1000, message = "Bio must not exceed 1000 characters")
        String bio,

        @Size(max = 255, message = "City must not exceed 255 characters")
        String city,

        @PositiveOrZero(message = "Years of experience cannot be negative")
        @DecimalMax(value = "60", message = "Years of experience cannot exceed 60")
        Double yearsOfExperience,

        @Size(max = 255, message = "Github URL must not exceed 255 characters")
        String githubUrl,

        @Size(max = 255, message = "LinkedIn URL must not exceed 255 characters")
        String linkedInUrl,

        List<String> skills
) {
}
