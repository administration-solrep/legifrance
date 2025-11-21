package fr.gouv.lf.www.list.controller.circ;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;

import fr.gouv.lf.commons.core.enums.facet.CircFacet;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.commons.impl.enums.sort.CircSort;
import fr.gouv.lf.www.form.SearchCircForm;
import fr.gouv.lf.www.list.dto.JSONResult;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;
import fr.gouv.lf.www.search.service.SearchService;
import fr.gouv.lf.www.shared.controller.AbstractController;
import fr.gouv.lf.www.utils.PagerUtils;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

@RestController
@Scope("session")
public class ListCircAjaxControllerImpl extends AbstractController implements ListCircAjaxController {

  @Autowired
  protected SpringTemplateEngine templateEngine;

  @Autowired
  protected SearchService searchService;

  @Override
  public JSONResult getCircResults(HttpServletRequest request, HttpServletResponse response) {
    response.setHeader("Content-Disposition", "attachment; filename=list.json");
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    initConstants(thymeleafContext);
    JSONResult result = new JSONResult();
    SearchCircForm searchCircForm = new SearchCircForm(request);
    Map<Object, String> sortOptions = new TreeMap<>();

    sortOptions.put(CircSort.SIGNATURE_DATE_DESC, "result.sort.siganteChrono");
    sortOptions.put(CircSort.SIGNATURE_DATE_ASC, "result.sort.sigchrono");
    sortOptions.put(CircSort.PUBLI_DATE_DESC, "result.sort.publianteChrono");
    sortOptions.put(CircSort.PUBLI_DATE_ASC, "result.sort.publichrono");
    searchCircForm.setSortOptions(sortOptions);


    String htmlContent = null;

    Map<String, String[]> facettes = new HashMap<>();
    facettes.put(CircFacet.DOMAINE.getField(), searchCircForm.getSelectedFacetDomaine());
    facettes.put(CircFacet.MIN_CONCERNE.getField(), searchCircForm.getSelectedFacetMinConcerne());
    facettes.put(CircFacet.MIN_DEPOSANT.getField(), searchCircForm.getSelectedFacetMinDeposant());
    facettes.put(CircFacet.MOTS_CLEFS.getField(), searchCircForm.getSelectedFacetMotsClefs());
    facettes.put(CircFacet.OPPOSABILITE.getField(), searchCircForm.getSelectedFacetOpposabilite());

    if (searchCircForm.getPageSize() * searchCircForm.getPage() < 10000) {
      ResultContainerDTO listeResult = searchService.searchCirc(searchCircForm, facettes);

      searchCircForm
        .updateFacetDomaine(listeResult.getFacets().get(CircFacet.DOMAINE.getField()));
      searchCircForm.updateFacetMinConcerne(
        listeResult.getFacets().get(CircFacet.MIN_CONCERNE.getField()));
      searchCircForm
        .updateFacetMinDepo(listeResult.getFacets().get(CircFacet.MIN_DEPOSANT.getField()));
      searchCircForm
        .updateFacetMotsCle(listeResult.getFacets().get(CircFacet.MOTS_CLEFS.getField()));
      searchCircForm
        .updateFacetOpposabilite(listeResult.getFacets().get(CircFacet.OPPOSABILITE.getField()));

      PagerUtils.calculPage(thymeleafContext, listeResult.getTotalResultNumber(),
        searchCircForm);

      thymeleafContext.setVariable("nbResults", listeResult.getTotalResultNumber());
      thymeleafContext.setVariable("resultList", listeResult.getResults());
      thymeleafContext.setVariable("tooManyResult", false);

      result.setNbResult(listeResult.getTotalResultNumber());
    } else {
      thymeleafContext.setVariable("nbResults", 0);
      thymeleafContext.setVariable("tooManyResult", true);
    }
    thymeleafContext.setVariable("id", "circ");
    thymeleafContext.setVariable("searchCircForm", searchCircForm);
    thymeleafContext.setVariable("tabForm", searchCircForm);
    thymeleafContext.setVariable("query", searchCircForm.getQuery());

    String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
    searchParameter = (searchParameter.contains("?") && !searchParameter.contains("origin=list")) ? searchParameter.replace("?", "?origin=list&") : searchParameter;
    searchParameter = (!searchParameter.contains("?") && !searchParameter.contains("origin=list")) ? searchParameter + "?origin=list" : searchParameter;
    thymeleafContext.setVariable("searchParameter", searchParameter);

    htmlContent = templateEngine.process("fragments/mainListeCirc", thymeleafContext);

    result.setContent(htmlContent);
    result.setFormData(new SearchCircForm(searchCircForm));

    return result;

  }

  @Override
  protected String getMyMenu() {
    return null;
  }

}
