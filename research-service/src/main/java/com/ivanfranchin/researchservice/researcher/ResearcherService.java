package com.ivanfranchin.researchservice.researcher;

import com.ivanfranchin.researchservice.institute.InstituteService;
import com.ivanfranchin.researchservice.institute.model.Institute;
import com.ivanfranchin.researchservice.researcher.dto.CreateResearcherRequest;
import com.ivanfranchin.researchservice.researcher.dto.UpdateResearcherRequest;
import com.ivanfranchin.researchservice.researcher.exception.ResearcherDeletionException;
import com.ivanfranchin.researchservice.researcher.exception.ResearcherNotFoundException;
import com.ivanfranchin.researchservice.researcher.model.Researcher;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class ResearcherService {

    private final ResearcherRepository researcherRepository;
    private final InstituteService instituteService;

    public List<Researcher> getAllResearchers() {
        return researcherRepository.findAll();
    }

    public Researcher validateAndGetResearcher(Long id) {
        return researcherRepository.findById(id).orElseThrow(() -> new ResearcherNotFoundException(id));
    }

    @Transactional
    public Researcher saveResearcher(Researcher researcher) {
        return researcherRepository.save(researcher);
    }

    @Transactional
    public void deleteResearcher(Researcher researcher) {
        try {
            researcherRepository.delete(researcher);
            researcherRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ResearcherDeletionException(researcher.getId());
        }
    }

    public Researcher createResearcher(CreateResearcherRequest createResearcherRequest) {
        Institute institute = instituteService.validateAndGetInstitute(createResearcherRequest.instituteId());
        return createResearcherRequest.toDomain(institute);
    }

    public void updateResearcher(UpdateResearcherRequest updateResearcherRequest, Researcher researcher) {
        Institute institute = updateResearcherRequest.instituteId() == null
                ? null
                : instituteService.validateAndGetInstitute(updateResearcherRequest.instituteId());
        updateResearcherRequest.update(researcher, institute);
    }
}
