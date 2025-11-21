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
import fr.gouv.lf.www.consult.kali.dto.KaliContDTO;
import fr.gouv.lf.www.consult.kali.service.KaliConsultService;
import fr.gouv.lf.www.consult.summary.service.impl.BuildSummaryServiceKaliTextDTOImpl;

@RunWith(MockitoJUnitRunner.class)
public class BuildSummaryServiceKaliTextDTOImplTest {

  private static final String CONTAINER_ID = "KALICONT000005635520";
  private static final String FRAGMENT_SOMMAIRE_KALI_TEXT = "fragments/sommaireKaliText";

  @InjectMocks
  BuildSummaryServiceKaliTextDTOImpl summaryKaliTextService = new BuildSummaryServiceKaliTextDTOImpl();
  @Mock
  private ITemplateEngine templateEngine;
  @Mock
  KaliConsultService kaliConsultService;

  @Before
  public void setUp() {
    MockitoAnnotations.initMocks(this);
    Mockito.when(this.kaliConsultService.displayConteneur(any())).thenReturn(buildKaliContDTOResponse());
    Mockito.when(this.templateEngine.process(eq(FRAGMENT_SOMMAIRE_KALI_TEXT), any())).thenReturn("Exemple de contenu text KALI");
  }

  @Test
  public void testBuildSummary() {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addParameter("idConteneur", CONTAINER_ID);
    request.addParameter("isAbrogated", "false");
    JSONResult jsonResult = this.summaryKaliTextService.buildSummary(request, null);
    assertNotNull("Le JSONResult généré est nul.", jsonResult);
    assertTrue("Le JSONResult ne comporte pas de titre.", StringUtils.isNotEmpty(jsonResult.getTitle()));
    assertTrue("Le JSONResult ne comporte pas de contenu généré", StringUtils.isNotEmpty(jsonResult.getContent()));
  }

  private KaliContDTO buildKaliContDTOResponse() {
    KaliContDTO kaliContDTO = new KaliContDTO();
    kaliContDTO.setId(CONTAINER_ID);
    kaliContDTO.setTitre("Décret n° 2020-185 du 28 février 2020 modifiant le décret n° 2016-672 du 25 mai 2016 relatif au diplôme national de master");
    return kaliContDTO;
  }


}
