package fr.gouv.lf.www.cms.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import static fr.gouv.lf.www.utils.ConstantsValuesProvider.CMS_CONTENT_PATH;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.MediaType;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.HandlerMapping;
import org.thymeleaf.ITemplateEngine;
import org.thymeleaf.context.WebContext;

import fr.gouv.lf.www.cms.domain.CmsContent;
import fr.gouv.lf.www.cms.domain.CmsContentType;
import fr.gouv.lf.www.cms.domain.CmsLayoutResources;
import fr.gouv.lf.www.cms.service.CmsContentService;
import fr.gouv.lf.www.menu.Menu;
import fr.gouv.lf.www.utils.ComputeDataUtils;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

@Controller
@RequestMapping(CMS_CONTENT_PATH)
public class CmsContentController {

  private static final Logger logger = LoggerFactory.getLogger(CmsContentController.class);

  public static final String PATH = "pathCMS";
  public static final String DIRECT_ACCESS_RESOURCE_REQUIRED_PATTERN = "^" + CMS_CONTENT_PATH
    + "/([-_a-zA-Z0-9]+/)+[-_.a-zA-Z0-9]+$";

  @Autowired
  protected ITemplateEngine templateEngine;

  @Autowired
  private CmsContentService cmsContentService;

  @Value("${server.externalUrl:http://localhost:8081}")
  private String externalUrl;


  @GetMapping("/menu")
  public void getMenu(HttpServletRequest request, HttpServletResponse response) {
    sendCmsContentOrDefault(request, response, CmsLayoutResources.MENU_STANDARD,
      () -> sendDefaultMenu(request, response));
  }

  @GetMapping("/menu-mobile")
  public void getMenuMobile(HttpServletRequest request, HttpServletResponse response) {
    sendCmsContentOrDefault(request, response, CmsLayoutResources.MENU_MOBILE,
      () -> sendDefaultMenu(request, response));
  }

  @GetMapping("/en-tete")
  public void getHeader(HttpServletRequest request, HttpServletResponse response) {
    sendCmsContentOrDefault(request, response, CmsLayoutResources.ENTETE_STANDARD,
      () -> sendDefaultHeader(request, response));
  }

  @GetMapping("/en-tete-mobile")
  public void getHeaderMobile(HttpServletRequest request, HttpServletResponse response) {
    sendCmsContentOrDefault(request, response, CmsLayoutResources.ENTETE_MOBILE,
      () -> sendDefaultHeader(request, response));
  }

  @GetMapping("/pied-de-page")
  public void getFooter(HttpServletRequest request, HttpServletResponse response) {
    sendCmsContentOrDefault(request, response, CmsLayoutResources.FOOTER_STANDARD,
      () -> sendDefaultFooter(request, response));
  }

  @GetMapping("/logo")
  public void getLogo(HttpServletRequest request, HttpServletResponse response) {
    Optional<CmsContent> cmsContent = cmsContentService
      .getCmsContent(CmsLayoutResources.LOGO_STANDARD.getRelativePathToFile());
    cmsContent.ifPresentOrElse(content -> createDownloadResponse(request, response,
      content.getMimeType(), content.getPath()), () -> {
      try {
        response.sendRedirect("/resources/images/logo.svg");
      } catch (IOException e) {
        sendTechnicalError(request, response, e);
      }
    });
  }

  @GetMapping("/logo-simplifie")
  public void getLogoSimplifie(HttpServletRequest request, HttpServletResponse response) {
    Optional<CmsContent> cmsContent = cmsContentService
      .getCmsContent(CmsLayoutResources.LOGO_SIMPLIFIE.getRelativePathToFile());
    cmsContent.ifPresentOrElse(content -> createDownloadResponse(request, response,
      content.getMimeType(), content.getPath()), () -> {
      try {
        response.sendRedirect("/resources/images/logo-simplifie.svg");
      } catch (IOException e) {
        sendTechnicalError(request, response, e);
      }
    });
  }

