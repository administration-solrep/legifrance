package fr.gouv.lf.www.consult.url.waspad.service.impl;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import fr.gouv.lf.commons.core.enums.TypeRedirectWaspad;
import fr.gouv.lf.www.consult.jorf.dto.JorfTextDTO;
import fr.gouv.lf.www.consult.legi.dto.ArticleDTO;
import fr.gouv.lf.www.consult.legi.dto.TextDTO;
import fr.gouv.lf.www.consult.url.waspad.controller.WaspadController;
import fr.gouv.lf.www.consult.url.waspad.service.WaspadRedirectService;
import fr.gouv.lf.www.consult.util.UrlValidationUtils;
import fr.gouv.lf.www.utils.ComputeDataUtils;

/**
 * Service de redirection pour les URLs WASPAD.
 *
 * @author Sopra-Steria.
 *
 */
@Service
public class WaspadRedirectServiceImpl implements WaspadRedirectService {

  private static final Logger LOGGER = LoggerFactory.getLogger(WaspadRedirectServiceImpl.class);
  private static final String REF_JORF = "/jorf/id/";
  private static final String REF_CODE = "/codes/texte_lc/";
  private static final String REF_JURI_ADMIN = "/affichJuriAdmin.do?idTexte=";
  private static final String REF_JURI_CONSTIT = "/affichJuriConst.do?idTexte=";
  private static final String REF_JURI_JUDI = "/affichJuriJudi.do?idTexte=";
  private static final String REF_CNIL = "/affichCnil.do?id=";
  private static final String REF_ARTI = "/codes/article_lc/";

  @Autowired
  private WaspadController waspadController;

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

    //[ALM-645][Mantis-12800] : vérification de l'url avant redirection
    if(!UrlValidationUtils.isValideDomaine(requestURL, externalUrl, tomcatVmsList)) {
      LOGGER.error("L'URL de redirection {} est vide ou n'est pas valide.", requestURL);
      return false;
    }

    TypeRedirectWaspad typeOfRedirect = getTypeOfRedirect(requestQueryString);
    switch (typeOfRedirect) {
    case JORF:
      String nor = ComputeDataUtils.getElement(requestQueryString,"^.*numjo=([A-Z0-9]+)$");
      JorfTextDTO jorfTextDTO = this.waspadController.getJoByNor(nor);
      if(jorfTextDTO != null) {
        urlRedirect = computeUrl(jorfTextDTO,requestURL);
      }
      break;
    case CODE:
      String ancienId = ComputeDataUtils.getElement(requestQueryString,"^code=([A-Z0-9]+).*$");
      TextDTO textDTO = this.waspadController.getCodeByAncienId(ancienId);
      if (textDTO != null) {
        urlRedirect = computeUrl(textDTO,requestURL);
      }
      break;
    case ARTICLE_CODE:
      String idLegiText = ComputeDataUtils.getElement(requestQueryString,"^.*code=([A-Z0-9]+).rcv$");
      String num= ComputeDataUtils.getElement(requestQueryString,"^art=([A-Z0-9\\-]+).*$");
      TextDTO extractedLegiText = this.waspadController.getCodeByAncienId(idLegiText);
      ArticleDTO articleDTO =  this.waspadController.getArticleByIdAndNum(extractedLegiText.getId(),num);
      if(articleDTO != null) {
        urlRedirect = computeUrl(articleDTO, requestURL);
      }
      break;
    case JURI_CONS:
    case JURI_JUDI:
    case JURI_ADMIN:
      Map<String,String> params = getQueryMap(requestQueryString);
      String ancienIdJuri = params.get("nod");
      fr.gouv.lf.www.consult.juri.dto.TextDTO textJuriDTO = null;
      try {
        textJuriDTO = this.waspadController.getJuriByAncienId(ancienIdJuri);
      }catch(Exception e) {
        LOGGER.debug("Texte JURI avec un ancien ID {} introuvable", ancienIdJuri);
      }
      if (textJuriDTO != null) {
        urlRedirect = computeUrl(textJuriDTO,requestURL, typeOfRedirect);
      }
      else {
        urlRedirect = externalUrl;
      }
      break;
    case CNIL:
      Map<String,String> queryParams = getQueryMap(requestQueryString);
      String ancienIdCnil = queryParams.get("nod");
      fr.gouv.lf.www.consult.cnil.dto.TextDTO textCnilDTO = null;
      try {
        textCnilDTO = this.waspadController.getCnilByAncienId(ancienIdCnil);
      }catch(Exception e) {
        LOGGER.debug("Texte CNIL avec un ancien ID {} introuvable", ancienIdCnil);
      }
      if (textCnilDTO != null) {
        urlRedirect = computeUrl(textCnilDTO,requestURL);
      }
      else {
        urlRedirect = externalUrl;
      }
      break;
    default:
      break;
    }

    if(StringUtils.isNotBlank(urlRedirect)) {
      LOGGER.debug("Redirection vers la page {}.", urlRedirect);
      response.setHeader("Location", urlRedirect);
      response.setStatus(HttpServletResponse.SC_MOVED_PERMANENTLY);
    }

