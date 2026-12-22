package com.ivanfranchin.researchservice.researcher;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.ivanfranchin.researchservice.institute.InstituteService;
import com.ivanfranchin.researchservice.institute.model.Institute;
import com.ivanfranchin.researchservice.researcher.dto.CreateResearcherRequest;
import com.ivanfranchin.researchservice.researcher.dto.UpdateResearcherRequest;
import com.ivanfranchin.researchservice.researcher.exception.ResearcherDeletionException;
import com.ivanfranchin.researchservice.researcher.exception.ResearcherNotFoundException;
import com.ivanfranchin.researchservice.researcher.model.Researcher;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
@Import(ResearcherService.class)
class ResearcherServiceTests {

  @Autowired private ResearcherService researcherService;
  @MockitoBean private ResearcherRepository researcherRepository;
  @MockitoBean private InstituteService instituteService;

  @Test
  void testCreateResearcherMapsRequestWithValidatedInstitute() {
    Institute institute = institute(1L, "MIT");
    given(instituteService.validateAndGetInstitute(1L)).willReturn(institute);

    Researcher researcher =
        researcherService.createResearcher(new CreateResearcherRequest("Ivan", "Franchin", 1L));

    assertThat(researcher.getFirstName()).isEqualTo("Ivan");
    assertThat(researcher.getLastName()).isEqualTo("Franchin");
    assertThat(researcher.getInstitute()).isSameAs(institute);
  }

  @Test
  void testUpdateResearcherKeepsInstituteWhenInstituteIdIsNull() {
    Institute currentInstitute = institute(1L, "MIT");
    Researcher researcher = researcher(1L, "Ivan", "Franchin", currentInstitute);

    researcherService.updateResearcher(
        new UpdateResearcherRequest("Ivan2", null, null), researcher);

    assertThat(researcher.getFirstName()).isEqualTo("Ivan2");
    assertThat(researcher.getLastName()).isEqualTo("Franchin");
    assertThat(researcher.getInstitute()).isSameAs(currentInstitute);
    verifyNoInteractions(instituteService);
  }

  @Test
  void testUpdateResearcherChangesInstituteWhenInstituteIdIsProvided() {
    Institute newInstitute = institute(2L, "UCSF");
    Researcher researcher = researcher(1L, "Ivan", "Franchin", institute(1L, "MIT"));
    given(instituteService.validateAndGetInstitute(2L)).willReturn(newInstitute);

    researcherService.updateResearcher(
        new UpdateResearcherRequest(null, "Franchin2", 2L), researcher);

    assertThat(researcher.getFirstName()).isEqualTo("Ivan");
    assertThat(researcher.getLastName()).isEqualTo("Franchin2");
    assertThat(researcher.getInstitute()).isSameAs(newInstitute);
  }

  @Test
  void testValidateAndGetResearcherThrowsNotFoundWhenMissing() {
    given(researcherRepository.findById(1L)).willReturn(Optional.empty());

    assertThatThrownBy(() -> researcherService.validateAndGetResearcher(1L))
        .isInstanceOf(ResearcherNotFoundException.class)
        .hasMessageContaining("1");
  }

  @Test
  void testDeleteResearcherDeletesAndFlushes() {
    Researcher researcher = researcher(1L, "Ivan", "Franchin", institute(1L, "MIT"));

    researcherService.deleteResearcher(researcher);

    verify(researcherRepository).delete(researcher);
    verify(researcherRepository).flush();
  }

  @Test
  void testDeleteResearcherThrowsDeletionExceptionWhenRepositoryFails() {
    Researcher researcher = researcher(1L, "Ivan", "Franchin", institute(1L, "MIT"));
    willThrow(new DataIntegrityViolationException("constraint violation"))
        .given(researcherRepository)
        .delete(researcher);

    assertThatThrownBy(() -> researcherService.deleteResearcher(researcher))
        .isInstanceOf(ResearcherDeletionException.class)
        .hasMessageContaining("1");
    verify(researcherRepository, never()).flush();
  }

  private Researcher researcher(Long id, String firstName, String lastName, Institute institute) {
    Researcher researcher = new Researcher();
    researcher.setId(id);
    researcher.setFirstName(firstName);
    researcher.setLastName(lastName);
    researcher.setInstitute(institute);
    return researcher;
  }

  private Institute institute(Long id, String name) {
    Institute institute = new Institute();
    institute.setId(id);
    institute.setName(name);
    return institute;
  }
}
