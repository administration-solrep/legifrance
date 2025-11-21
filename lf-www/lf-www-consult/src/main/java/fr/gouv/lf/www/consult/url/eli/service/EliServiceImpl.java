package fr.gouv.lf.www.consult.url.eli.service;

import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.engine.api.model.response.consult.GetArticleResponse;
import fr.gouv.lf.www.consult.jorf.dto.JorfTextDTO;
import fr.gouv.lf.www.consult.url.eli.controller.EliController;
import fr.gouv.lf.www.consult.util.UrlValidationUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.text.ParseException;

/**
 *
 * Implémentation de l'interface {@link EliService}.
 *
 * @author Sopra-Stéria.
 */
@Service
public class EliServiceImpl implements EliService {

  private static final Logger LOGGER = LoggerFactory.getLogger(EliServiceImpl.class);
  private static final String EMPTY_STRING = StringUtils.EMPTY;
  private static final String URL_DELIMITER = "://";
  private static final String REF_ARTICLE_JO = "article";
  private static final String REF_TEXT_JO = "texte";

  @Autowired
  private EliController eliController;

  @Value("${server.externalUrl:http://localhost:8080}")
  private String externalUrl;
  @Value("${tomcat.vms.list}")
  private String tomcatVmsList;

  @Override
  public boolean redirect(HttpServletRequest request, HttpServletResponse response) throws IOException {
    String urlRedirect = EMPTY_STRING;

    // Extraction des parametres.
    String requestURI = request.getRequestURI();
    String requestURL = request.getRequestURL().toString();

    // Nettoyage de la requestURL.
    requestURL = requestURL.replaceAll("(\\r|\\n)", EMPTY_STRING);

    // Spression de tout ce qui vient apres /jo/texte
    String token = "/jo/texte";
    if(StringUtils.isNotEmpty(requestURI) && requestURI.contains(token)){
      requestURI = requestURI.substring(0, (requestURI.indexOf(token)+token.length()));
      requestURL = requestURL.substring(0, (requestURL.indexOf(token)+token.length()));
    }

    //[ALM-645][Mantis-12800] : vérification de l'url avant redirection
    if(!UrlValidationUtils.isValideDomaine(requestURL, externalUrl, tomcatVmsList)) {
      LOGGER.error("L'URL de redirection {} est vide ou n'est pas valide.", requestURL);
      return false;
    }

    // Construction de l'URL de redirection.
    if (StringUtils.isNotEmpty(requestURI)) {
      try {
        if (requestURI.contains(REF_TEXT_JO)) {
          urlRedirect = buildUrlForJorfText(requestURI, requestURL, request);
        } else if (requestURI.contains(REF_ARTICLE_JO)) {
          urlRedirect = buildUrlForJorfArticle(requestURI, requestURL);
        }
      } catch (ParseException e) {
        LOGGER.error("Erreur survenue lors de la génération de l'URL de redirection depuis la page {}.",
            requestURI);
      }

      // Si URL générée non vide ou nulle, redirection vers la page souhaitee.
      if (StringUtils.isNotEmpty(urlRedirect) && isValidUrl(urlRedirect)) {
        LOGGER.debug("Redirection vers la page {}.", urlRedirect);
        response.setStatus(HttpServletResponse.SC_TEMPORARY_REDIRECT);
        response.setHeader("Location", urlRedirect);
        response.sendRedirect(urlRedirect);
      }
      else {
        LOGGER.error("L'URL de redirection {} est vide ou n'est pas valide.", urlRedirect);
      }
    }
    return false;
  }

  /**
   * Methode permettant de construire l'URL de redirection vers un texte de JO.
   *
   * @param requestURI ID Eli ou alias.
   * @param requestURL URL d'origine.
   * @param request Requete HTTP.
   * @return L'URL de redirection vers un texte de JO.
   * @throws ParseException
   * @throws MalformedURLException
   */
  private String buildUrlForJorfText(String requestURI, String requestURL, HttpServletRequest request)
      throws ParseException, MalformedURLException {
    String url = EMPTY_STRING;

    // Extraction du cid a partir de url dans ES (recherche sur idEli et idELiAlias)
    JorfTextDTO dto = this.eliController.getJoCidWithEliOrAlias(requestURI, request);
    if (dto != null && StringUtils.isNotEmpty(dto.getCid())) {
      // Construction de l'URL de redirection vers le texte JO cible.
      url = buildUrl(requestURL, requestURI, dto.getCid());
    }
    return url;
  }

  /**
   * Methode permettant de construire l'URL de redirection vers une page article d'un JO.
   *
   * @param requestURL URL d'origine.
   * @param requestURI ID Eli ou alias.
   * @return URL de redirection vers la page article cible.
   * @throws MalformedURLException
   */
  private String buildUrlForJorfArticle(String requestURI, String requestURL) throws MalformedURLException {
    String url = EMPTY_STRING;
    // Recuperation de l'article.
    GetArticleResponse articleResponse = this.eliController.getArticleWithIdEliOrAlias(requestURI);
    if (articleResponse != null && articleResponse.getArticle() != null) {
      Article article = articleResponse.getArticle();
      if (StringUtils.isNotEmpty(article.getId())) {
        // Construction de l'URL de redirection vers la page article JO cible.
        url = buildUrl(requestURL, requestURI, article.getId());
      }
    }
    return url;
  }

  /**
   * Methode permettant de construire l'URL de redirection vers une page article ou un texte d'un JO.
   *
   * @param requestUrl URL d'origine.
   * @param requestURI ID Eli ou alias.
   * @param id ID du texte ou de l'article cible.
   * @return L'URL generee.
   * @throws MalformedURLException Exception surmontee.
   */
  private String buildUrl(String requestUrl, String requestURI, String id) throws MalformedURLException {
    URL url = new URL(requestUrl);
    if (StringUtils.isNotEmpty(url.getProtocol()) && StringUtils.isNotEmpty(url.getAuthority())
        && StringUtils.isNotEmpty(id)) {
      StringBuilder sb = new StringBuilder();
      sb.append(url.getProtocol())
      .append(URL_DELIMITER)
      .append(url.getAuthority())
      .append(getReference(requestURI))
      .append(id);
      return sb.toString();
    }
    return url.toString();
  }

  /**
   * Methode permettant de retourner la bonne reference pour l'URL generee (article ou texte).
   *
   * @param requestURI Id Eli ou alias contenant soit "article" soit "texte".
   * @return La reference adequate pour la redirection vers la page cible.
   */
  private String getReference(String requestURI) {
    String reference = EMPTY_STRING;
    if (requestURI.contains(REF_TEXT_JO)) {
      reference = "/jorf/id/";
    } else if (requestURI.contains(REF_ARTICLE_JO)) {
      reference = "/jorf/article_jo/";
    }
    return reference;
  }

  /**
   * Methode permettant de valider le format de l'URL generee.
   *
   * @param computedUrlAsStr URL generee.
   * @return {@code true} si l'URL est au bon format, {@code false} sinon.
   */
  private boolean isValidUrl(String computedUrlAsStr) {
    try {
      new URL(computedUrlAsStr).toURI();
      return true;
    } catch (Exception e) {
      return false;
    }
  }

}