  @GetMapping("/homepage")
  public void getAnoter(HttpServletRequest request, HttpServletResponse response) {
    sendCmsContentOrDefault(request, response, CmsLayoutResources.BLOCK_HOMEPAGE,
      () -> sendDefaultHomepage(request, response));
  }

  /**
   * Methode permettant de retourner la ressource liee au logo pour la version mobile.
   *
   * @param request  Requete HTTP.
   * @param response Reponse suite a l'execution de la requete.
   */
  @GetMapping("/logo-mobile")
  public void getLogoMobile(HttpServletRequest request, HttpServletResponse response) {
    Optional<CmsContent> cmsContent = this.cmsContentService
      .getCmsContent(CmsLayoutResources.LOGO_MOBILE.getRelativePathToFile());
    cmsContent.ifPresentOrElse(
      content -> createDownloadResponse(request, response, content.getMimeType(), content.getPath()), () -> {
        try {
          response.sendRedirect("/resources/images/logo-mobile.svg");
        } catch (IOException e) {
          sendTechnicalError(request, response, e);
        }
      });
  }

  /**
   * Methode permettant de retourner la ressource liee au logo de la Republique Francaise pour la version
   * mobile.
   *
   * @param request  Requete HTTP.
   * @param response Reponse suite a l'execution de la requete.
   */
  @GetMapping("/logo-mobile-rf")
  public void getLogoMobileRf(HttpServletRequest request, HttpServletResponse response) {
    Optional<CmsContent> cmsContent = this.cmsContentService
      .getCmsContent(CmsLayoutResources.LOGO_MOBILE_RF.getRelativePathToFile());
    cmsContent.ifPresentOrElse(
      content -> createDownloadResponse(request, response, content.getMimeType(), content.getPath()), () -> {
        try {
          response.sendRedirect("/resources/images/logo-mobile-rf.svg");
        } catch (IOException e) {
          sendTechnicalError(request, response, e);
        }
      });
  }

  /**
   * Methode permettant de retourner la ressource liee au logo de la Republique Francaise pour la version
   * desktop.
   *
   * @param request  Requete HTTP.
   * @param response Reponse suite a l'execution de la requete.
   */
  @GetMapping("/logo-rf")
  public void getLogoRf(HttpServletRequest request, HttpServletResponse response) {
    Optional<CmsContent> cmsContent = this.cmsContentService
      .getCmsContent(CmsLayoutResources.LOGO_RF.getRelativePathToFile());
    cmsContent.ifPresentOrElse(
      content -> createDownloadResponse(request, response, content.getMimeType(), content.getPath()), () -> {
        try {
          response.sendRedirect("/resources/images/logo-rf.svg");
        } catch (IOException e) {
          sendTechnicalError(request, response, e);
        }
      });
  }

  /**
   * Methode permettant de retourner la ressource liee au logo simplifie de la Republique Francaise pour la version
   * desktop.
   *
   * @param request  Requete HTTP.
   * @param response Reponse suite a l'execution de la requete.
   */
  @GetMapping("/logo-simplifie-rf")
  public void getLogoSimplifieRf(HttpServletRequest request, HttpServletResponse response) {
    Optional<CmsContent> cmsContent = this.cmsContentService
      .getCmsContent(CmsLayoutResources.LOGO_SIMPLIFIE_RF.getRelativePathToFile());
    cmsContent.ifPresentOrElse(
      content -> createDownloadResponse(request, response, content.getMimeType(), content.getPath()), () -> {
        try {
          response.sendRedirect("/resources/images/logo-simplifie-rf.svg");
        } catch (IOException e) {
          sendTechnicalError(request, response, e);
        }
      });
  }

