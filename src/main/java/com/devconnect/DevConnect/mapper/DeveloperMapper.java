package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.List;

/** Converts between Developer entities and developer DTOs. Skills are resolved by the service. */
@Component
public class DeveloperMapper {

    public Developer toEntity(CreateDeveloperRequest r) {
        Developer d = new Developer();
        d.setName(trim(r.name()));
        d.setEmail(trim(r.email()));
        d.setPhoneNumber(trim(r.phoneNumber()));
        d.setBio(r.bio());
        d.setCity(r.city());
        d.setYearsOfExperience(r.yearsOfExperience());
        d.setGithubInURL(r.githubUrl());
        d.setLinkedInURL(r.linkedInUrl());
        return d;
    }

    /** PUT: every permitted field is overwritten (optional ones may become null). */
    public void applyReplace(Developer d, ReplaceDeveloperRequest r) {
        d.setName(trim(r.name()));
        d.setEmail(trim(r.email()));
        d.setPhoneNumber(trim(r.phoneNumber()));
        d.setBio(r.bio());
        d.setCity(r.city());
        d.setYearsOfExperience(r.yearsOfExperience());
        d.setGithubInURL(r.githubUrl());
        d.setLinkedInURL(r.linkedInUrl());
    }

    /** PATCH: only non-null fields are applied; null (omitted or explicit) means "leave as is". */
    public void applyPatch(Developer d, PatchDeveloperRequest r) {
        if (r.name() != null) d.setName(trim(r.name()));
        if (r.email() != null) d.setEmail(trim(r.email()));
        if (r.phoneNumber() != null) d.setPhoneNumber(trim(r.phoneNumber()));
        if (r.bio() != null) d.setBio(r.bio());
        if (r.city() != null) d.setCity(r.city());
        if (r.yearsOfExperience() != null) d.setYearsOfExperience(r.yearsOfExperience());
        if (r.githubUrl() != null) d.setGithubInURL(r.githubUrl());
        if (r.linkedInUrl() != null) d.setLinkedInURL(r.linkedInUrl());
    }

    public DeveloperResponse toResponse(Developer d) {
        List<String> skillNames = d.getSkills().stream().map(Skill::getName).toList();
        return new DeveloperResponse(
                d.getId(),
                d.getName(),
                d.getEmail(),
                d.getPhoneNumber(),
                d.getBio(),
                d.getCity(),
                skillNames,
                d.getGithubInURL(),
                d.getLinkedInURL(),
                d.getYearsOfExperience(),
                d.getCreatedAt(),
                d.getUpdatedAt());
    }

    public DeveloperSummaryResponse toSummary(Developer d) {
        return new DeveloperSummaryResponse(d.getId(), d.getName());
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
