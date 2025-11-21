package fr.gouv.lf.www.list.controller.loda;

import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;

import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.LODAListSort;
import fr.gouv.lf.www.form.SearchLawForm;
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
public class ListLodaAjaxControllerImpl extends AbstractController implements ListLodaAjaxController {

  @Autowired
  protected SpringTemplateEngine templateEngine;

  @Autowired
  protected ListService listService;

  @Override
  public JSONResult getLawResults(HttpServletRequest request, HttpServletResponse response) {
    response.setHeader("Content-Disposition", "attachment; filename=list.json");
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    initConstants(thymeleafContext);
    JSONResult result = new JSONResult();
    SearchLawForm searchLawForm = new SearchLawForm(request, true);
    Map<Object, String> sortOptions = new TreeMap<>();
    String htmlContent = null;

    sortOptions.put(LODAListSort.PUBLICATION_DATE_DESC, "result.sort.publicationanteChrono");
    sortOptions.put(LODAListSort.PUBLICATION_DATE_ASC, "result.sort.publicationchrono");
    sortOptions.put(LODAListSort.SIGNATURE_DATE_DESC, "result.sort.siganteChrono");
    sortOptions.put(LODAListSort.SIGNATURE_DATE_ASC, "result.sort.sigchrono");
    searchLawForm.setSortOptions(sortOptions);

    // XXX : Data validation
    if (DataValidationUtil.validateText(request.getParameter("sortValue"), Action.TEXT,
      "valeur de tri") == null) {
      searchLawForm.setSortValue(LODAListSort.PUBLICATION_DATE_DESC.toString());
    }

    if (DataValidationUtil.validateText(request.getParameter("pageSize"), Action.TEXT,
      "nombre d'élément par page") == null) {
      searchLawForm.setPageSize(50);
    }


    if (searchLawForm.getPageSize() * searchLawForm.getPage() < 10000) {
      ResultContainerDTO listeResult = listService.listLoda(searchLawForm);

      PagerUtils.calculPage(thymeleafContext, listeResult.getTotalResultNumber(), searchLawForm);

      thymeleafContext.setVariable("nbResults", listeResult.getTotalResultNumber());
      thymeleafContext.setVariable("resultList", listeResult.getResults());
      thymeleafContext.setVariable("tooManyResult", false);


      result.setNbResult(listeResult.getTotalResultNumber());
    } else {
      thymeleafContext.setVariable("nbResults", 0);
      thymeleafContext.setVariable("tooManyResult", true);
    }
    thymeleafContext.setVariable("id", "lois");
    thymeleafContext.setVariable("searchLawForm", searchLawForm);
    thymeleafContext.setVariable("tabForm", searchLawForm);
    thymeleafContext.setVariable("query", searchLawForm.getQuery());

    String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
    searchParameter = (searchParameter.contains("?") && !searchParameter.contains("origin=list")) ? searchParameter.replace("?", "?origin=list&") : searchParameter;
    searchParameter = (!searchParameter.contains("?") && !searchParameter.contains("origin=list")) ? searchParameter + "?origin=list" : searchParameter;
    thymeleafContext.setVariable("searchParameter", searchParameter);

    htmlContent = templateEngine.process("fragments/mainListeLODA", thymeleafContext);
    result.setContent(htmlContent);
    result.setFormData(new SearchLawForm(searchLawForm));

    return result;

  }

  @Override
  protected String getMyMenu() {
    return null;
  }

}
