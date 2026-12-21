package com.ivanfranchin.researchservice.review.dto;

import com.ivanfranchin.researchservice.review.model.Review;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

public record UpdateReviewRequest(
        @Schema(example = "Ln 106: replace the 'for' by 'to'") @Size(min = 1) String comment) {

    public void update(Review review) {
        if (comment != null) {
            review.setComment(comment);
        }
    }
}
