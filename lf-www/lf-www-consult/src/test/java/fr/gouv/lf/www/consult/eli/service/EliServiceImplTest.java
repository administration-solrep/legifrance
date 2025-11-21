package fr.gouv.lf.www.consult.eli.service;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;

import java.io.IOException;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.engine.api.model.response.consult.GetArticleResponse;
import fr.gouv.lf.www.consult.jorf.dto.JorfTextDTO;
import fr.gouv.lf.www.consult.legi.dto.TextDTO;
import fr.gouv.lf.www.consult.url.eli.controller.EliController;
import fr.gouv.lf.www.consult.url.eli.service.EliServiceImpl;

/**
 * Classe de tests pour le service {@link EliServiceImpl}.
 *
 * @author Sopra-Steria.
 *
 */
public class EliServiceImplTest {

  private static final String ID_ELI = "/eli/decret/2018/2/13/JUSC1732516D/jo/texte";
  private static final String CID_JO = "JORFTEXT000036600146";
  @Mock
  private EliController eliController;
  @InjectMocks
  @Resource
  private EliServiceImpl service;

  @Before
  public void setUp() throws Exception {
      MockitoAnnotations.initMocks(this);
    Mockito.when(this.eliController.getJoCidWithEliOrAlias(any(), any())).thenReturn(buildGenericJorfTextDTO());
    Mockito.when(this.eliController.getArticleWithIdEliOrAlias(any())).thenReturn(buildArticleResponse());
      assertNotNull(service);
  }

  @Test
  public void testRedirectWithJorfTextUrl() throws IOException {
    HttpServletRequest request = buildRequest("/jorf/id", "param1=value1&param");
    boolean result = this.service.redirect(request, buildGenericResponse());
    assertFalse(result);
  }

  @Test
  public void testRedirectWithArticleJoTextUrl() throws IOException {
    HttpServletRequest request = buildRequest("/article", "param1=value1&param");
    boolean result = this.service.redirect(request, buildGenericResponse());
    assertFalse(result);
  }

  private HttpServletRequest buildRequest(String requestURI, String queryString) {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.setServerName("localhost:8080");
    request.setRequestURI(requestURI);
    request.setQueryString(queryString);
    return request;
  }

  private HttpServletResponse buildGenericResponse() {
    return new MockHttpServletResponse();
  }

  private JorfTextDTO buildGenericJorfTextDTO() {
    TextDTO textDto = new TextDTO();
    textDto.setEli(ID_ELI);
    textDto.setCid(CID_JO);
    return new JorfTextDTO(textDto);
  }

  private GetArticleResponse buildArticleResponse() {
    GetArticleResponse articleResponse = new GetArticleResponse();
    Article article = new Article();
    article.setId("JORFARTI000036600896");
    articleResponse.setArticle(article);
    return articleResponse;
  }

}
