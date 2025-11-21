package fr.gouv.lf.www.consult.legi.controller;

import static org.junit.Assert.assertEquals;
import fr.gouv.lf.www.consult.legi.controller.ArticleRevisionControllerImpl;
import fr.gouv.lf.www.consult.legi.dto.ChronolegiDTO;
import fr.gouv.lf.www.consult.legi.dto.NearestVersionDTO;
import fr.gouv.lf.www.consult.legi.dto.RevisionsArticleDTO;
import fr.gouv.lf.www.consult.legi.service.ConsultService;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templateresolver.StringTemplateResolver;

import java.text.ParseException;
import java.util.ArrayList;


/**
 * Classe de tests unitaires de la classe ArticleRevisionControllerImpl
 */
public class ArticleRevisionControllerImplTest {

    @InjectMocks
    private ArticleRevisionControllerImpl articleRevisionController;

    @Mock
    private HttpServletResponse response;

    @Mock
    private ConsultService consultService;

    private MockHttpServletRequest request = new MockHttpServletRequest();

    @Before
    public void before(){
        MockitoAnnotations.initMocks(this);
        response = Mockito.mock(HttpServletResponse.class);
    }

    @Test
    public void getArticleVersionTest() throws ParseException {

        // Injection du SpringTemplateEngine car le Mock provoque une NPE
        SpringTemplateEngine templateEngine = new SpringTemplateEngine();
        templateEngine.setTemplateResolver(new StringTemplateResolver());
        ReflectionTestUtils.setField(articleRevisionController, "templateEngine", templateEngine);

        // Alimentation des paramètres de la request
        request.addParameter("dateConsult", "2019-11-06");
        request.addParameter("articleCid", "JORFARTI0000XXXXXX");
        request.addParameter("articleId", "JORFARTI0000XXXXXX");
        request.addParameter("texteCid", "JORFTEXT0000XXXXX");
        request.addParameter("num", "1");
        request.addParameter("isInContext", "true");
        request.addParameter("showInModal", "false");

        RevisionsArticleDTO revisionsArticleDTO = new RevisionsArticleDTO();
        ChronolegiDTO chronolegiDTO = new ChronolegiDTO();
        chronolegiDTO.setRegroupement(new ArrayList<>());
        revisionsArticleDTO.setChronolegi(chronolegiDTO);
        Mockito.when(consultService.getRevisionsArticle(Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.any())).thenReturn(revisionsArticleDTO);

        NearestVersionDTO nearestVersionDTO = new NearestVersionDTO();
        nearestVersionDTO.setNature("ordonnance");
        nearestVersionDTO.setTextTitle("Titre du texte");
        Mockito.when(consultService.getNearestVersion(Mockito.anyString(), Mockito.any(), Mockito.any())).thenReturn(nearestVersionDTO);

        String result = articleRevisionController.getArticleRevision(request, response);
        assertEquals( "fragments/articleRevision", result);
    }
}
