package fr.gouv.lf.www.consult.legi.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;

import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.www.consult.comparaison.DetailVersionArticle;
import fr.gouv.lf.www.consult.comparaison.Paragraphe;
import fr.gouv.lf.www.consult.legi.service.ComparaisonService;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

@RestController
public class ArticleComparaisonControllerImpl implements ArticleComparaisonController {

  @Autowired
  protected SpringTemplateEngine templateEngine;

  @Autowired
  protected ComparaisonService comparaisonServie;

  @RequestMapping(value = "", method = RequestMethod.GET)
  @Override
  public String compareArticles(HttpServletRequest request, HttpServletResponse response) {
    response.setHeader("Content-Disposition", "attachment; filename=compare.html");
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    try {
      List<DetailVersionArticle> versions = new ArrayList<>();
      // XXX : Data validation
      List<Paragraphe> comparaison = comparaisonServie.compareArticleEtChargeListeVersions(
        DataValidationUtil.validateId(request.getParameter("articleGauche")),
        DataValidationUtil.validateId(request.getParameter("articleDroite")), versions);
      thymeleafContext.setVariable("listeParagraphes", comparaison);
      thymeleafContext.setVariable("listeVersions", versions);
      thymeleafContext.setVariable("numeroArticle", comparaisonServie.getNumeroArticleCompare());
      thymeleafContext.setVariable("titreTexte", comparaisonServie.getTitreTexteCompare());
      return templateEngine.process("fragments/comparaison", thymeleafContext);
    } catch (Exception e) {
      return templateEngine.process("fragments/erreurChargement", thymeleafContext);
    }
  }

}
