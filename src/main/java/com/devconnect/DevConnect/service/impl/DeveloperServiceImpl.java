package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequest;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.SkillResolver;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;
    private final DeveloperMapper developerMapper;

    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                SkillResolver skillResolver,
                                DeveloperMapper developerMapper) {
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
        this.developerMapper = developerMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(developerMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperById(Long id) {
        return developerMapper.toResponse(findDeveloper(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDeveloperBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill.trim()).stream()
                .map(developerMapper::toResponse)
                .toList();
    }

    @Override
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        String email = request.email().trim();
        String phone = request.phoneNumber().trim();
        if (developerRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("A developer with email " + email + " already exists");
        }
        if (developerRepository.existsByPhoneNumber(phone)) {
            throw new DuplicateResourceException("A developer with phone number " + phone + " already exists");
        }

        Developer developer = developerMapper.toEntity(request);
        developer.setSkills(skillResolver.resolve(request.skills()));
        return developerMapper.toResponse(developerRepository.save(developer));
    }

    @Override
    public DeveloperResponse replaceDeveloper(Long id, ReplaceDeveloperRequest request) {
        Developer developer = findDeveloper(id);
        assertEmailAndPhoneAvailable(request.email().trim(), request.phoneNumber().trim(), id);

        developerMapper.applyReplace(developer, request);          // id and createdAt are untouched
        developer.setSkills(skillResolver.resolve(request.skills()));
        // saveAndFlush so @PreUpdate has set updatedAt before we build the response
        return developerMapper.toResponse(developerRepository.saveAndFlush(developer));
    }

    @Override
    public DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request) {
        Developer developer = findDeveloper(id);

        if (request.email() != null) {
            String email = request.email().trim();
            if (developerRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
                throw new DuplicateResourceException("A developer with email " + email + " already exists");
            }
        }
        if (request.phoneNumber() != null) {
            String phone = request.phoneNumber().trim();
            if (developerRepository.existsByPhoneNumberAndIdNot(phone, id)) {
                throw new DuplicateResourceException("A developer with phone number " + phone + " already exists");
            }
        }

        developerMapper.applyPatch(developer, request);
        if (request.skills() != null) {                              // null = leave skills unchanged
            developer.setSkills(skillResolver.resolve(request.skills()));
        }
        return developerMapper.toResponse(developerRepository.saveAndFlush(developer));
    }

    // ─── helpers ─────────────────────────────────────────────────
    private Developer findDeveloper(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id " + id));
    }

    private void assertEmailAndPhoneAvailable(String email, String phone, Long excludeId) {
        if (developerRepository.existsByEmailIgnoreCaseAndIdNot(email, excludeId)) {
            throw new DuplicateResourceException("A developer with email " + email + " already exists");
        }
        if (developerRepository.existsByPhoneNumberAndIdNot(phone, excludeId)) {
            throw new DuplicateResourceException("A developer with phone number " + phone + " already exists");
        }
    }
}
