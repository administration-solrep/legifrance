package fr.gouv.lf.www.list.controller.accords;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;

import fr.gouv.lf.commons.core.enums.facet.AccoFacet;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.AccoSort;
import fr.gouv.lf.www.form.SearchAccoForm;
import fr.gouv.lf.www.list.dto.JSONResult;
import fr.gouv.lf.www.search.dto.AccoResultContainerDTO;
import fr.gouv.lf.www.search.service.SearchService;
import fr.gouv.lf.www.shared.controller.AbstractController;
import fr.gouv.lf.www.utils.PagerUtils;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

@RestController
@Scope("session")
public class ListAccordsAjaxControllerImpl extends AbstractController
      implements ListAccordsAjaxController {

  @Autowired
  protected SpringTemplateEngine templateEngine;

  @Autowired
  protected SearchService searchService;

  @Override
  public JSONResult getAccordsResults(HttpServletRequest request, HttpServletResponse response) {
      response.setHeader("Content-Disposition", "attachment; filename=list.json");
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    initConstants(thymeleafContext);
      JSONResult result = new JSONResult();
      SearchAccoForm searchForm = new SearchAccoForm(request);
      String sortValue = DataValidationUtil.validateText(request.getParameter("sortValue"),
            Action.TEXT, "critère de tri");

      Map<Object, String> sortOptions = new LinkedHashMap<>();
      sortOptions.put(AccoSort.DATE_PUBLI_DESC, "result.sort.publicationanteChrono");
      sortOptions.put(AccoSort.DATE_PUBLI_ASC, "result.sort.publicationchrono");

      sortOptions.put(AccoSort.DATE_DESC, "result.sort.siganteChrono");
      sortOptions.put(AccoSort.DATE_ASC, "result.sort.sigchrono");

      searchForm.setSortOptions(sortOptions);

      searchForm.setSortValue(sortValue);

      Map<String, String[]> facettes = new HashMap<>();
      facettes.put(AccoFacet.SIGNATAIRE.getField(), searchForm.getSelectedFacetteSyndicat());
      facettes.put(AccoFacet.THEME.getField(), searchForm.getSelectedFacetTheme());

      String htmlContent = null;

      if (searchForm.getPageSize() * searchForm.getPage() < 10000) {
        AccoResultContainerDTO listeResult = searchService.searchAcco(searchForm, facettes);

        searchForm
              .updateFacetteSyndicat(listeResult.getFacets().get(AccoFacet.SIGNATAIRE.getField()));
        searchForm.updateFacetTheme(listeResult.getFacets().get(AccoFacet.THEME.getField()));

        PagerUtils.calculPage(thymeleafContext, listeResult.getTotalResultNumber(), searchForm);
        thymeleafContext.setVariable("nbResults", listeResult.getTotalResultNumber());
        thymeleafContext.setVariable("resultList", listeResult.getResults());
        thymeleafContext.setVariable("tooManyResult", false);

        result.setNbResult(listeResult.getTotalResultNumber());
      } else {
        thymeleafContext.setVariable("nbResults", 0);
        thymeleafContext.setVariable("tooManyResult", true);
      }
      thymeleafContext.setVariable("id", "acco");
      thymeleafContext.setVariable("searchAccoForm", searchForm);
      thymeleafContext.setVariable("tabForm", searchForm);
      thymeleafContext.setVariable("query", searchForm.getQuery());

      String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
      searchParameter = (searchParameter.contains("?") && !searchParameter.contains("origin=list"))?searchParameter.replace("?", "?origin=list&"):searchParameter;
      searchParameter = (!searchParameter.contains("?") && !searchParameter.contains("origin=list"))?searchParameter+"?origin=list":searchParameter;
      thymeleafContext.setVariable("searchParameter", searchParameter);

      htmlContent = templateEngine.process("fragments/mainListeAcco", thymeleafContext);
      result.setContent(htmlContent);
      result.setFormData(new SearchAccoForm(searchForm));

      return result;

  }

  @Override
  protected String getMyMenu() {
      return null;
  }

}
