package com.ivanfranchin.researchservice.review;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willDoNothing;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ivanfranchin.researchservice.article.model.Article;
import com.ivanfranchin.researchservice.institute.model.Institute;
import com.ivanfranchin.researchservice.researcher.model.Researcher;
import com.ivanfranchin.researchservice.review.dto.CreateReviewRequest;
import com.ivanfranchin.researchservice.review.dto.UpdateReviewRequest;
import com.ivanfranchin.researchservice.review.exception.ReviewDeletionException;
import com.ivanfranchin.researchservice.review.exception.ReviewNotFoundException;
import com.ivanfranchin.researchservice.review.model.Review;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

@WebMvcTest(ReviewController.class)
class ReviewControllerTests {

  private static final String API_REVIEWS_URL = "/api/reviews";
  private static final String API_REVIEW_ID_URL = "/api/reviews/{id}";

  @Autowired private MockMvc mockMvc;
  @Autowired private JsonMapper jsonMapper;
  @MockitoBean private ReviewService reviewService;

  @Test
  void testGetReviewReturnsReview() throws Exception {
    Review review = review(1L, 2L, 3L, "Great article");
    given(reviewService.validateAndGetReview(1L)).willReturn(review);

    mockMvc
        .perform(get(API_REVIEW_ID_URL, 1L))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.id", is(1)))
        .andExpect(jsonPath("$.researcherId", is(2)))
        .andExpect(jsonPath("$.articleId", is(3)))
        .andExpect(jsonPath("$.comment", is("Great article")));
  }

  @Test
  void testGetReviewReturns404WhenNotFound() throws Exception {
    given(reviewService.validateAndGetReview(1L)).willThrow(new ReviewNotFoundException(1L));

    mockMvc.perform(get(API_REVIEW_ID_URL, 1L)).andExpect(status().isNotFound());
  }

  @Test
  void testCreateReviewReturns201WithCreatedReview() throws Exception {
    Review created = review(1L, 2L, 3L, "Great article");
    given(reviewService.createReview(any(CreateReviewRequest.class))).willReturn(created);
    given(reviewService.saveReview(created)).willReturn(created);

    CreateReviewRequest request = new CreateReviewRequest(2L, 3L, "Great article");
    mockMvc
        .perform(
            post(API_REVIEWS_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)))
        .andExpect(status().isCreated())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.id", is(1)))
        .andExpect(jsonPath("$.researcherId", is(2)))
        .andExpect(jsonPath("$.articleId", is(3)))
        .andExpect(jsonPath("$.comment", is("Great article")));

    verify(reviewService).saveReview(created);
  }

  @Test
  void testCreateReviewReturns400WhenCommentIsBlank() throws Exception {
    CreateReviewRequest request = new CreateReviewRequest(2L, 3L, "");

    mockMvc
        .perform(
            post(API_REVIEWS_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest());

    verify(reviewService, never()).saveReview(any(Review.class));
  }

  @Test
  void testUpdateReviewReturns200WithUpdatedReview() throws Exception {
    Review review = review(1L, 2L, 3L, "Old comment");
    given(reviewService.validateAndGetReview(1L)).willReturn(review);
    given(reviewService.saveReview(review)).willReturn(review);

    UpdateReviewRequest request = new UpdateReviewRequest("New comment");
    mockMvc
        .perform(
            patch(API_REVIEW_ID_URL, 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id", is(1)))
        .andExpect(jsonPath("$.comment", is("New comment")));
  }

  @Test
  void testDeleteReviewReturns204WhenExistent() throws Exception {
    Review review = review(1L, 2L, 3L, "Great article");
    given(reviewService.validateAndGetReview(1L)).willReturn(review);
    willDoNothing().given(reviewService).deleteReview(review);

    mockMvc
        .perform(delete(API_REVIEW_ID_URL, 1L))
        .andExpect(status().isNoContent())
        .andExpect(content().string(""));

    verify(reviewService).deleteReview(review);
  }

  @Test
  void testDeleteReviewReturns409WhenReferenced() throws Exception {
    Review review = review(1L, 2L, 3L, "Great article");
    given(reviewService.validateAndGetReview(1L)).willReturn(review);
    willThrow(new ReviewDeletionException(1L)).given(reviewService).deleteReview(any(Review.class));

    mockMvc.perform(delete(API_REVIEW_ID_URL, 1L)).andExpect(status().isConflict());
  }

  private Review review(Long id, Long researcherId, Long articleId, String comment) {
    Institute institute = new Institute();
    institute.setId(1L);
    Researcher researcher = new Researcher();
    researcher.setId(researcherId);
    researcher.setInstitute(institute);
    Article article = new Article();
    article.setId(articleId);
    Review review = Review.from(article, researcher, comment);
    review.setId(id);
    review.setCreatedAt(LocalDateTime.of(2026, 1, 2, 3, 4, 5));
    review.setUpdatedAt(LocalDateTime.of(2026, 1, 2, 3, 4, 5));
    return review;
  }
}
