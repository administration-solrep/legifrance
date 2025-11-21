package fr.gouv.lf.www.list.controller.idcc;

import java.util.Locale;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;

import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.ConventionsListSort;
import fr.gouv.lf.www.form.SearchIDCCForm;
import fr.gouv.lf.www.list.dto.JSONResult;
import fr.gouv.lf.www.list.dto.ResultContainerDTO;
import fr.gouv.lf.www.list.service.ListService;
import fr.gouv.lf.www.shared.controller.AbstractController;
import fr.gouv.lf.www.utils.PagerUtils;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

@RestController
@Scope("session")
public class ListIDCCAjaxControllerImpl extends AbstractController
      implements ListIDCCAjaxController {

  @Autowired
  protected SpringTemplateEngine templateEngine;

  @Autowired
  protected ListService listService;

  @Override
  public JSONResult getIDCCResults(HttpServletRequest request, HttpServletResponse response) {
      response.setHeader("Content-Disposition", "attachment; filename=list.json");
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    initConstants(thymeleafContext);
      JSONResult result = new JSONResult();
      SearchIDCCForm searchIDCCForm = new SearchIDCCForm(request);
      String htmlContent = null;

      // XXX : Data validation
      if (DataValidationUtil.validateText(request.getParameter("sortValue"), Action.TEXT,
            "valeur de tri") == null) {
        searchIDCCForm.setSortValue(ConventionsListSort.DATE_UPDATE.toString());
      }

      if (DataValidationUtil.validateText(request.getParameter("pageSize"), Action.TEXT,
            "nombre d'élément par page") == null) {
        searchIDCCForm.setPageSize(50);
      }


      if (searchIDCCForm.getPageSize() * searchIDCCForm.getPage() < 10000) {
        ResultContainerDTO listeResult = listService.listIDCC(searchIDCCForm);

        PagerUtils.calculPage(thymeleafContext, listeResult.getTotalResultNumber(), searchIDCCForm);
        thymeleafContext.setVariable("nbResults", listeResult.getTotalResultNumber());
        thymeleafContext.setVariable("resultList", listeResult.getResults());
        thymeleafContext.setVariable("tooManyResult", false);

        result.setNbResult(listeResult.getTotalResultNumber());
      } else {
        thymeleafContext.setVariable("nbResults", 0);
        thymeleafContext.setVariable("tooManyResult", true);
      }
      thymeleafContext.setVariable("id", "idcc");
      thymeleafContext.setVariable("searchIDCCForm", searchIDCCForm);
      thymeleafContext.setVariable("tabForm", searchIDCCForm);
      thymeleafContext.setVariable("query", searchIDCCForm.getQuery());

      String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
      searchParameter = (searchParameter.contains("?") && !searchParameter.contains("origin=list"))?searchParameter.replace("?", "?origin=list&"):searchParameter;
      searchParameter = (!searchParameter.contains("?") && !searchParameter.contains("origin=list"))?searchParameter+"?origin=list":searchParameter;
      thymeleafContext.setVariable("searchParameter", searchParameter);

      htmlContent = templateEngine.process("fragments/mainListeIDCC", thymeleafContext);

      result.setContent(htmlContent);
      result.setFormData(new SearchIDCCForm(searchIDCCForm));

      return result;

  }

  @Override
  protected String getMyMenu() {
      return null;
  }

}
