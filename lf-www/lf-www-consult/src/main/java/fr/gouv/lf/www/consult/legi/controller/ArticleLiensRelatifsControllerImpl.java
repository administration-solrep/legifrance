package fr.gouv.lf.www.consult.legi.controller;

import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.www.consult.legi.dto.LiensRelatifsArticleDTO;
import fr.gouv.lf.www.consult.legi.service.ConsultService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.text.ParseException;
import java.util.Date;
import java.util.Locale;

@RestController
public class ArticleLiensRelatifsControllerImpl implements ArticleLiensRelatifsController {
  private static Logger logger = LoggerFactory.getLogger(ArticleLiensRelatifsControllerImpl.class);

  private final static String ID_BUTTON = "idButton";

  @Autowired
  protected SpringTemplateEngine templateEngine;

  @Autowired
  ConsultService consultService;

  @RequestMapping(value = "", method = RequestMethod.GET)
  @Override
  public String getArticleLiens(HttpServletRequest request, HttpServletResponse response)
        throws ParseException {
    response.setHeader("Content-Disposition", "attachment; filename=link.html");
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);

      try {
        // XXX : Data validation
        Date dateConsult = DataValidationUtil.validateDate(request.getParameter("dateConsult"),
              null, Action.DATE_ISO, "Date de consultation");

        LiensRelatifsArticleDTO dto = consultService.getRelatedLinksArticle(
              DataValidationUtil.validateId(request.getParameter("articleId")));

        thymeleafContext.setVariable("liensRelatifObject", dto);
        thymeleafContext.setVariable(ID_BUTTON,
              DataValidationUtil.validateText(request.getParameter(ID_BUTTON),
                    Action.TEXT, ID_BUTTON));
        thymeleafContext.setVariable("dateConsult", dateConsult);
        return templateEngine.process("fragments/articleLiensRelatifs", thymeleafContext);
      } catch (Exception e) {
        logger.error(e.getMessage(), e);
        return templateEngine.process("fragments/erreurChargement", thymeleafContext);
      }

  }

}
