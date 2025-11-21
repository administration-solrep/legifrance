package fr.gouv.lf.www.search.controller.cnil;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;

import fr.gouv.lf.commons.core.enums.facet.CnilFacet;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.www.form.SearchCnilForm;
import fr.gouv.lf.www.search.base.SearchTab;
import fr.gouv.lf.www.search.controller.AbstractSearchController;
import fr.gouv.lf.www.search.dto.JSONResult;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;
import fr.gouv.lf.www.utils.PagerUtils;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

/**
 * Controller responsable de la gestion de la mise a jour des results de recherche des documents CNIL.
 *
 * @author Sopra-Steria.
 */
@RestController
//@Scope("session")
public class SearchCnilAjaxControllerImpl extends AbstractSearchController implements SearchCnilAjaxController {

  @Override
  public JSONResult getCnilResults(HttpServletRequest request, HttpServletResponse response) {
    response.setHeader("Content-Disposition", "attachment; filename=result.json");
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    ResultContainerDTO results = null;
    String htmlContent = null;
    JSONResult result = new JSONResult();

    // Initialisation du formulaire avec les parametres de la requete HTTP.
    this.searchCnilForm = new SearchCnilForm(request);
    initSearch(this.searchCnilForm, thymeleafContext, SearchTab.CNIL);

    // Mise a jour des facettes a partir des elements selectionnes.
    Map<String, String[]> facettes = new HashMap<>();
    facettes.put(CnilFacet.TYPE.getField(), this.searchCnilForm.getSelectedFacetNature());
    facettes.put(CnilFacet.NATURE_DELIB.getField(), this.searchCnilForm.getSelectedFacetNatureDelib());

    if (this.searchCnilForm.getPage() * this.searchCnilForm.getPageSize() < 10000) {
      // Recherche des documents CNILs.
      results = this.searchService.searchCNIL(this.searchCnilForm, facettes);

      // Mise a jour des facettes avec les resultats extraits.
      this.searchCnilForm.updateFacetFromSearchResults(results.getFacets().get(CnilFacet.NATURE_DELIB.getField()), CnilFacet.NATURE_DELIB.getName());
      this.searchCnilForm.updateFacetFromSearchResults(results.getFacets().get(CnilFacet.TYPE.getField()), CnilFacet.TYPE.getName());

      // Calcul de la pagination.
      PagerUtils.calculPage(thymeleafContext, results.getTotalResultNumber(), this.searchCnilForm);

      // Mise à jour des données avec le retour de la réponse
      thymeleafContext.setVariable("nbResults", results.getTotalResultNumber());
      thymeleafContext.setVariable("resultList", results.getResults());
      thymeleafContext.setVariable("tooManyResult", false);

      result.setNbResult(results.getTotalResultNumber());
    } else {
      this.searchCnilForm.setPage(0);
      this.searchCnilForm.setPageSize(0);
      results = this.searchService.searchCNIL(this.searchCnilForm, facettes);
      thymeleafContext.setVariable("nbResults", results.getTotalResultNumber());
      thymeleafContext.setVariable("tooManyResult", true);
    }

    thymeleafContext.setVariable("id", "cnil");
    thymeleafContext.setVariable(REQUETE, this.searchCnilForm.getQuery());
    thymeleafContext.setVariable("searchCodeForm", this.searchCnilForm);
    thymeleafContext.setVariable("tabForm", this.searchCnilForm);

    //[ALM-1116] Mantis 13506 : Gestion de la numérotation des résultats de recherche
    thymeleafContext.setVariable("pageInfo", null);

    String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
    thymeleafContext.setVariable("searchParameter", searchParameter);

    htmlContent = this.templateEngine.process("fragments/mainContent", thymeleafContext);
    result.setContent(htmlContent);
    result.setFormData(new SearchCnilForm(this.searchCnilForm));

    return result;
  }

}
