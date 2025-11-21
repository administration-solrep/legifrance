package fr.gouv.lf.www.consult.summary.service;

import fr.gouv.lf.commons.core.enums.SummaryFund;
import fr.gouv.lf.www.consult.commons.dto.JSONResult;
import fr.gouv.lf.www.consult.jorf.dto.JorfTextDTO;
import fr.gouv.lf.www.consult.jorf.service.JorfConsultService;
import fr.gouv.lf.www.consult.legi.dto.TextDTO;
import fr.gouv.lf.www.consult.summary.service.impl.BuildSummaryServiceJorfTextDTOImpl;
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

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

@RunWith(MockitoJUnitRunner.class)
public class BuildSummaryServiceJorfTextDTOImplTest {

  private static final String TEXT_CID = "JORFTEXT000041663812";
  private static final String FRAGMENT_SOMMAIRE_JORF_TEXT = "fragments/sommaireJorfText";

  @InjectMocks
  BuildSummaryServiceJorfTextDTOImpl summaryJorfTextService = new BuildSummaryServiceJorfTextDTOImpl();
  @Mock
  private ITemplateEngine templateEngine;

  @Mock
  JorfConsultService jorfConsultService;

  @Before
  public void setUp() {
    MockitoAnnotations.initMocks(this);
    Mockito.when(this.jorfConsultService.displayJorfText(TEXT_CID)).thenReturn(buildJorfTextDTOResponse());
    Mockito.when(this.templateEngine.process(eq(FRAGMENT_SOMMAIRE_JORF_TEXT), any())).thenReturn("Exemple de contenu");
  }

  @Test
  public void testBuildSummary() {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addParameter("textCid", TEXT_CID);
    request.addParameter("searchedString", StringUtils.EMPTY);
    request.addParameter("summaryFund", SummaryFund.JORF_TEXT.name());

    JSONResult jsonResult = this.summaryJorfTextService.buildSummary(request, null);
    assertNotNull("Le JSONResult généré est nul.", jsonResult);
    assertTrue("Le JSONResult ne comporte pas de titre.", StringUtils.isNotEmpty(jsonResult.getTitle()));
    assertTrue("Le JSONResult ne comporte pas de contenu généré", StringUtils.isNotEmpty(jsonResult.getContent()));
  }

  private JorfTextDTO buildJorfTextDTOResponse() {
    TextDTO textDTO = new TextDTO();
    textDTO.setId(TEXT_CID);
    textDTO.setCid(TEXT_CID);
    textDTO.setTitle("Décret n° 2020-185 du 28 février 2020 modifiant le décret n° 2016-672 du 25 mai 2016 relatif au diplôme national de master");
    return new JorfTextDTO(textDTO);
  }


}
