package com.devconnect.DevConnect.dto.project;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Body of POST /api/v1/projects. projectId and createdAt are server-controlled. */
public record CreateProjectRequest(

        @NotBlank(message = "Project title is required")
        @Size(max = 255, message = "Project title must not exceed 255 characters")
        String projectTitle,

        @NotBlank(message = "Project description is required")
        String projectDescription,

        /** Free-text skill names the project needs, e.g. ["Java", "Docker"]. */
        List<String> skills,

        /** Names of technologies used; stored as Skill records (created if missing). */
        List<String> techStack,

        @Size(max = 255, message = "GitHub URL must not exceed 255 characters")
        String gitHubUrl,

        @NotNull(message = "ownerId is required")
        Long ownerId,

        /** Optional initial members (developer id + role). */
        @Valid
        List<ProjectMemberRequest> members
) {
}
