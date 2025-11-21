package fr.gouv.lf.www.list.service;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import fr.gouv.lf.commons.impl.model.debat.Debat;
import fr.gouv.lf.commons.impl.model.questionsecrites.EsQuestionsEcritesParlementaires;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.list.DebatsParlementairesListResponse;
import fr.gouv.lf.engine.api.model.response.list.QuestionsEcritesParlementairesListResponse;
import fr.gouv.lf.www.form.SearchDebatsParlementairesForm;
import fr.gouv.lf.www.form.SearchQuestionsEcritesParlementairesForm;
import fr.gouv.lf.www.list.controller.debatsparlementaires.ListDebatsParlementairesUtils;
import fr.gouv.lf.www.list.dto.ListResultDTO;
import fr.gouv.lf.www.list.dto.ResultContainerDTO;
import fr.gouv.lf.www.list.dto.qe.ListQuestionsEcritesParlementairesDTO;
import fr.gouv.lf.www.list.repository.ListRepositoryImpl;
import fr.gouv.lf.www.list.utils.questionsecritesparlementaires.ListQuestionsEcritesParlementairesUtils;

/**
 * Classe de tests pour {@link ListService}.
 *
 * @author Sopra-Steria.
 *
 */
@RunWith(MockitoJUnitRunner.class)
public class ListServiceTest {

  private static final String FORM_DATE = "03/12/2019";
  private static final String FORM_SORT_VALUE = "DEBAT_PARLEMENTAIRE_ASC";
  private static final Integer FORM_PAGE_NUMBER = 1;
  private static final Integer FORM_PAGE_SIZE = 25;

  @Mock
  private ListRepositoryImpl repository;
  @InjectMocks
  private ListServiceImpl listService;

  @Before
  public void setUp() throws ParseException {
    when(this.repository.listDebatsParlementaires(any())).thenReturn(buildDebatResponse());
    when(this.repository.listQuestionsEcritesParlementaires(any())).thenReturn(buildQepResponse());
  }

  @Test
  public void testListDebatsParlementaires() {
    SearchDebatsParlementairesForm form = buildDebatForm();
    Map<String, String[]> facets = ListDebatsParlementairesUtils.generateFacets(form);
    assertEquals(FORM_DATE, form.getDateParution());
    assertEquals(FORM_SORT_VALUE, form.getSortValue());
    assertFalse("Options de tri non générées.", form.getSortOptions().isEmpty());
    assertEquals(FORM_PAGE_SIZE, form.getPageSize());
    assertEquals(FORM_PAGE_NUMBER, form.getPage());
    ResultContainerDTO resultContainerDTO = this.listService.listDebatsParlementaires(form, facets);
    assertNotNull("Le container généré est nul.", resultContainerDTO);
    for(ListResultDTO subDto : resultContainerDTO.getResults()) {
      assertTrue(StringUtils.isNotEmpty(subDto.getTitre()));
      assertEquals("112 Ko", subDto.getFileSize());
      assertEquals("SENAT_03122019.pdf", subDto.getFileName());
    }
    assertEquals(1, resultContainerDTO.getTotalResultNumber());
  }

  @Test
  public void testListQuestionsEcritesParlementaires() {
    SearchQuestionsEcritesParlementairesForm form = buildQepForm();
    Map<String, String[]> facets = ListQuestionsEcritesParlementairesUtils.generateFacets(form);
    assertEquals(FORM_DATE, form.getPeriodePublication());
    assertEquals(FORM_SORT_VALUE, form.getSortValue());
    assertFalse("Options de tri non générées.", form.getSortOptions().isEmpty());
    assertEquals(FORM_PAGE_SIZE, form.getPageSize());
    assertEquals(FORM_PAGE_NUMBER, form.getPage());
    ResultContainerDTO resultContainerDTO = this.listService.listQuestionsEcritesParlementaires(form, facets);
    assertNotNull("Le container généré est nul.", resultContainerDTO);
    for(ListResultDTO subDto : resultContainerDTO.getResults()) {
      ListQuestionsEcritesParlementairesDTO lqepDTO = (ListQuestionsEcritesParlementairesDTO) subDto;
      assertNotNull("Le type de parlement est nul.", lqepDTO.getTypeParlement());
    }

  }

  private DebatsParlementairesListResponse buildDebatResponse() {
    DebatsParlementairesListResponse response = new DebatsParlementairesListResponse();
    List<Debat> results = new ArrayList<>();

    Debat debat = new Debat();
    debat.setOrigine("Sénat");
    debat.setDateSeance(new Date());
    debat.setDisplaySize("112 Ko");
    debat.setAttachmentUrl("SENAT_03122019.pdf");
    debat.setTypeAssemblee("SN");
    debat.setPathToFile("/debat/senat");
    results.add(debat);

    Facet facet = new Facet();
    Map<String, Integer> mapCount = new HashMap<>();
    mapCount.put("SN", 1);
    facet.setValues(mapCount);

    response.setTypePublicationFacet(facet);
    response.setResults(results);
    response.setTotalResultNumber(results.size());

    return response;
  }

  private QuestionsEcritesParlementairesListResponse buildQepResponse() throws ParseException {
    QuestionsEcritesParlementairesListResponse response = new QuestionsEcritesParlementairesListResponse();
    List<EsQuestionsEcritesParlementaires> results = new ArrayList<>();
    EsQuestionsEcritesParlementaires esQep = new EsQuestionsEcritesParlementaires();
    esQep.setEmetteur("SENAT");
    esQep.setDateParution(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ").parse("2018-06-07T00:00:00.000+0000"));
    esQep.setId("REDIF_20180028");
    esQep.setRefInjection("REDIF_20180028");
    esQep.setIdTechInjection("REDIF_20180028");
    esQep.setNumeroParution("20180028");
    results.add(esQep);
    Facet facet = new Facet();
    Map<String, Integer> mapCount = new HashMap<>();
    mapCount.put("SENAT", 1);
    facet.setValues(mapCount);
    response.setTypesParlement(facet);
    response.setResults(results);
    response.setTotalResultNumber(results.size());
    return response;
  }

  private SearchDebatsParlementairesForm buildDebatForm() {
    SearchDebatsParlementairesForm form = new SearchDebatsParlementairesForm();
    form.setDateParution(FORM_DATE);
    form.setSortValue(FORM_SORT_VALUE);
    form.setPage(FORM_PAGE_NUMBER);
    form.setPageSize(FORM_PAGE_SIZE);
    form.setSortOptions(ListDebatsParlementairesUtils.generateSortOptions());
    return form;
  }

  private SearchQuestionsEcritesParlementairesForm buildQepForm() {
    SearchQuestionsEcritesParlementairesForm form = new SearchQuestionsEcritesParlementairesForm();
    form.setPeriodePublication(FORM_DATE);
    form.setSortValue(FORM_SORT_VALUE);
    form.setPage(FORM_PAGE_NUMBER);
    form.setPageSize(FORM_PAGE_SIZE);
    form.setSortOptions(ListQuestionsEcritesParlementairesUtils.generateSortOptions());
    return form;
  }
}
