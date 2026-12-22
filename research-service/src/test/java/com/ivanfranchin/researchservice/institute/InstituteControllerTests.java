package com.ivanfranchin.researchservice.institute;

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

import com.ivanfranchin.researchservice.institute.dto.CreateInstituteRequest;
import com.ivanfranchin.researchservice.institute.dto.UpdateInstituteRequest;
import com.ivanfranchin.researchservice.institute.exception.InstituteDeletionException;
import com.ivanfranchin.researchservice.institute.exception.InstituteNotFoundException;
import com.ivanfranchin.researchservice.institute.model.Institute;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

@WebMvcTest(InstituteController.class)
class InstituteControllerTests {

  private static final String API_INSTITUTES_URL = "/api/institutes";
  private static final String API_INSTITUTE_ID_URL = "/api/institutes/{id}";

  @Autowired private MockMvc mockMvc;
  @Autowired private JsonMapper jsonMapper;
  @MockitoBean private InstituteService instituteService;

  @Test
  void testGetAllInstitutesReturnsInstitutes() throws Exception {
    Institute institute = institute(1L, "MIT");
    given(instituteService.getAllInstitutes()).willReturn(List.of(institute));

    mockMvc
        .perform(get(API_INSTITUTES_URL))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$", hasSize(1)))
        .andExpect(jsonPath("$[0].id", is(1)))
        .andExpect(jsonPath("$[0].name", is("MIT")));
  }

  @Test
  void testGetInstituteReturns404WhenNotFound() throws Exception {
    given(instituteService.validateAndGetInstitute(1L))
        .willThrow(new InstituteNotFoundException(1L));

    mockMvc.perform(get(API_INSTITUTE_ID_URL, 1L)).andExpect(status().isNotFound());
  }

  @Test
  void testCreateInstituteReturns201WithCreatedInstitute() throws Exception {
    Institute saved = institute(1L, "MIT");
    given(instituteService.saveInstitute(any(Institute.class))).willReturn(saved);

    CreateInstituteRequest request = new CreateInstituteRequest("MIT");
    mockMvc
        .perform(
            post(API_INSTITUTES_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)))
        .andExpect(status().isCreated())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.id", is(1)))
        .andExpect(jsonPath("$.name", is("MIT")));

    verify(instituteService).saveInstitute(any(Institute.class));
  }

  @Test
  void testCreateInstituteReturns400WhenNameIsBlank() throws Exception {
    CreateInstituteRequest request = new CreateInstituteRequest("");

    mockMvc
        .perform(
            post(API_INSTITUTES_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest());

    verify(instituteService, never()).saveInstitute(any(Institute.class));
  }

  @Test
  void testUpdateInstituteReturns200WithUpdatedInstitute() throws Exception {
    Institute institute = institute(1L, "MIT");
    given(instituteService.validateAndGetInstitute(1L)).willReturn(institute);
    given(instituteService.saveInstitute(institute)).willReturn(institute);

    UpdateInstituteRequest request = new UpdateInstituteRequest("UCSF");
    mockMvc
        .perform(
            patch(API_INSTITUTE_ID_URL, 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id", is(1)))
        .andExpect(jsonPath("$.name", is("UCSF")));
  }

  @Test
  void testDeleteInstituteReturns204WhenExistent() throws Exception {
    Institute institute = institute(1L, "MIT");
    given(instituteService.validateAndGetInstitute(1L)).willReturn(institute);
    willDoNothing().given(instituteService).deleteInstitute(institute);

    mockMvc
        .perform(delete(API_INSTITUTE_ID_URL, 1L))
        .andExpect(status().isNoContent())
        .andExpect(content().string(""));

    verify(instituteService).deleteInstitute(institute);
  }

  @Test
  void testDeleteInstituteReturns409WhenReferenced() throws Exception {
    Institute institute = institute(1L, "MIT");
    given(instituteService.validateAndGetInstitute(1L)).willReturn(institute);
    willThrow(new InstituteDeletionException(1L))
        .given(instituteService)
        .deleteInstitute(any(Institute.class));

    mockMvc.perform(delete(API_INSTITUTE_ID_URL, 1L)).andExpect(status().isConflict());
  }

  private Institute institute(Long id, String name) {
    Institute institute = new Institute();
    institute.setId(id);
    institute.setName(name);
    institute.setCreatedAt(LocalDateTime.of(2026, 1, 2, 3, 4, 5));
    institute.setUpdatedAt(LocalDateTime.of(2026, 1, 2, 3, 4, 5));
    return institute;
  }
}
