package com.ivanfranchin.researchservice.article;

import static org.hamcrest.Matchers.hasSize;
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

import com.ivanfranchin.researchservice.article.dto.CreateArticleRequest;
import com.ivanfranchin.researchservice.article.dto.UpdateArticleRequest;
import com.ivanfranchin.researchservice.article.exception.ArticleDeletionException;
import com.ivanfranchin.researchservice.article.exception.ArticleNotFoundException;
import com.ivanfranchin.researchservice.article.model.Article;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

@WebMvcTest(ArticleController.class)
class ArticleControllerTests {

  private static final String API_ARTICLES_URL = "/api/articles";
  private static final String API_ARTICLE_ID_URL = "/api/articles/{id}";

  @Autowired private MockMvc mockMvc;
  @Autowired private JsonMapper jsonMapper;
  @MockitoBean private ArticleService articleService;

  @Test
  void testGetAllArticlesReturnsArticles() throws Exception {
    Article article = article(1L, "Kafka Streams");
    given(articleService.getAllArticles()).willReturn(List.of(article));

    mockMvc
        .perform(get(API_ARTICLES_URL))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$", hasSize(1)))
        .andExpect(jsonPath("$[0].id", is(1)))
        .andExpect(jsonPath("$[0].title", is("Kafka Streams")));
  }

  @Test
  void testGetArticleReturns404WhenNotFound() throws Exception {
    given(articleService.validateAndGetArticle(1L)).willThrow(new ArticleNotFoundException(1L));

    mockMvc.perform(get(API_ARTICLE_ID_URL, 1L)).andExpect(status().isNotFound());
  }

  @Test
  void testCreateArticleReturns201WithCreatedArticle() throws Exception {
    Article saved = article(1L, "Kafka Streams");
    given(articleService.saveArticle(any(Article.class))).willReturn(saved);

    CreateArticleRequest request = new CreateArticleRequest("Kafka Streams");
    mockMvc
        .perform(
            post(API_ARTICLES_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)))
        .andExpect(status().isCreated())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.id", is(1)))
        .andExpect(jsonPath("$.title", is("Kafka Streams")));

    verify(articleService).saveArticle(any(Article.class));
  }

  @Test
  void testCreateArticleReturns400WhenTitleIsBlank() throws Exception {
    CreateArticleRequest request = new CreateArticleRequest("");

    mockMvc
        .perform(
            post(API_ARTICLES_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest());

    verify(articleService, never()).saveArticle(any(Article.class));
  }

  @Test
  void testUpdateArticleReturns200WithUpdatedArticle() throws Exception {
    Article article = article(1L, "Old title");
    given(articleService.validateAndGetArticle(1L)).willReturn(article);
    given(articleService.saveArticle(article)).willReturn(article);

    UpdateArticleRequest request = new UpdateArticleRequest("New title");
    mockMvc
        .perform(
            patch(API_ARTICLE_ID_URL, 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id", is(1)))
        .andExpect(jsonPath("$.title", is("New title")));

    verify(articleService).saveArticle(article);
  }

  @Test
  void testDeleteArticleReturns204WhenExistent() throws Exception {
    Article article = article(1L, "Kafka Streams");
    given(articleService.validateAndGetArticle(1L)).willReturn(article);
    willDoNothing().given(articleService).deleteArticle(article);

    mockMvc
        .perform(delete(API_ARTICLE_ID_URL, 1L))
        .andExpect(status().isNoContent())
        .andExpect(content().string(""));

    verify(articleService).deleteArticle(article);
  }

  @Test
  void testDeleteArticleReturns409WhenReferenced() throws Exception {
    Article article = article(1L, "Kafka Streams");
    given(articleService.validateAndGetArticle(1L)).willReturn(article);
    willThrow(new ArticleDeletionException(1L))
        .given(articleService)
        .deleteArticle(any(Article.class));

    mockMvc.perform(delete(API_ARTICLE_ID_URL, 1L)).andExpect(status().isConflict());
  }

  private Article article(Long id, String title) {
    Article article = new Article();
    article.setId(id);
    article.setTitle(title);
    article.setCreatedAt(LocalDateTime.of(2026, 1, 2, 3, 4, 5));
    article.setUpdatedAt(LocalDateTime.of(2026, 1, 2, 3, 4, 5));
    return article;
  }
}
