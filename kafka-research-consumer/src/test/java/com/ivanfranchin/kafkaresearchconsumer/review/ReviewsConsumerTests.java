package com.ivanfranchin.kafkaresearchconsumer.review;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ivanfranchin.kafkaresearchconsumer.review.model.Review;
import com.ivanfranchin.research.avro.ReviewMessage;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
@Import(ReviewsConsumer.class)
class ReviewsConsumerTests {

  @Autowired private ReviewsConsumer reviewsConsumer;
  @MockitoBean private ReviewService reviewService;
  @MockitoBean private Acknowledgment acknowledgment;

  @Test
  void testListenFiltersNullPayloadsSavesReviewsAndAcknowledges() {
    ReviewMessage firstMessage = reviewMessage(1L, "First review");
    ReviewMessage secondMessage = reviewMessage(2L, "Second review");
    Message<ReviewMessage> nullPayloadMessage = mock(Message.class);
    when(nullPayloadMessage.getPayload()).thenReturn(null);
    List<Message<ReviewMessage>> messages =
        List.of(message(firstMessage, 0, 10L), nullPayloadMessage, message(secondMessage, 1, 20L));
    given(reviewService.saveReviews(argThat(reviews -> reviews.size() == 2)))
        .willReturn(List.of(Review.from(firstMessage), Review.from(secondMessage)));

    reviewsConsumer.listen(messages, acknowledgment);

    verify(reviewService)
        .saveReviews(
            argThat(
                reviews ->
                    reviews.get(0).getReviewId().equals(1L)
                        && reviews.get(0).getComment().equals("First review")
                        && reviews.get(1).getReviewId().equals(2L)
                        && reviews.get(1).getComment().equals("Second review")));
    var inOrder = inOrder(reviewService, acknowledgment);
    inOrder.verify(reviewService).saveReviews(argThat(reviews -> reviews.size() == 2));
    inOrder.verify(acknowledgment).acknowledge();
  }

  @Test
  void testListenAcknowledgesWhenAllPayloadsAreNull() {
    Message<ReviewMessage> nullPayloadMessage = mock(Message.class);
    when(nullPayloadMessage.getPayload()).thenReturn(null);
    given(reviewService.saveReviews(List.of())).willReturn(List.of());

    reviewsConsumer.listen(List.of(nullPayloadMessage), acknowledgment);

    verify(reviewService).saveReviews(List.of());
    verify(acknowledgment).acknowledge();
  }

  private Message<ReviewMessage> message(ReviewMessage payload, int partition, long offset) {
    return MessageBuilder.withPayload(payload)
        .setHeader(KafkaHeaders.RECEIVED_PARTITION, partition)
        .setHeader(KafkaHeaders.OFFSET, offset)
        .build();
  }

  private ReviewMessage reviewMessage(Long reviewId, String comment) {
    return new ReviewMessage(
        reviewId, 2L, "Article title", 3L, "Ivan", "Franchin", 4L, "MIT", comment, 100L);
  }
}
