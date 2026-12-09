package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // ─── Duplicate rule: one owner cannot have two projects with the same title ───
    boolean existsByProjectTitleIgnoreCaseAndProjectOwner_Id(String projectTitle, Long ownerId);

    boolean existsByProjectTitleIgnoreCaseAndProjectOwner_IdAndProjectIdNot(
            String projectTitle, Long ownerId, Long projectId);

    // ─── Skill search ────────────────────────────────────────────
    // Matches the project's "skills" (list of strings) OR its "techStack" (list of Skill entities).
    // Two collection joins multiply rows, so DISTINCT is needed to avoid duplicate projects.
    @Query("SELECT DISTINCT p FROM Project p " +
            "LEFT JOIN p.skills s " +
            "LEFT JOIN p.techStack t " +
            "WHERE LOWER(s) = LOWER(:skill) OR LOWER(t.name) = LOWER(:skill)")
    List<Project> searchBySkill(@Param("skill") String skill);

    // ─── Projects of a developer: owned projects + projects where the developer is a member ───
    @Query("SELECT DISTINCT p FROM Project p " +
            "LEFT JOIN p.members m " +
            "WHERE p.projectOwner.id = :developerId OR m.developer.id = :developerId")
    List<Project> findAllByDeveloperId(@Param("developerId") Long developerId);
}
