package com.ivanfranchin.kafkaresearchconsumer.review;

import com.ivanfranchin.kafkaresearchconsumer.review.model.Review;
import java.util.List;
import java.util.stream.StreamSupport;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class ReviewService {

  private final ReviewRepository reviewRepository;

  public List<Review> saveReviews(List<Review> reviews) {
    return StreamSupport.stream(reviewRepository.saveAll(reviews).spliterator(), false).toList();
  }
}
