package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequest;

import java.util.List;

public interface ProjectService {

    /** All projects (empty list when there are none). */
    List<ProjectResponse> getAllProjects();

    /** Project by ID. Throws ResourceNotFoundException (404) if missing. */
    ProjectResponse getProjectById(Long projectId);

    /** Projects whose skills or techStack contain the skill (case-insensitive). */
    List<ProjectResponse> getProjectBySkill(String skill);

    /** Projects owned by, or joined by, the developer. 404 if the developer does not exist. */
    List<ProjectResponse> getProjectByDeveloperId(Long developerId);

    /** Creates a project. 404 if owner/member developer missing, 409 on duplicate title for owner. */
    ProjectResponse createProject(CreateProjectRequest request);

    /** Full update (PUT). */
    ProjectResponse replaceProject(Long projectId, ReplaceProjectRequest request);

    /** Partial update (PATCH). Null fields are ignored. */
    ProjectResponse updateProject(Long projectId, PatchProjectRequest request);
}
