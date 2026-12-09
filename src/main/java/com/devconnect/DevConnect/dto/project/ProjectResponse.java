package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.developer.DeveloperSummaryResponse;

import java.time.LocalDateTime;
import java.util.List;

/** What the API returns for one project (single and list responses). */
public record ProjectResponse(
        Long projectId,
        String projectTitle,
        String projectDescription,
        List<String> skills,
        List<String> techStack,
        String gitHubUrl,
        DeveloperSummaryResponse owner,
        List<ProjectMemberResponse> members,
        LocalDateTime createdAt
) {
}
