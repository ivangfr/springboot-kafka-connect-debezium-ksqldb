package com.ivanfranchin.researchservice.researcher;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willAnswer;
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

import com.ivanfranchin.researchservice.institute.model.Institute;
import com.ivanfranchin.researchservice.researcher.dto.CreateResearcherRequest;
import com.ivanfranchin.researchservice.researcher.dto.UpdateResearcherRequest;
import com.ivanfranchin.researchservice.researcher.exception.ResearcherDeletionException;
import com.ivanfranchin.researchservice.researcher.exception.ResearcherNotFoundException;
import com.ivanfranchin.researchservice.researcher.model.Researcher;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

@WebMvcTest(ResearcherController.class)
class ResearcherControllerTests {

  private static final String API_RESEARCHERS_URL = "/api/researchers";
  private static final String API_RESEARCHER_ID_URL = "/api/researchers/{id}";

  @Autowired private MockMvc mockMvc;
  @Autowired private JsonMapper jsonMapper;
  @MockitoBean private ResearcherService researcherService;

  @Test
  void testGetAllResearchersReturnsResearchers() throws Exception {
    Researcher researcher = researcher(1L, "Ivan", "Franchin", institute(1L, "MIT"));
    given(researcherService.getAllResearchers()).willReturn(List.of(researcher));

    mockMvc
        .perform(get(API_RESEARCHERS_URL))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$", hasSize(1)))
        .andExpect(jsonPath("$[0].id", is(1)))
        .andExpect(jsonPath("$[0].firstName", is("Ivan")))
        .andExpect(jsonPath("$[0].lastName", is("Franchin")))
        .andExpect(jsonPath("$[0].instituteId", is(1)));
  }

  @Test
  void testGetResearcherReturns404WhenNotFound() throws Exception {
    given(researcherService.validateAndGetResearcher(1L))
        .willThrow(new ResearcherNotFoundException(1L));

    mockMvc.perform(get(API_RESEARCHER_ID_URL, 1L)).andExpect(status().isNotFound());
  }

  @Test
  void testCreateResearcherReturns201WithCreatedResearcher() throws Exception {
    Researcher created = researcher(1L, "Ivan", "Franchin", institute(1L, "MIT"));
    given(researcherService.createResearcher(any(CreateResearcherRequest.class)))
        .willReturn(created);
    given(researcherService.saveResearcher(created)).willReturn(created);

    CreateResearcherRequest request = new CreateResearcherRequest("Ivan", "Franchin", 1L);
    mockMvc
        .perform(
            post(API_RESEARCHERS_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)))
        .andExpect(status().isCreated())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.id", is(1)))
        .andExpect(jsonPath("$.firstName", is("Ivan")))
        .andExpect(jsonPath("$.lastName", is("Franchin")))
        .andExpect(jsonPath("$.instituteId", is(1)));

    verify(researcherService).saveResearcher(created);
  }

  @Test
  void testCreateResearcherReturns400WhenRequestIsInvalid() throws Exception {
    CreateResearcherRequest request = new CreateResearcherRequest("", "Franchin", 0L);

    mockMvc
        .perform(
            post(API_RESEARCHERS_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest());

    verify(researcherService, never()).saveResearcher(any(Researcher.class));
  }

  @Test
  void testUpdateResearcherReturns200WithUpdatedResearcher() throws Exception {
    Researcher researcher = researcher(1L, "Ivan", "Franchin", institute(1L, "MIT"));
    Institute newInstitute = institute(2L, "UCSF");
    given(researcherService.validateAndGetResearcher(1L)).willReturn(researcher);
    willAnswer(
            invocation -> {
              UpdateResearcherRequest request = invocation.getArgument(0);
              Researcher target = invocation.getArgument(1);
              target.setFirstName(request.firstName());
              target.setInstitute(newInstitute);
              return null;
            })
        .given(researcherService)
        .updateResearcher(any(UpdateResearcherRequest.class), any(Researcher.class));
    given(researcherService.saveResearcher(researcher)).willReturn(researcher);

    UpdateResearcherRequest request = new UpdateResearcherRequest("Ivan2", null, 2L);
    mockMvc
        .perform(
            patch(API_RESEARCHER_ID_URL, 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id", is(1)))
        .andExpect(jsonPath("$.firstName", is("Ivan2")))
        .andExpect(jsonPath("$.instituteId", is(2)));
  }

  @Test
  void testDeleteResearcherReturns204WhenExistent() throws Exception {
    Researcher researcher = researcher(1L, "Ivan", "Franchin", institute(1L, "MIT"));
    given(researcherService.validateAndGetResearcher(1L)).willReturn(researcher);
    willDoNothing().given(researcherService).deleteResearcher(researcher);

    mockMvc
        .perform(delete(API_RESEARCHER_ID_URL, 1L))
        .andExpect(status().isNoContent())
        .andExpect(content().string(""));

    verify(researcherService).deleteResearcher(researcher);
  }

  @Test
  void testDeleteResearcherReturns409WhenReferenced() throws Exception {
    Researcher researcher = researcher(1L, "Ivan", "Franchin", institute(1L, "MIT"));
    given(researcherService.validateAndGetResearcher(1L)).willReturn(researcher);
    willThrow(new ResearcherDeletionException(1L))
        .given(researcherService)
        .deleteResearcher(any(Researcher.class));

    mockMvc.perform(delete(API_RESEARCHER_ID_URL, 1L)).andExpect(status().isConflict());
  }

  private Researcher researcher(Long id, String firstName, String lastName, Institute institute) {
    Researcher researcher = new Researcher();
    researcher.setId(id);
    researcher.setFirstName(firstName);
    researcher.setLastName(lastName);
    researcher.setInstitute(institute);
    researcher.setCreatedAt(LocalDateTime.of(2026, 1, 2, 3, 4, 5));
    researcher.setUpdatedAt(LocalDateTime.of(2026, 1, 2, 3, 4, 5));
    return researcher;
  }

  private Institute institute(Long id, String name) {
    Institute institute = new Institute();
    institute.setId(id);
    institute.setName(name);
    return institute;
  }
}
