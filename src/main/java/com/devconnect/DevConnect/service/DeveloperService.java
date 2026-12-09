package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequest;

import java.util.List;

public interface DeveloperService {

    /** Retrieves all developer profiles (empty list when there are none). */
    List<DeveloperResponse> getAllDevelopers();

    /** Retrieves a developer by ID. Throws ResourceNotFoundException (404) if missing. */
    DeveloperResponse getDeveloperById(Long id);

    /** Searches developers by skill name (case-insensitive). Empty list when nothing matches. */
    List<DeveloperResponse> getDeveloperBySkill(String skill);

    /** Creates a developer. Throws DuplicateResourceException (409) if email/phone already used. */
    DeveloperResponse createDeveloper(CreateDeveloperRequest request);

    /** Full update (PUT). 404 if missing, 409 if email/phone belong to another developer. */
    DeveloperResponse replaceDeveloper(Long id, ReplaceDeveloperRequest request);

    /** Partial update (PATCH). Null fields are ignored. 404 if missing, 409 on duplicates. */
    DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request);
}
