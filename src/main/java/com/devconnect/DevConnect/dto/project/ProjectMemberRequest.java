package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectMemberRole;
import jakarta.validation.constraints.NotNull;

/** One member to add when a project is created. role defaults to MEMBER when omitted. */
public record ProjectMemberRequest(

        @NotNull(message = "developerId is required")
        Long developerId,

        ProjectMemberRole role
) {
}
