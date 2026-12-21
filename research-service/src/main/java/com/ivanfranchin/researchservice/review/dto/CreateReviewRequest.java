package com.ivanfranchin.researchservice.review.dto;

import com.ivanfranchin.researchservice.article.model.Article;
import com.ivanfranchin.researchservice.researcher.model.Researcher;
import com.ivanfranchin.researchservice.review.model.Review;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record CreateReviewRequest(
        @Schema(example = "1") @Positive Long researcherId,
        @Schema(example = "1") @Positive Long articleId,
        @Schema(example = "Ln 56: replace the 'a' by 'an'") @NotBlank String comment) {

    public Review toDomain(Researcher researcher, Article article) {
        Review review = new Review();
        review.setResearcher(researcher);
        review.setArticle(article);
        review.setComment(comment);
        return review;
    }
}
