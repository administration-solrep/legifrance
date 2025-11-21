package fr.gouv.lf.www.consult.planclassement.controller;

import fr.gouv.lf.commons.impl.model.nomenclature.Nomenclature;
import fr.gouv.lf.engine.api.model.request.consult.JuriPlanClassementRequest;
import fr.gouv.lf.www.consult.commons.dto.JSONResult;
import fr.gouv.lf.www.consult.juri.dto.TextJuriDTO;
import fr.gouv.lf.www.consult.juri.service.JuriConsultService;
import fr.gouv.lf.www.utils.ThymeleafConstantsInjector;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.text.ParseException;
import java.util.*;


@RestController
@Scope("session")
public class PlanClassementAjaxControllerImpl implements PlanClassementAjaxController {

  @Autowired
  protected SpringTemplateEngine templateEngine;

  @Autowired
  JuriConsultService consultService;

  @Autowired
  protected ThymeleafConstantsInjector thymeleafConstantsInjector;

  @Override
  public JSONResult getPlanClassement(HttpServletRequest request, HttpServletResponse response) throws ParseException {
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    thymeleafConstantsInjector.enrich(thymeleafContext);
    JSONResult result = new JSONResult();
    String jurinome =  request.getParameter("jurinome");
    int niveau =  Integer.parseInt(request.getParameter("niveau"));
    int page =  Integer.parseInt(request.getParameter("page"));
    String fond =  request.getParameter("fond");
    String searchParameter =  request.getParameter("searchParameter");
    String libelle = request.getParameter("libelle");

    if (StringUtils.isNotBlank(jurinome) && niveau>=0) {
      String htmlContent = null;
      JuriPlanClassementRequest juriRequest = new JuriPlanClassementRequest();
      juriRequest.setId(jurinome);
      juriRequest.setPage(page);
      juriRequest.setFond(fond);
      if(StringUtils.isNotBlank(libelle)) {
        juriRequest.setSearchByNiveau(false);
        juriRequest.setLibelle(libelle);
      }else{
        juriRequest.setSearchByNiveau(true);
        juriRequest.setSearchByNiveau(true);
        juriRequest.setNiveau(niveau+1);
      }

      try {
        TextJuriDTO juriText = consultService.displayJuriPlanClassement(juriRequest);
        juriText.setTitle("Plan de classement");

        if (juriText!=null) {
          thymeleafContext.setVariable("listPlanClassement", juriText.getListPlanClassement());
          thymeleafContext.setVariable("searchParameter", searchParameter);
          thymeleafContext.setVariable("fond", juriRequest.getFond());
          thymeleafContext.setVariable("isSearchByNiveau", juriRequest.isSearchByNiveau());
          thymeleafContext.setVariable("totalHitPdc", juriText.getTotalHitPdc());
          thymeleafContext.setVariable("page", juriRequest.getPage());
          if(juriRequest.getPage()>1) {
            htmlContent = templateEngine.process("fragments/planClassementSectionParent", thymeleafContext);
          }else {
            htmlContent = templateEngine.process("fragments/planClassementSection", thymeleafContext);
          }

          result.setTitle(juriText.getTitle());
          result.setContent(htmlContent);
          result.setCid(jurinome);
        }

      } catch (Exception e) {}
    }

    return result;
  }


}
