package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Turns skill names from request DTOs into Skill entities (reusing existing rows, creating new ones). */
@Component
public class SkillResolver {

    private final SkillRepository skillRepository;

    public SkillResolver(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    /** Trims names, drops null/blank ones and removes case-insensitive duplicates (keeps order). */
    public List<String> normalize(List<String> names) {
        Map<String, String> unique = new LinkedHashMap<>();
        if (names != null) {
            for (String name : names) {
                if (name == null) continue;
                String trimmed = name.trim();
                if (trimmed.isEmpty()) continue;
                unique.putIfAbsent(trimmed.toLowerCase(Locale.ROOT), trimmed);
            }
        }
        return new ArrayList<>(unique.values());
    }

    /** Finds each skill by name (ignoring case) and creates it when it does not exist yet. */
    public List<Skill> resolve(List<String> names) {
        List<Skill> skills = new ArrayList<>();
        for (String name : normalize(names)) {
            Skill skill = skillRepository.findByNameIgnoreCase(name)
                    .orElseGet(() -> skillRepository.save(new Skill(name)));
            skills.add(skill);
        }
        return skills;
    }
}
