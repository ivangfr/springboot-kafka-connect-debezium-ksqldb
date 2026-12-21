package com.ivanfranchin.researchservice.researcher.dto;

import com.ivanfranchin.researchservice.institute.model.Institute;
import com.ivanfranchin.researchservice.researcher.model.Researcher;
import io.swagger.v3.oas.annotations.media.Schema;

public record UpdateResearcherRequest(
        @Schema(example = "Ivan2") String firstName,
        @Schema(example = "Franchin2") String lastName,
        @Schema(example = "2") Long instituteId) {

    public void update(Researcher researcher, Institute institute) {
        if (firstName != null) {
            researcher.setFirstName(firstName);
        }
        if (lastName != null) {
            researcher.setLastName(lastName);
        }
        if (institute != null) {
            researcher.setInstitute(institute);
        }
    }
}
