package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;

import java.util.List;

/** Body of POST /api/v1/developers. id, createdAt and updatedAt are server-controlled. */
public record CreateDeveloperRequest(

        @NotBlank(message = "Name is required and must not be blank")
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        String name,

        @NotBlank(message = "Email is required and must not be blank")
        @Email(message = "Email must be a valid email address")
        @Size(max = 100, message = "Email must not exceed 100 characters")
        String email,

        @NotBlank(message = "Phone number is required and must not be blank")
        @Size(max = 20, message = "Phone number must not exceed 20 characters")
        String phoneNumber,

        @NotBlank(message = "Bio is required and must not be blank")
        @Size(max = 1000, message = "Bio must not exceed 1000 characters")
        String bio,

        @Size(max = 255, message = "City must not exceed 255 characters")
        String city,

        @NotNull(message = "Years of experience is required")
        @PositiveOrZero(message = "Years of experience cannot be negative")
        @DecimalMax(value = "60", message = "Years of experience cannot exceed 60")
        Double yearsOfExperience,

        @Size(max = 255, message = "Github URL must not exceed 255 characters")
        String githubUrl,

        @Size(max = 255, message = "LinkedIn URL must not exceed 255 characters")
        String linkedInUrl,

        /** Skill names, e.g. ["Java", "Spring Boot"]. Unknown skills are created automatically. */
        List<String> skills
) {
}
