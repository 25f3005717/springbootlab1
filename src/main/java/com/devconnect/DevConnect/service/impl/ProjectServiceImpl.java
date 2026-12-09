package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequest;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import com.devconnect.DevConnect.service.SkillResolver;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;
    private final ProjectMapper projectMapper;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillResolver skillResolver,
                              ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
        this.projectMapper = projectMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream().map(projectMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long projectId) {
        return projectMapper.toResponse(findProject(projectId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectBySkill(String skill) {
        return projectRepository.searchBySkill(skill.trim()).stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer not found with id " + developerId);
        }
        return projectRepository.findAllByDeveloperId(developerId).stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    public ProjectResponse createProject(CreateProjectRequest request) {
        Developer owner = findDeveloper(request.ownerId());
        String title = request.projectTitle().trim();

        if (projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwner_Id(title, owner.getId())) {
            throw new DuplicateResourceException(
                    "Developer " + owner.getId() + " already owns a project titled '" + title + "'");
        }

        Project project = new Project();
        project.setProjectTitle(title);
        project.setProjectDescription(request.projectDescription());
        project.setGitHubUrl(request.gitHubUrl());
        project.setProjectOwner(owner);
        project.setSkills(skillResolver.normalize(request.skills()));
        project.setTechStack(skillResolver.resolve(request.techStack()));

        if (request.members() != null) {
            Set<Long> seen = new HashSet<>();
            for (ProjectMemberRequest memberRequest : request.members()) {
                if (!seen.add(memberRequest.developerId())) {
                    throw new DuplicateResourceException(
                            "Developer " + memberRequest.developerId() + " is listed more than once as a member");
                }
                Developer developer = findDeveloper(memberRequest.developerId());

                ProjectMember member = new ProjectMember();
                member.setDeveloper(developer);
                member.setProject(project);
                member.setRole(memberRequest.role() == null ? ProjectMemberRole.MEMBER : memberRequest.role());
                project.getMembers().add(member);       // saved through cascade = ALL
            }
        }

        return projectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    public ProjectResponse replaceProject(Long projectId, ReplaceProjectRequest request) {
        Project project = findProject(projectId);
        Developer owner = findDeveloper(request.ownerId());
        String title = request.projectTitle().trim();

        if (projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwner_IdAndProjectIdNot(
                title, owner.getId(), projectId)) {
            throw new DuplicateResourceException(
                    "Developer " + owner.getId() + " already owns a project titled '" + title + "'");
        }

        // projectId, projectCreatedAt and members are preserved
        project.setProjectTitle(title);
        project.setProjectDescription(request.projectDescription());
        project.setGitHubUrl(request.gitHubUrl());
        project.setProjectOwner(owner);
        project.setSkills(skillResolver.normalize(request.skills()));
        project.setTechStack(skillResolver.resolve(request.techStack()));

        return projectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    @Override
    public ProjectResponse updateProject(Long projectId, PatchProjectRequest request) {
        Project project = findProject(projectId);

        Developer owner = request.ownerId() != null
                ? findDeveloper(request.ownerId())
                : project.getProjectOwner();
        String title = request.projectTitle() != null
                ? request.projectTitle().trim()
                : project.getProjectTitle();

        if (projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwner_IdAndProjectIdNot(
                title, owner.getId(), projectId)) {
            throw new DuplicateResourceException(
                    "Developer " + owner.getId() + " already owns a project titled '" + title + "'");
        }

        project.setProjectTitle(title);
        project.setProjectOwner(owner);
        if (request.projectDescription() != null) project.setProjectDescription(request.projectDescription());
        if (request.gitHubUrl() != null) project.setGitHubUrl(request.gitHubUrl());
        if (request.skills() != null) project.setSkills(skillResolver.normalize(request.skills()));
        if (request.techStack() != null) project.setTechStack(skillResolver.resolve(request.techStack()));

        return projectMapper.toResponse(projectRepository.saveAndFlush(project));
    }

    // ─── helpers ─────────────────────────────────────────────────
    private Project findProject(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id " + projectId));
    }

    private Developer findDeveloper(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id " + developerId));
    }
}
