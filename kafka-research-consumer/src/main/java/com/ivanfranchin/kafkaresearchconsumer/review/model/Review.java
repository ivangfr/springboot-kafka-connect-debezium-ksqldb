package com.ivanfranchin.kafkaresearchconsumer.review.model;

import com.ivanfranchin.research.avro.ReviewMessage;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;

import java.util.Objects;

@Data
@Document(indexName = "reviews", createIndex = false)
public class Review {

    @Id
    private Long reviewId;
    private Long articleId;
    private String articleTitle;
    private Long reviewerId;
    private String reviewerFirstName;
    private String reviewerLastName;
    private Long instituteId;
    private String instituteName;
    private String comment;
    private Long createdAt;

    public static Review from(ReviewMessage reviewMessage) {
        if (reviewMessage == null) {
            return null;
        }
        Review review = new Review();
        review.setReviewId(reviewMessage.getREVIEWID());
        review.setArticleId(reviewMessage.getARTICLEID());
        review.setArticleTitle(Objects.toString(reviewMessage.getARTICLETITLE(), null));
        review.setReviewerId(reviewMessage.getREVIEWERID());
        review.setReviewerFirstName(Objects.toString(reviewMessage.getREVIEWERFIRSTNAME(), null));
        review.setReviewerLastName(Objects.toString(reviewMessage.getREVIEWERLASTNAME(), null));
        review.setInstituteId(reviewMessage.getINSTITUTEID());
        review.setInstituteName(Objects.toString(reviewMessage.getINSTITUTENAME(), null));
        review.setComment(Objects.toString(reviewMessage.getCOMMENT(), null));
        review.setCreatedAt(reviewMessage.getCREATEDAT());
        return review;
    }
}
