package com.ivanfranchin.researchservice.researcher;

import com.ivanfranchin.researchservice.researcher.model.Researcher;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Fetches {@code institute} eagerly for these queries because:
 * - {@code Researcher.institute} is LAZY;
 * - {@code spring.jpa.open-in-view} is disabled, so the entity is detached
 *   when the controller maps it to a response;
 * - without it, {@code findAll()} would trigger one extra query per researcher (N+1).
 */
@Repository
public interface ResearcherRepository extends JpaRepository<Researcher, Long> {

    @Override
    @EntityGraph(attributePaths = "institute")
    List<Researcher> findAll();

    @Override
    @EntityGraph(attributePaths = "institute")
    Optional<Researcher> findById(Long id);
}
