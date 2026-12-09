package com.devconnect.DevConnect.dto.developer;

import java.time.LocalDateTime;
import java.util.List;

/** What the API returns for one developer (single and list responses). */
public record DeveloperResponse(
        Long id,
        String name,
        String email,
        String phoneNumber,
        String bio,
        String city,
        List<String> skills,
        String githubUrl,
        String linkedInUrl,
        Double yearsOfExperience,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
