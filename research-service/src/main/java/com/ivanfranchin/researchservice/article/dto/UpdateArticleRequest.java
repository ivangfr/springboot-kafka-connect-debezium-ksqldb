package com.ivanfranchin.researchservice.article.dto;

import com.ivanfranchin.researchservice.article.model.Article;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

public record UpdateArticleRequest(
        @Schema(example = "Advantages of using Spring Boot over Play Framework") @Size(min = 1) String title) {

    public void update(Article article) {
        if (title != null) {
            article.setTitle(title);
        }
    }
}
