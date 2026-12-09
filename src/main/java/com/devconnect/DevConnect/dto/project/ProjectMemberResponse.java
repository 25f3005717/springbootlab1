package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectMemberRole;

import java.time.LocalDateTime;

/** A project member as shown inside a project response. */
public record ProjectMemberResponse(
        Long developerId,
        String developerName,
        ProjectMemberRole role,
        LocalDateTime joinedAt
) {
}
