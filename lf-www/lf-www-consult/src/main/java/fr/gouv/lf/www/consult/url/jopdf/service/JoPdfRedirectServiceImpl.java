package fr.gouv.lf.www.consult.url.jopdf.service;

import fr.gouv.lf.www.consult.jorf.dto.JorfTextDTO;
import fr.gouv.lf.www.consult.jorf.service.JorfConsultService;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service de redirection pour les URLs WASPAD.
 *
 * @author Sopra-Steria.
 *
 */
@Service
public class JoPdfRedirectServiceImpl implements JoPdfRedirectService {

  private static final Logger LOGGER = LoggerFactory.getLogger(JoPdfRedirectServiceImpl.class);
  private static final String REF_JORF = "/jorf/id/";
  private static final String REF_JOPDF = "/download/pdf?id=";

  @Autowired
  JorfConsultService consultService;

  @Value("${server.externalUrl:http://localhost:8080}")
  private String externalUrl;
  @Value("${tomcat.vms.list}")
  private String tomcatVmsList;

  @Override
  public boolean redirect(HttpServletRequest request, HttpServletResponse response) throws IOException {
    String urlRedirect = StringUtils.EMPTY;
    String requestURL = request.getRequestURL().toString();
    String requestQueryString = request.getQueryString();

    // Distinction des cas de redirection selon la structure de l'URL.
    requestURL = requestURL.replaceAll("(\\r|\\n)", "");

    //Vérification de l'url avant redirection
    if(!UrlValidationUtils.isValideDomaine(requestURL, externalUrl, tomcatVmsList)) {
      LOGGER.error("L'URL de redirection {} est vide ou n'est pas valide.", requestURL);
      return false;
    }



    String cid = getElement(requestQueryString,"^.*id=([A-Z0-9]+)$");

    JorfTextDTO jorfText = consultService.displayJorfText(cid);

    if(jorfText != null) {
      if (jorfText.getJorfFile() != null
          && !jorfText.getJorfFile().isEmpty()
          && jorfText.getJorfFile().get(0) != null) {
        String idFile = jorfText.getJorfFile().get(0).getId();

        urlRedirect = buildUrl(requestURL,idFile,REF_JOPDF);

      } else {

        urlRedirect = buildUrl(requestURL,cid,REF_JORF);
      }
    }

    if(StringUtils.isNotBlank(urlRedirect)) {
      LOGGER.debug("Redirection vers la page {}.", urlRedirect);
      response.setHeader("Location", urlRedirect);
      response.setStatus(HttpServletResponse.SC_MOVED_PERMANENTLY);
    }

    return false;
  }



  /**
   * methode qui retourne un élément d'une request query string en fonction d'un pattern
   * @param requestQueryString
   * @param strPattern
   * @return
   */
  private String getElement(String requestQueryString, String strPattern) {
    String newNor = StringUtils.EMPTY;
    Pattern pattern = Pattern.compile(strPattern);
    Matcher matcher = pattern.matcher(requestQueryString);
    if (matcher.find()) {
      newNor = matcher.group(1);
    }
    return newNor;
  }

  /**
   * methode qui construit l'URL de redirection
   * @param requestUrl
   * @param cidJorf
   * @return
   * @throws MalformedURLException
   */
  protected String buildUrl(String requestUrl, String cid, String ref) throws MalformedURLException {
    URL url = new URL(requestUrl);
    if (StringUtils.isNotEmpty(cid)) {
      StringBuilder sb = new StringBuilder();
      sb.append(externalUrl)
      .append(ref)
      .append(cid);
      return sb.toString();
    }
    return url.toString();
  }
}
