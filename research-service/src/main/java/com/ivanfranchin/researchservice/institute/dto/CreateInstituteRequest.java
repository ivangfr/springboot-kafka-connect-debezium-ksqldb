package com.ivanfranchin.researchservice.institute.dto;

import com.ivanfranchin.researchservice.institute.model.Institute;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record CreateInstituteRequest(@Schema(example = "MIT") @NotBlank String name) {

    public Institute toDomain() {
        Institute institute = new Institute();
        institute.setName(name);
        return institute;
    }
}
