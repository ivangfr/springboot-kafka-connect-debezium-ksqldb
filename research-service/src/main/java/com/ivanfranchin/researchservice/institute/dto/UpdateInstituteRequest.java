package com.ivanfranchin.researchservice.institute.dto;

import com.ivanfranchin.researchservice.institute.model.Institute;
import io.swagger.v3.oas.annotations.media.Schema;

public record UpdateInstituteRequest(@Schema(example = "UCSF") String name) {

    public void update(Institute institute) {
        if (name != null) {
            institute.setName(name);
        }
    }
}