  /**
   * <h1>Permet de récupérer une ressource de page ou de fichier provenant du CMS qui ne soit pas
   * un élément du layout.</h1>
   * <p>
   * Pour cela, on vérifie que la ressource provienne d'un sous-dossier du dossier racine du CMS.
   * </p>
   * <ul>
   * <li>Si la ressource est inexistante ou vide, alors il est retourné une page d'erreur 404.</li>
   * <li>Si la ressource est une page, on génère une page depuis un template qui fera référence à
   * la ressource HTML dans un bloc ESI.</li>
   * <li>Autrement, on retourne le fichier directement.</li>
   * </ul>
   */
  @GetMapping("/**")
  public void getOtherResource(HttpServletRequest request, HttpServletResponse response) {
    Object requestPathAttribute = request
      .getAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE);
    if (requestPathAttribute == null
      || !requestPathAttribute.toString().matches(DIRECT_ACCESS_RESOURCE_REQUIRED_PATTERN)) {
      sendNotFoundResponse(request, response);
    } else {
      Optional<CmsContent> cmsContent = cmsContentService.getCmsContent(requestPathAttribute.toString());
      if (cmsContent.isEmpty()) {
        sendNotFoundResponse(request, response);
      } else {
        if (CmsContentType.DOWNLOAD.equals(cmsContent.get().getCmsContentType())) {
          createDownloadResponse(request, response, cmsContent.get().getMimeType(),
            cmsContent.get().getPath());
        } else {
          createTemplateResponse(request, response, cmsContent.get().getPath(), requestPathAttribute.toString());
        }
      }
    }
  }

  /**
   * Retourne un fichier à télécharger.
   *
   * @param request  requête HTTP
   * @param response réponse HTTP
   * @param mimeType type mime du fichier demandé
   * @param resource chemin du fichier demandé
   */
  private void createDownloadResponse(HttpServletRequest request, HttpServletResponse response,
                                      String mimeType, Path resource) {
    try {
      response.setContentType(mimeType);
      Files.copy(resource, response.getOutputStream());
    } catch (IOException e) {
      sendTechnicalError(request, response, e);
    }
  }

  /**
   * Retourne une page html pour afficher la ressource demandée.
   *
   * @param request  requête HTTP
   * @param response réponse HTTP
   * @param resource chemin vers le fichier html qui doit être inclu comme corps de la page
   */
  private void createTemplateResponse(HttpServletRequest request, HttpServletResponse response,
                                      Path resource, String initialPath) {
    Map<String, Object> attributes = new HashMap<>();
    attributes.put("isCMS", true);
    attributes.put("pathCMS", initialPath);
    attributes.put("noTopButton", true);
    // Récuration de l'url externe et conversion en url pour le cas des paths Windows
    String resourcePath = cmsContentService.relativizePathFromCmsContent(resource).toString().replace("\\", "/");
    attributes.put("resource", resourcePath);
    attributes.put("metadescription", ComputeDataUtils.getMetadescription(initialPath));
    attributes.put("cmsContentPath", CMS_CONTENT_PATH);
    attributes.put("cmsRestContentPath", CmsContentRESTController.CMS_CONTENT_PATH);
    attributes.put("externalUrl", externalUrl);
    cmsContentService.getHeadingForCMSContent(resource).ifPresent(title -> attributes.put("htmlTitle", title));
    sendThymeleafTemplate(request, response, "fragments/cms_page_content", attributes);
  }

  /**
   * Envoi une réponse 404 ressource non trouvée.
   */
  private void sendNotFoundResponse(HttpServletRequest request, HttpServletResponse response) {
    try {
      response.sendError(HttpServletResponse.SC_NOT_FOUND,
        generateThymeleafTemplate(request, response, "error/404"));
    } catch (IOException e) {
      traceTechnicalError(e);
    }
  }

  /**
   * Envoi une réponse 500 en cas de problème technique (par ex. une ressource existe mais
   * impossible de la lire).
   */
  private void sendTechnicalError(HttpServletRequest request, HttpServletResponse response,
                                  Throwable throwed) {
    logger.error("Impossible de répondre à la demande, une erreur est survenue : {}",
      throwed.getMessage());
    try {
      response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
        generateThymeleafTemplate(request, response, "error/500"));
    } catch (IOException e) {
      traceTechnicalError(e);
    }
  }

  /**
   * Trace un problème empêchant d'envoyer une réponse au client (par ex. connexion coupée).
   */
  private void traceTechnicalError(Throwable throwed) {
    logger.error("Impossible d'envoyer une réponse au client, une erreur est survenue : {}",
      throwed.getMessage());
  }

  private void sendDefaultMenu(HttpServletRequest request, HttpServletResponse response) {
    Map<String, Object> attributes = new HashMap<>();
    attributes.put("menuFirstLevel", Menu.getFirstAncestors());
    sendThymeleafTemplate(request, response, "fragments/menu-default-content", attributes);
  }

  private void sendDefaultHeader(HttpServletRequest request, HttpServletResponse response) {
    sendThymeleafTemplate(request, response, "fragments/header");
  }

  private void sendDefaultFooter(HttpServletRequest request, HttpServletResponse response) {
    sendThymeleafTemplate(request, response, "fragments/footer");
  }

  private void sendDefaultHomepage(HttpServletRequest request, HttpServletResponse response) {
    sendThymeleafTemplate(request, response, "fragments/homepage");
  }

  /**
   * Appelle le moteur de templating pour générer le rendu d'un template et renvoi le html généré.
   *
   * @param request  requête reçue
   * @param response réponse à retourner
   * @param template nom du template à rendre
   * @return une chaîne contenant le HTML généré
   */
  private String generateThymeleafTemplate(HttpServletRequest request,
                                           HttpServletResponse response, String template) {
    return generateThymeleafTemplate(request, response, template, null);
  }

  /**
   * Appelle le moteur de templating avec des attributs pour générer le rendu d'un template et
   * renvoi le html généré.
   *
   * @param request    requête reçue
   * @param response   réponse à retourner
   * @param template   nom du template à rendre
   * @param attributes Map des attributs nécessaire au rendu
   * @return une chaîne contenant le HTML généré
   */
  private String generateThymeleafTemplate(HttpServletRequest request,
                                           HttpServletResponse response, String template, Map<String, Object> attributes) {
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    thymeleafContext.setVariables(attributes);
    return templateEngine.process(template, thymeleafContext);
  }

  /**
   * Appelle le moteur de templating pour générer le rendu d'un template et écris la page comme
   * corps de la réponse HTTP.
   *
   * @param request  requête reçue
   * @param response réponse à retourner
   * @param template nom du template à rendre
   */
  private void sendThymeleafTemplate(HttpServletRequest request, HttpServletResponse response,
                                     String template) {
    sendThymeleafTemplate(request, response, template, null);
  }

  /**
   * Appelle le moteur de templating avec des attributs pour générer le rendu d'un template et
   * écris la page comme corps de la réponse HTTP.
   *
   * @param request    requête reçue
   * @param response   réponse à retourner
   * @param template   nom du template à rendre
   * @param attributes Map des attributs nécessaire au rendu
   */
  private void sendThymeleafTemplate(HttpServletRequest request, HttpServletResponse response,
                                     String template, Map<String, Object> attributes) {
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    thymeleafContext.setVariables(attributes);
    try {
      response.setContentType(MediaType.TEXT_HTML);
      templateEngine.process(template, thymeleafContext, response.getWriter());
    } catch (IOException e) {
      sendTechnicalError(request, response, e);
    }
  }

  /**
   * Complète la réponse HTTP en ajoutant le contenu provenant du CMS si il existe. Si le contenu
   * du CMS n'existe pas alors appelle une autre méthode pour générer le rendu par défaut de
   * l'élément.
   *
   * @param request        requête reçue
   * @param response       réponse à retourner
   * @param content        ressource du CMS à retourner si elle existe
   * @param defaultContent méthode permettant d'envoyer la ressource par défaut si celle du CMS n'existe pas
   */
  private void sendCmsContentOrDefault(HttpServletRequest request, HttpServletResponse response,
                                       CmsLayoutResources content, Runnable defaultContent) {
    Optional<CmsContent> cmsResource = cmsContentService
      .getCmsContent(content.getRelativePathToFile());
    cmsResource.ifPresentOrElse(cmsContent -> createDownloadResponse(request, response,
      cmsContent.getMimeType(), cmsContent.getPath()), defaultContent);
  }


}
