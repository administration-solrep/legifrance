package fr.gouv.lf.www.search.controller.constit;

import java.util.Locale;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;

import fr.gouv.lf.commons.core.enums.facet.ConstitFacet;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.www.form.SearchConstitForm;
import fr.gouv.lf.www.search.base.SearchTab;
import fr.gouv.lf.www.search.controller.AbstractSearchController;
import fr.gouv.lf.www.search.dto.JSONResult;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;
import fr.gouv.lf.www.search.dto.SearchDTO;
import fr.gouv.lf.www.utils.PagerUtils;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

@RestController
@Scope("session")
public class SearchConstitAjaxControllerImpl extends AbstractSearchController implements SearchConstitAjaxController {

  @Override
  public JSONResult getConstitResults(HttpServletRequest request, HttpServletResponse response) {
    response.setHeader("Content-Disposition", "attachment; filename=result.json");
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    JSONResult result = new JSONResult();

    searchConstitForm = new SearchConstitForm(request);

    initSearch(searchConstitForm, thymeleafContext, SearchTab.CONSTIT);

    ResultContainerDTO lstResults = null;
    String htmlContent = null;

    if (searchConstitForm.getPage() * searchConstitForm.getPageSize() < 10000) {
      lstResults = searchService.searchConstitJuris(searchConstitForm,
        searchConstitForm.getAllSelectedFacetWithNameKey());

      searchConstitForm.updateFullFacet(
        lstResults.getFacets().get(ConstitFacet.SOLUTION_CONSTIT.getName()),
        ConstitFacet.SOLUTION_CONSTIT.getName());
      searchConstitForm.updateFullFacet(
        lstResults.getFacets().get(ConstitFacet.SOLUTION_ELECT.getName()),
        ConstitFacet.SOLUTION_ELECT.getName());
      searchConstitForm.updateFullFacet(
        lstResults.getFacets().get(ConstitFacet.SOLUTION_AUTRE.getName()),
        ConstitFacet.SOLUTION_AUTRE.getName());
      searchConstitForm.updateFullFacet(
        lstResults.getFacets().get(ConstitFacet.NATURE_AUTRE.getName()),
        ConstitFacet.NATURE_AUTRE.getName());
      searchConstitForm.updateFullFacet(
        lstResults.getFacets().get(ConstitFacet.NATURE_CONSTIT.getName()),
        ConstitFacet.NATURE_CONSTIT.getName());
      searchConstitForm.updateFullFacet(
        lstResults.getFacets().get(ConstitFacet.NATURE_ELCT.getName()),
        ConstitFacet.NATURE_ELCT.getName());
      searchConstitForm.updateFullFacet(
        lstResults.getFacets().get(ConstitFacet.NATURE_NORME_AUTRE.getName()),
        ConstitFacet.NATURE_NORME_AUTRE.getName());

      PagerUtils.calculPage(thymeleafContext, lstResults.getTotalResultNumber(), searchConstitForm);
      // Mise à jour des données avec le retour de la réponse

      thymeleafContext.setVariable("nbResults", lstResults.getTotalResultNumber());
      thymeleafContext.setVariable("resultList", lstResults.getResults());
      thymeleafContext.setVariable("tooManyResult", false);

      result.setNbResult(lstResults.getTotalResultNumber());
    } else {
      searchConstitForm.setPage(0);
      searchConstitForm.setPageSize(0);
      lstResults = searchService.searchConstitJuris(searchConstitForm,
        searchConstitForm.getAllSelectedFacetWithNameKey());
      thymeleafContext.setVariable("nbResults", lstResults.getTotalResultNumber());
      thymeleafContext.setVariable("tooManyResult", true);
    }

    thymeleafContext.setVariable("id", "constit");
    thymeleafContext.setVariable(REQUETE, searchConstitForm.getQuery());
    thymeleafContext.setVariable("searchConstitForm", searchConstitForm);
    thymeleafContext.setVariable("tabForm", searchConstitForm);

    //[ALM-1116] Mantis 13506 : Gestion de la numérotation des résultats de recherche
    SearchDTO pageInfo = new SearchDTO();
    pageInfo.setCurPage(searchConstitForm.getPage());
    pageInfo.setPageSize(searchConstitForm.getPageSize());
    thymeleafContext.setVariable("pageInfo", pageInfo);

    String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
    thymeleafContext.setVariable("searchParameter", searchParameter);

    htmlContent = templateEngine.process("fragments/mainContent", thymeleafContext);

    result.setContent(htmlContent);
    result.setFormData(new SearchConstitForm(searchConstitForm));

    return result;
  }

}