    return false;
  }

  /**
   * méthode qui calcule le type de redirection wasdap a appliquer
   * @param requestQueryString
   * @return
   */
  private TypeRedirectWaspad getTypeOfRedirect(String requestQueryString) {
    TypeRedirectWaspad typeOfRedirect = null;
    if(StringUtils.isNotEmpty(requestQueryString)) {
      if (requestQueryString.contains("numjo")) {
        typeOfRedirect = TypeRedirectWaspad.JORF;
      } else if (requestQueryString.contains("code") && requestQueryString.contains("commun")) {
        typeOfRedirect = TypeRedirectWaspad.CODE;
      } else if (requestQueryString.contains("code") && requestQueryString.contains("art")) {
        typeOfRedirect = TypeRedirectWaspad.ARTICLE_CODE;
      } else if (requestQueryString.contains("base=JADE") && requestQueryString.contains("nod")) {
        typeOfRedirect = TypeRedirectWaspad.JURI_ADMIN;
      } else if (requestQueryString.contains("base=CONSTIT") && requestQueryString.contains("nod")) {
        typeOfRedirect = TypeRedirectWaspad.JURI_CONS;
      } else if (requestQueryString.contains("base=CASS") && requestQueryString.contains("nod")) {
        typeOfRedirect = TypeRedirectWaspad.JURI_JUDI;
      } else if (requestQueryString.contains("base=CNIL") && requestQueryString.contains("nod")) {
        typeOfRedirect = TypeRedirectWaspad.CNIL;
      }
    }
    return typeOfRedirect;
  }

  /**
   * Méthode qui contruit l'url en fonction du type d'url wasdap
   * @param <T>
   * @param dto
   * @param requestUrl
   * @return
   * @throws MalformedURLException
   */
  private <T> String computeUrl(T dto, String requestUrl) throws MalformedURLException {
    String computedUrl = StringUtils.EMPTY;
    if(dto instanceof JorfTextDTO) {
      JorfTextDTO jorfTextDTO = (JorfTextDTO)dto;
      LOGGER.debug("ID :{}, CID : {} pour le JorfTextDTO extrait.",jorfTextDTO.getId(), jorfTextDTO.getCid());
      computedUrl = buildUrl(requestUrl,jorfTextDTO.getCid(),REF_JORF);
    } else if (dto instanceof TextDTO) {
      TextDTO textDTO = (TextDTO) dto;
      LOGGER.debug("ID :{}, CID : {} pour le TextDTO extrait.",textDTO.getId(), textDTO.getCid());
      computedUrl = buildUrl(requestUrl,textDTO.getCid(),REF_CODE);
    } else if (dto instanceof fr.gouv.lf.www.consult.cnil.dto.TextDTO) {
      fr.gouv.lf.www.consult.cnil.dto.TextDTO cnilTextDTO = (fr.gouv.lf.www.consult.cnil.dto.TextDTO) dto;
      LOGGER.debug("ID :{}, CID : {} pour le TextDTO (CNIL) extrait.",cnilTextDTO.getId(), cnilTextDTO.getCid());
      computedUrl = buildUrl(requestUrl,cnilTextDTO.getId(),REF_CNIL);
    } else if (dto instanceof ArticleDTO ) {
      ArticleDTO articleDTO = (ArticleDTO) dto;
      LOGGER.debug("ID :{} pour l'ArticleDTO extrait.",articleDTO.getId());
      computedUrl = buildUrl(requestUrl, articleDTO.getId(),REF_ARTI);
    }
    return computedUrl;
  }

  // Pour les fonds juri
  private <T> String computeUrl(T dto, String requestUrl, TypeRedirectWaspad typeOfRedirect) throws MalformedURLException {
    String computedUrl = StringUtils.EMPTY;
    fr.gouv.lf.www.consult.juri.dto.TextDTO juriTextDTO = (fr.gouv.lf.www.consult.juri.dto.TextDTO) dto;
    switch(typeOfRedirect) {
      case JURI_ADMIN:
        LOGGER.debug("ID :{} pour le TextDTO (juri admin) extrait.",juriTextDTO.getId());
        computedUrl = buildUrl(requestUrl,juriTextDTO.getId(),REF_JURI_ADMIN);
        break;
      case JURI_CONS:
        LOGGER.debug("ID :{} pour le TextDTO (juri const) extrait.",juriTextDTO.getId());
        computedUrl = buildUrl(requestUrl,juriTextDTO.getId(),REF_JURI_CONSTIT);
        break;
      case JURI_JUDI:
        LOGGER.debug("ID :{} pour le TextDTO (juri judi) extrait.",juriTextDTO.getId());
        computedUrl = buildUrl(requestUrl,juriTextDTO.getId(),REF_JURI_JUDI);
        break;
      default:
        break;
    }

    return computedUrl;
  }

  /**
   * methode qui construit l'URL de redirection
   * @param requestUrl
   * @param cid
   * @param ref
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
      if (cid.contains("LEGI")) {
        sb.append("/")
        .append(java.time.LocalDate.now());
      }
      return sb.toString();
    }
    return url.toString();
  }

  public static Map<String, String> getQueryMap(String query)
  {
      String[] params = query.split("&");
      Map<String, String> map = new HashMap<String, String>();
      for (String param : params)
      {
          String name = param.split("=")[0];
          String value = param.split("=")[1];
          map.put(name, value);
      }
      return map;
  }
}
