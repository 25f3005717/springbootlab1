package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Body of PUT /api/v1/projects/{projectId} (full update).
 * Replaces title, description, skills, techStack, gitHubUrl and owner.
 * Omitted/null optional fields are cleared. Project members are NOT changed by PUT or PATCH.
 */
public record ReplaceProjectRequest(

        @NotBlank(message = "Project title is required")
        @Size(max = 255, message = "Project title must not exceed 255 characters")
        String projectTitle,

        @NotBlank(message = "Project description is required")
        String projectDescription,

        List<String> skills,

        List<String> techStack,

        @Size(max = 255, message = "GitHub URL must not exceed 255 characters")
        String gitHubUrl,

        @NotNull(message = "ownerId is required")
        Long ownerId
) {
}
