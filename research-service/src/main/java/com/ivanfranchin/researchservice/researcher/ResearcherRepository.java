package com.ivanfranchin.researchservice.researcher;

import com.ivanfranchin.researchservice.researcher.model.Researcher;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResearcherRepository extends JpaRepository<Researcher, Long> {

    @Override
    @EntityGraph(attributePaths = "institute")
    List<Researcher> findAll();

    @Override
    @EntityGraph(attributePaths = "institute")
    Optional<Researcher> findById(Long id);
}
