package com.ivanfranchin.kafkaresearchconsumer.review;

import com.ivanfranchin.kafkaresearchconsumer.review.model.Review;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.StreamSupport;

@RequiredArgsConstructor
@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;

    public List<Review> saveReviews(List<Review> reviews) {
        return StreamSupport.stream(reviewRepository.saveAll(reviews).spliterator(), false).toList();
    }
}
