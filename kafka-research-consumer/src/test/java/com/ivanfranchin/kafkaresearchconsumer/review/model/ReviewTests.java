package com.ivanfranchin.kafkaresearchconsumer.review.model;

import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.research.avro.ReviewMessage;
import org.junit.jupiter.api.Test;

class ReviewTests {

  @Test
  void testFromReturnsNullWhenMessageIsNull() {
    assertThat(Review.from(null)).isNull();
  }

  @Test
  void testFromMapsAllFields() {
    ReviewMessage message =
        new ReviewMessage(
            1L,
            2L,
            "Advantages of Kafka Streams",
            3L,
            "Ivan",
            "Franchin",
            4L,
            "MIT",
            "Great article",
            100L);

    Review review = Review.from(message);

    assertThat(review.getReviewId()).isEqualTo(1L);
    assertThat(review.getArticleId()).isEqualTo(2L);
    assertThat(review.getArticleTitle()).isEqualTo("Advantages of Kafka Streams");
    assertThat(review.getReviewerId()).isEqualTo(3L);
    assertThat(review.getReviewerFirstName()).isEqualTo("Ivan");
    assertThat(review.getReviewerLastName()).isEqualTo("Franchin");
    assertThat(review.getInstituteId()).isEqualTo(4L);
    assertThat(review.getInstituteName()).isEqualTo("MIT");
    assertThat(review.getComment()).isEqualTo("Great article");
    assertThat(review.getCreatedAt()).isEqualTo(100L);
  }

  @Test
  void testFromMapsNullCharSequenceFieldsToNull() {
    ReviewMessage message = new ReviewMessage(1L, 2L, null, 3L, null, null, 4L, null, null, 100L);

    Review review = Review.from(message);

    assertThat(review.getReviewId()).isEqualTo(1L);
    assertThat(review.getArticleId()).isEqualTo(2L);
    assertThat(review.getArticleTitle()).isNull();
    assertThat(review.getReviewerId()).isEqualTo(3L);
    assertThat(review.getReviewerFirstName()).isNull();
    assertThat(review.getReviewerLastName()).isNull();
    assertThat(review.getInstituteId()).isEqualTo(4L);
    assertThat(review.getInstituteName()).isNull();
    assertThat(review.getComment()).isNull();
    assertThat(review.getCreatedAt()).isEqualTo(100L);
  }
}
