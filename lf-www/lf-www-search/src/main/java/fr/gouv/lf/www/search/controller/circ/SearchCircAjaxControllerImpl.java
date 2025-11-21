package fr.gouv.lf.www.search.controller.circ;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;

import fr.gouv.lf.commons.core.enums.facet.CircFacet;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.www.form.SearchCircForm;
import fr.gouv.lf.www.search.base.SearchTab;
import fr.gouv.lf.www.search.controller.AbstractSearchController;
import fr.gouv.lf.www.search.dto.JSONResult;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;
import fr.gouv.lf.www.utils.PagerUtils;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

@RestController
@Scope("session")
public class SearchCircAjaxControllerImpl extends AbstractSearchController implements SearchCircAjaxController {

  @Override
  public JSONResult getCircResults(HttpServletRequest request, HttpServletResponse response) {
    response.setHeader("Content-Disposition", "attachment; filename=result.json");
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    JSONResult result = new JSONResult();

    searchCircForm = new SearchCircForm(request);

    initSearch(searchCircForm, thymeleafContext, SearchTab.CIRC);

    ResultContainerDTO lstResults = null;
    String htmlContent = null;

    Map<String, String[]> facettes = new HashMap<>();
    facettes.put(CircFacet.DOMAINE.getField(),
      searchCircForm.getSelectedFacetDomaine());
    facettes.put(CircFacet.MIN_CONCERNE.getField(),
      searchCircForm.getSelectedFacetMinConcerne());
    facettes.put(CircFacet.MIN_DEPOSANT.getField(),
      searchCircForm.getSelectedFacetMinDeposant());
    facettes.put(CircFacet.MOTS_CLEFS.getField(),
      searchCircForm.getSelectedFacetMotsClefs());
    facettes.put(CircFacet.OPPOSABILITE.getField(),
      searchCircForm.getSelectedFacetOpposabilite());

    if (searchCircForm.getPage() * searchCircForm.getPageSize() < 10000) {
      lstResults = searchService.searchCirc(searchCircForm, facettes);

      searchCircForm.updateFacetDomaine(lstResults.getFacets().get(CircFacet.DOMAINE.getField()));
      searchCircForm.updateFacetMinConcerne(lstResults.getFacets().get(CircFacet.MIN_CONCERNE.getField()));
      searchCircForm.updateFacetMinDepo(lstResults.getFacets().get(CircFacet.MIN_DEPOSANT.getField()));
      searchCircForm.updateFacetMotsCle(lstResults.getFacets().get(CircFacet.MOTS_CLEFS.getField()));
      searchCircForm.updateFacetOpposabilite(lstResults.getFacets().get(CircFacet.OPPOSABILITE.getField()));

      PagerUtils.calculPage(thymeleafContext, lstResults.getTotalResultNumber(), searchCircForm);
      // Mise à jour des données avec le retour de la réponse

      thymeleafContext.setVariable("nbResults", lstResults.getTotalResultNumber());
      thymeleafContext.setVariable("resultList", lstResults.getResults());
      thymeleafContext.setVariable("tooManyResult", false);

      result.setNbResult(lstResults.getTotalResultNumber());
    } else {
      searchCircForm.setPage(0);
      searchCircForm.setPageSize(0);
      lstResults = searchService.searchCirc(searchCircForm, facettes);
      thymeleafContext.setVariable("nbResults", lstResults.getTotalResultNumber());
      thymeleafContext.setVariable("tooManyResult", true);
    }

    thymeleafContext.setVariable("id", "circ");
    thymeleafContext.setVariable(REQUETE, searchCircForm.getQuery());
    thymeleafContext.setVariable("searchCircForm", searchCircForm);
    thymeleafContext.setVariable("tabForm", searchCircForm);

    //[ALM-1116] Mantis 13506 : Gestion de la numérotation des résultats de recherche
    thymeleafContext.setVariable("pageInfo", null);

    String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
    thymeleafContext.setVariable("searchParameter", searchParameter);

    htmlContent = templateEngine.process("fragments/mainContent", thymeleafContext);
    result.setContent(htmlContent);
    result.setFormData(new SearchCircForm(searchCircForm));

    return result;
  }

}
