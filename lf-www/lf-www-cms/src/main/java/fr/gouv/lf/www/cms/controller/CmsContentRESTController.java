package fr.gouv.lf.www.cms.controller;

import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.www.cms.domain.CmsContent;
import fr.gouv.lf.www.cms.service.CmsContentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;

@RestController
@RequestMapping(CmsContentRESTController.CMS_CONTENT_PATH)
public class CmsContentRESTController {

  private static final Logger logger = LoggerFactory.getLogger(CmsContentRESTController.class);

  public static final String CMS_CONTENT_PATH = "/contenuREST";
  public static final String PATH = "pathCMS";

  @Autowired
  protected SpringTemplateEngine templateEngine;

  @Autowired
  private CmsContentService cmsContentService;

  @Value("${server.externalUrl:http://localhost:8081}")
  private String externalUrl;


  @RequestMapping(value = "/filAriane", method = RequestMethod.GET)
  public String getBreadCrumb(HttpServletRequest request, HttpServletResponse response) {
    String path = DataValidationUtil.validateText(request.getParameter(PATH), Action.TEXT, "chemin");

    if (path == null
      || !path.matches(CmsContentController.DIRECT_ACCESS_RESOURCE_REQUIRED_PATTERN)) {
      logger.warn("Le path demandé ne correspond pas à un fil d'ariane.");
      return "";
    } else {
      //On ajoute -ariane pour récupérer le bon html
      StringBuilder strBuilder = new StringBuilder();
      strBuilder.append(path).append("-ariane");

      //Récupère le contenu html pour le fil d'ariane
      Optional<CmsContent> cmsContent = cmsContentService
        .getCmsContent(strBuilder.toString());

      //Si on ne trouve pas le fichier on renvoie l'accueil
      if (cmsContent.isEmpty()) {
        logger.warn("Fil d'ariane non trouvé : {}", path);
        return "";
      } else {
        //Sinon on récupère le html
        return createBreadCrumbResponse(request, response, cmsContent.get().getPath());
      }
    }

  }


  /**
   * Retourne le contenu html du fil d'ariane demandé.
   *
   * @param request  requête HTTP
   * @param response réponse contenu html (String)
   * @param resource chemin vers le fichier html du fil d'ariane qui doit être inclu
   */
  private String createBreadCrumbResponse(HttpServletRequest request, HttpServletResponse response, Path resource) {
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    // Récuration de l'url externe et conversion en url pour le cas des paths Windows
    String resourcePath = cmsContentService.relativizePathFromCmsContent(resource).toString().replace("\\", "/");
    thymeleafContext.setVariable("resource", resourcePath);
    return templateEngine.process("fragments/BreadCrumbContent", thymeleafContext);
  }

}
