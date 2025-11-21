package fr.gouv.lf.www.consult.summary.service;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import org.apache.commons.lang3.StringUtils;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.mock.web.MockHttpServletRequest;
import org.thymeleaf.ITemplateEngine;

import fr.gouv.lf.www.consult.commons.dto.JSONResult;
import fr.gouv.lf.www.consult.legi.dto.TextDTO;
import fr.gouv.lf.www.consult.legi.service.ConsultService;
import fr.gouv.lf.www.consult.summary.service.impl.BuildSummaryServiceTextDTOImpl;

/**
 * Classe de tests pour {@link BuildSummaryServiceTextDTOImpl}.
 *
 * @author Sopra-Steria.
 */

@RunWith(MockitoJUnitRunner.class)
public class BuildSummaryServiceTextDTOImplTest {

  private static final String TEXT_ID = "JORFTEXT000039416201";
  private static final String FRAGMENT_SOMMAIRE_LODA = "fragments/sommaireLoda";
  private static final String FRAGMENT_SOMMAIRE_CODE = "fragments/sommaireCode";

  @InjectMocks
  BuildSummaryServiceTextDTOImpl summaryTextService = new BuildSummaryServiceTextDTOImpl();
  @Mock
  private ITemplateEngine templateEngine;
  @Mock
  ConsultService consultService;

  @Before
  public void setUp() {
    MockitoAnnotations.initMocks(this);
    Mockito.when(this.consultService.displayCode(any())).thenReturn(buildTextDTOResponse());
    Mockito.when(this.consultService.displayLawDecree(any())).thenReturn(buildTextDTOResponse());
    Mockito.when(this.templateEngine.process(eq(FRAGMENT_SOMMAIRE_LODA), any())).thenReturn("Exemple de contenu de LODA");
    Mockito.when(this.templateEngine.process(eq(FRAGMENT_SOMMAIRE_CODE), any())).thenReturn("Exemple de contenu de CODE");
  }

  @Test
  public void testBuildSummaryCode() {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addParameter("textId", "LEGITEXT000006070299");
    request.addParameter("summaryFund", "SECTION_CODE");
    request.addParameter("searchedString", StringUtils.EMPTY);
    JSONResult jsonResult = this.summaryTextService.buildSummary(request, null);
    assertNotNull("Le JSONResult généré est nul.", jsonResult);
    assertTrue("Le JSONResult ne comporte pas de titre.", StringUtils.isNotEmpty(jsonResult.getTitle()));
    assertTrue("Le JSONResult ne comporte pas de contenu généré", StringUtils.isNotEmpty(jsonResult.getContent()));
  }

  @Test
  public void testBuildSummaryLoda() {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addParameter("summaryFund", "LODA_TEXT");
    request.addParameter("textId", "JORFTEXT000039416201");
    request.addParameter("dateCode", "2020-06-15");
    request.addParameter("searchedString", StringUtils.EMPTY);
    JSONResult jsonResult = this.summaryTextService.buildSummary(request, null);
    assertNotNull("Le JSONResult généré est nul.", jsonResult);
    assertTrue("Le JSONResult ne comporte pas de titre.", StringUtils.isNotEmpty(jsonResult.getTitle()));
    assertTrue("Le JSONResult ne comporte pas de contenu généré", StringUtils.isNotEmpty(jsonResult.getContent()));
  }

  private TextDTO buildTextDTOResponse() {
    TextDTO textDTO = new TextDTO();
    textDTO.setId(TEXT_ID);
    textDTO.setTitle(
        "Décret n° 2019-1219 du 21 novembre 2019 établissant les limites extérieures de la mer territoriale et de la zone économique exclusive au large de la Guyane");
    return textDTO;
  }

}
