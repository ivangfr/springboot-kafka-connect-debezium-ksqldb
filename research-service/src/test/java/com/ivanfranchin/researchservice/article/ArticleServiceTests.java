package com.ivanfranchin.researchservice.article;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.ivanfranchin.researchservice.article.exception.ArticleDeletionException;
import com.ivanfranchin.researchservice.article.exception.ArticleNotFoundException;
import com.ivanfranchin.researchservice.article.model.Article;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
@Import(ArticleService.class)
class ArticleServiceTests {

  @Autowired private ArticleService articleService;
  @MockitoBean private ArticleRepository articleRepository;

  @Test
  void testValidateAndGetArticleReturnsArticleWhenFound() {
    Article article = article(1L);
    given(articleRepository.findById(1L)).willReturn(Optional.of(article));

    assertThat(articleService.validateAndGetArticle(1L)).isSameAs(article);
  }

  @Test
  void testValidateAndGetArticleThrowsNotFoundWhenMissing() {
    given(articleRepository.findById(1L)).willReturn(Optional.empty());

    assertThatThrownBy(() -> articleService.validateAndGetArticle(1L))
        .isInstanceOf(ArticleNotFoundException.class)
        .hasMessageContaining("1");
  }

  @Test
  void testDeleteArticleDeletesAndFlushes() {
    Article article = article(1L);

    articleService.deleteArticle(article);

    verify(articleRepository).delete(article);
    verify(articleRepository).flush();
  }

  @Test
  void testDeleteArticleThrowsDeletionExceptionWhenRepositoryFails() {
    Article article = article(1L);
    willThrow(new DataIntegrityViolationException("constraint violation"))
        .given(articleRepository)
        .delete(article);

    assertThatThrownBy(() -> articleService.deleteArticle(article))
        .isInstanceOf(ArticleDeletionException.class)
        .hasMessageContaining("1");
    verify(articleRepository, never()).flush();
  }

  private Article article(Long id) {
    Article article = new Article();
    article.setId(id);
    article.setTitle("Kafka Streams");
    return article;
  }
}
