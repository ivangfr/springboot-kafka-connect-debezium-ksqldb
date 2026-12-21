package com.ivanfranchin.researchservice.simulation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record RandomReviewsRequest(
        @Schema(example = "10") @Positive Integer total,
        @Schema(example = "100") @PositiveOrZero Integer sleep) {
}
