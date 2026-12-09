package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.ProjectMemberResponse;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.List;

/** Converts Project entities into response DTOs (no nested entity graphs). */
@Component
public class ProjectMapper {

    private final DeveloperMapper developerMapper;

    public ProjectMapper(DeveloperMapper developerMapper) {
        this.developerMapper = developerMapper;
    }

    public ProjectResponse toResponse(Project p) {
        List<String> techStack = p.getTechStack().stream().map(Skill::getName).toList();
        List<ProjectMemberResponse> members = p.getMembers().stream().map(this::toMemberResponse).toList();

        return new ProjectResponse(
                p.getProjectId(),
                p.getProjectTitle(),
                p.getProjectDescription(),
                List.copyOf(p.getSkills()),
                techStack,
                p.getGitHubUrl(),
                developerMapper.toSummary(p.getProjectOwner()),
                members,
                p.getProjectCreatedAt());
    }

    private ProjectMemberResponse toMemberResponse(ProjectMember m) {
        return new ProjectMemberResponse(
                m.getDeveloper().getId(),
                m.getDeveloper().getName(),
                m.getRole(),
                m.getJoinedAt());
    }
}
