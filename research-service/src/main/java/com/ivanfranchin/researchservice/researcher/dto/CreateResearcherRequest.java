package com.ivanfranchin.researchservice.researcher.dto;

import com.ivanfranchin.researchservice.institute.model.Institute;
import com.ivanfranchin.researchservice.researcher.model.Researcher;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record CreateResearcherRequest(
        @Schema(example = "Ivan") @NotBlank String firstName,
        @Schema(example = "Franchin") @NotBlank String lastName,
        @Schema(example = "1") @Positive Long instituteId) {

    public Researcher toDomain(Institute institute) {
        Researcher researcher = new Researcher();
        researcher.setFirstName(firstName);
        researcher.setLastName(lastName);
        researcher.setInstitute(institute);
        return researcher;
    }
}
