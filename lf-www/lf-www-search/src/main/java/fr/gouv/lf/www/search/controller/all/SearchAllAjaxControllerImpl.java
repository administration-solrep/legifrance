package fr.gouv.lf.www.search.controller.all;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;

import fr.gouv.lf.commons.core.enums.facet.AllFacet;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.www.form.SearchAllForm;
import fr.gouv.lf.www.search.base.SearchTab;
import fr.gouv.lf.www.search.controller.AbstractSearchController;
import fr.gouv.lf.www.search.dto.JSONResult;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;
import fr.gouv.lf.www.utils.PagerUtils;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

@RestController
@Scope("session")
public class SearchAllAjaxControllerImpl extends AbstractSearchController
  implements SearchAllAjaxController {

  @Autowired
  protected SearchAllForm searchAllForm;

  public JSONResult getAllAjaxResults(HttpServletRequest request, HttpServletResponse response) {
    response.setHeader("Content-Disposition", "attachment; filename=result.json");
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    JSONResult result = new JSONResult();

    searchAllForm = new SearchAllForm(request);

    initSearch(searchAllForm, thymeleafContext, SearchTab.ALL);

    ResultContainerDTO lstResults = null;
    String htmlContent = null;
    Map<String, String[]> facettes = new HashMap<>();
    facettes.put(AllFacet.FOND.getField(), searchAllForm.getSelectedFacetFond());

    if (searchAllForm.getPage() * searchAllForm.getPageSize() < 10000) {
      lstResults = searchService.searchAll(searchAllForm, facettes);
      searchAllForm.updateFacetFond(lstResults.getFacets().get(AllFacet.FOND.getName()));

      PagerUtils.calculPage(thymeleafContext, lstResults.getTotalResultNumber(), searchAllForm);
      // Mise à jour des données avec le retour de la réponse

      thymeleafContext.setVariable("nbResults", lstResults.getTotalResultNumber());
      thymeleafContext.setVariable("resultList", lstResults.getResults());
      thymeleafContext.setVariable("tooManyResult", false);

      result.setNbResult(lstResults.getTotalResultNumber());
    } else {
      searchAllForm.setPage(0);
      searchAllForm.setPageSize(0);
      lstResults = searchService.searchAll(searchAllForm, facettes);
      thymeleafContext.setVariable("nbResults", lstResults.getTotalResultNumber());
      thymeleafContext.setVariable("tooManyResult", true);
    }

    thymeleafContext.setVariable("id", "all");
    thymeleafContext.setVariable(REQUETE, searchAllForm.getQuery());
    thymeleafContext.setVariable("searchAllForm", searchAllForm);
    thymeleafContext.setVariable("tabForm", searchAllForm);

    //[ALM-1116] Mantis 13506 : Gestion de la numérotation des résultats de recherche
    thymeleafContext.setVariable("pageInfo", null);

    String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
    thymeleafContext.setVariable("searchParameter", searchParameter);

    htmlContent = templateEngine.process("fragments/mainContent", thymeleafContext);
    result.setContent(htmlContent);
    result.setFormData(new SearchAllForm(searchAllForm));

    return result;
  }

}
