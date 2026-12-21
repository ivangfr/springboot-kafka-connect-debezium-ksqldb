package com.ivanfranchin.researchservice.review.dto;

import com.ivanfranchin.researchservice.review.model.Review;
import io.swagger.v3.oas.annotations.media.Schema;

public record UpdateReviewRequest(@Schema(example = "Ln 106: replace the 'for' by 'to'") String comment) {

    public void update(Review review) {
        if (comment != null) {
            review.setComment(comment);
        }
    }
}
