package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Body of PATCH /api/v1/projects/{projectId} (partial update).
 * Omitted fields AND explicit null are left unchanged.
 * "skills": [] / "techStack": [] clear the list; a non-empty list replaces it.
 */
public record PatchProjectRequest(

        @Size(max = 255, message = "Project title must not exceed 255 characters")
        String projectTitle,

        String projectDescription,

        List<String> skills,

        List<String> techStack,

        @Size(max = 255, message = "GitHub URL must not exceed 255 characters")
        String gitHubUrl,

        Long ownerId
) {
}
