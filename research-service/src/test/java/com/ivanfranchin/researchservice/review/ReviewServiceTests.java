package com.ivanfranchin.researchservice.review;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.ivanfranchin.researchservice.article.ArticleService;
import com.ivanfranchin.researchservice.article.model.Article;
import com.ivanfranchin.researchservice.institute.model.Institute;
import com.ivanfranchin.researchservice.researcher.ResearcherService;
import com.ivanfranchin.researchservice.researcher.exception.ResearcherNotFoundException;
import com.ivanfranchin.researchservice.researcher.model.Researcher;
import com.ivanfranchin.researchservice.review.dto.CreateReviewRequest;
import com.ivanfranchin.researchservice.review.exception.ReviewDeletionException;
import com.ivanfranchin.researchservice.review.exception.ReviewNotFoundException;
import com.ivanfranchin.researchservice.review.model.Review;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
@Import(ReviewService.class)
class ReviewServiceTests {

  @Autowired private ReviewService reviewService;
  @MockitoBean private ReviewRepository reviewRepository;
  @MockitoBean private ResearcherService researcherService;
  @MockitoBean private ArticleService articleService;

  @Test
  void testCreateReviewMapsRequestWithValidatedResearcherAndArticle() {
    Researcher researcher = researcher(2L);
    Article article = article(3L);
    given(researcherService.validateAndGetResearcher(2L)).willReturn(researcher);
    given(articleService.validateAndGetArticle(3L)).willReturn(article);

    Review review = reviewService.createReview(new CreateReviewRequest(2L, 3L, "Great article"));

    assertThat(review.getResearcher()).isSameAs(researcher);
    assertThat(review.getArticle()).isSameAs(article);
    assertThat(review.getComment()).isEqualTo("Great article");
  }

  @Test
  void testCreateReviewStopsWhenResearcherIsNotFound() {
    given(researcherService.validateAndGetResearcher(2L))
        .willThrow(new ResearcherNotFoundException(2L));

    assertThatThrownBy(
            () -> reviewService.createReview(new CreateReviewRequest(2L, 3L, "Great article")))
        .isInstanceOf(ResearcherNotFoundException.class)
        .hasMessageContaining("2");
    verifyNoInteractions(articleService);
  }

  @Test
  void testValidateAndGetReviewThrowsNotFoundWhenMissing() {
    given(reviewRepository.findById(1L)).willReturn(Optional.empty());

    assertThatThrownBy(() -> reviewService.validateAndGetReview(1L))
        .isInstanceOf(ReviewNotFoundException.class)
        .hasMessageContaining("1");
  }

  @Test
  void testDeleteReviewDeletesAndFlushes() {
    Review review = review(1L);

    reviewService.deleteReview(review);

    verify(reviewRepository).delete(review);
    verify(reviewRepository).flush();
  }

  @Test
  void testDeleteReviewThrowsDeletionExceptionWhenRepositoryFails() {
    Review review = review(1L);
    willThrow(new org.springframework.dao.DataIntegrityViolationException("constraint violation"))
        .given(reviewRepository)
        .delete(review);

    assertThatThrownBy(() -> reviewService.deleteReview(review))
        .isInstanceOf(ReviewDeletionException.class)
        .hasMessageContaining("1");
    verify(reviewRepository, never()).flush();
  }

  private Review review(Long id) {
    Review review = Review.from(article(3L), researcher(2L), "Great article");
    review.setId(id);
    return review;
  }

  private Researcher researcher(Long id) {
    Institute institute = new Institute();
    institute.setId(1L);
    Researcher researcher = new Researcher();
    researcher.setId(id);
    researcher.setInstitute(institute);
    return researcher;
  }

  private Article article(Long id) {
    Article article = new Article();
    article.setId(id);
    return article;
  }
}
