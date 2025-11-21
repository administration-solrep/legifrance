package fr.gouv.lf.www.consult.eli.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.text.ParseException;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.ModelAndView;

import fr.gouv.lf.engine.api.model.response.consult.GetArticleResponse;
import fr.gouv.lf.www.consult.eli.AbstractEliTest;
import fr.gouv.lf.www.consult.jorf.dto.JorfTextDTO;
import fr.gouv.lf.www.consult.jorf.service.JorfConsultService;
import fr.gouv.lf.www.consult.legi.service.ConsultService;
import fr.gouv.lf.www.consult.url.eli.controller.EliControllerImpl;

/**
 * Classe de tests pour {@link EliControllerImpl}.
 *
 * @author Sopra-Steria.
 *
 */
public class EliControllerImplTest extends AbstractEliTest {

  private final static String ID_ELI_ALIAS_ARTICLE_JO = "eli/loi/2015/8/6/EINX1426821L/jo/article_269";
  private final static String ID_ELI_ALIAS_TEXT_JO = "eli/loi/2015/8/6/EINX1426821L/jo/article_269";

  @Mock
  private ConsultService legiConsultService;
  @Mock
  private JorfConsultService consultService;
  @InjectMocks
  @Resource
  private EliControllerImpl eliController;

  @Before
  public void before() {
    this.eliController = new EliControllerImpl();
    MockitoAnnotations.initMocks(this);
    Mockito.when(this.legiConsultService.getArticleWithIdEliOrAlias(ID_ELI_ALIAS_ARTICLE_JO))
        .thenReturn(buildGenericArticleResponse());
    Mockito.when(this.consultService.getJoCidWithEliOrAlias(ID_ELI_ALIAS_TEXT_JO))
    .thenReturn(buildGenericJorfTextDTO());
  }

  @Test
  public void testGetJoCidWithEliOrAlias() throws ParseException {
    HttpServletRequest request = buildGenericRequest(ID_ELI_ALIAS_TEXT_JO);
    JorfTextDTO dto = this.eliController.getJoCidWithEliOrAlias(ID_ELI_ALIAS_TEXT_JO, request);
    assertNotNull("La réponse contenant le texte de JO est nulle.", dto);
    assertNotNull("Aucun CID n'est contenu dans le texte de JO.", dto.getCid());
  }

  @Test
  public void testGetArticleWithIdEliOrAlias() {
    GetArticleResponse articleResponse = this.eliController.getArticleWithIdEliOrAlias(ID_ELI_ALIAS_ARTICLE_JO);
    assertNotNull("La réponse contenant le texte d'article est nulle.", articleResponse);
    assertNotNull("Aucun article n'est contenu dans la réponse.", articleResponse.getArticle());
  }

  @Test
  public void testDisplayTextJo() throws ParseException {
    ModelAndView mav = this.eliController.displayTextJo("2019", "01", "01", "0");
    assertNotNull("Le ModelAndView généré est nul.", mav);
    assertEquals(HttpStatus.TEMPORARY_REDIRECT, mav.getStatus());
  }
}
