package fr.gouv.lf.www.consult.eli;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.mock.web.MockHttpServletRequest;

import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.engine.api.model.response.consult.GetArticleResponse;
import fr.gouv.lf.www.consult.jorf.dto.JorfTextDTO;
import fr.gouv.lf.www.consult.legi.dto.TextDTO;

/**
 * Classe abstraite contenant des methodes transverses utilisees dans le cas des tests.
 *
 * @author Sopra-Steria.
 *
 */
public abstract class AbstractEliTest {

  private static final String ID_ELI_JORF_TEXT = "/eli/decret/2018/2/13/JUSC1732516D/jo/texte";

  /**
   * Methode permettant la construction d'une reponse contenant un article.
   *
   * @return Un objet {@code GetArticleResponse} contenant un article.
   */
  protected GetArticleResponse buildGenericArticleResponse() {
    GetArticleResponse articleResponse = new GetArticleResponse();
    Article article = new Article();
    article.setId("JORFARTI000030980675");
    articleResponse.setArticle(article);
    return articleResponse;
  }

  /**
   * Methode permettant de construire une requete generique HTTP.
   *
   * @param typeRequestURI URI specifique de la requete.
   * @return Une requete generique HTTP.
   */
  protected HttpServletRequest buildGenericRequest(String typeRequestURI) {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.setServerName("beta.legifrance.gouv.fr");
    request.setRequestURI(typeRequestURI);
    return request;
  }

  /**
   * Methode permettant de construire un DTO contenant un texte de JO.
   *
   * @return Le DTO contenant un texte de JO.
   */
  protected JorfTextDTO buildGenericJorfTextDTO() {
    TextDTO textDto = new TextDTO();
    textDto.setEli(ID_ELI_JORF_TEXT);
    textDto.setCid("JORFTEXT000036600146");
    return new JorfTextDTO(textDto);
  }
}
