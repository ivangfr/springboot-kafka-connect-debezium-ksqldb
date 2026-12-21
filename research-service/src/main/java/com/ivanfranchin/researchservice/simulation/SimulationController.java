package com.ivanfranchin.researchservice.simulation;

import com.ivanfranchin.researchservice.article.ArticleService;
import com.ivanfranchin.researchservice.article.model.Article;
import com.ivanfranchin.researchservice.researcher.ResearcherService;
import com.ivanfranchin.researchservice.researcher.model.Researcher;
import com.ivanfranchin.researchservice.review.ReviewService;
import com.ivanfranchin.researchservice.review.model.Review;
import com.ivanfranchin.researchservice.simulation.dto.RandomReviewsRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/simulation")
public class SimulationController {

    @Value("${simulation.reviews.total}")
    private int defaultTotal;

    @Value("${simulation.reviews.sleep}")
    private int defaultSleep;

    private final ArticleService articleService;
    private final ResearcherService researcherService;
    private final ReviewService reviewService;
    private final Random random = new SecureRandom();

    @PostMapping("/reviews")
    public List<Long> createRandomReviews(@Valid @RequestBody RandomReviewsRequest randomReviewsRequest) {
        int total = randomReviewsRequest.total() == null ? defaultTotal : randomReviewsRequest.total();
        int sleep = randomReviewsRequest.sleep() == null ? defaultSleep : randomReviewsRequest.sleep();

        log.info("## Running review simulation - total: {}, sleep: {}", total, sleep);

        List<Long> reviewIds = new ArrayList<>();
        List<Article> articles = articleService.getAllArticles();
        List<Researcher> researchers = researcherService.getAllResearchers();
        if (articles.isEmpty() || researchers.isEmpty()) {
            log.warn("## Review simulation skipped - articles: {}, researchers: {}", articles.size(), researchers.size());
            return List.of();
        }

        for (int i = 0; i < total; i++) {
            Article article = articles.get(random.nextInt(articles.size()));
            Researcher researcher = researchers.get(random.nextInt(researchers.size()));

            Review review = reviewService.saveReview(Review.from(article, researcher, generateComment()));
            log.info("Review created: {}", review);

            reviewIds.add(review.getId());

            try {
                TimeUnit.MILLISECONDS.sleep(sleep);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("## Review simulation interrupted");
                return reviewIds;
            }
        }

        log.info("## Review simulation finished successfully!");

        return reviewIds;
    }

    private String generateComment() {
        return String.format("Ln %s: %s", random.nextInt(150) + 1, COMMENTS.get(random.nextInt(COMMENTS.size())));
    }

    private static final List<String> COMMENTS = List.of(
            "Excellent!", "Very good!", "I didn't like it.", "You should improve it.", "A coma is missing here.",
            "There are many typos!", "There are a lot of mistakes", "I didn't like the Verdana font",
            "What do you mean here?", "Can you rephrase it?", "Why are you using passive?", "'there is' not 'there are'");
}
