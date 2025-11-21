package fr.gouv.lf.www.search.controller.jufi;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.collections.MapUtils;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;

import fr.gouv.lf.commons.core.enums.facet.JufiFacet;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.www.form.jufi.SearchJufiForm;
import fr.gouv.lf.www.search.base.SearchTab;
import fr.gouv.lf.www.search.controller.AbstractSearchController;
import fr.gouv.lf.www.search.dto.JSONResult;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;
import fr.gouv.lf.www.search.dto.SearchDTO;
import fr.gouv.lf.www.shared.dto.FacetDTO;
import fr.gouv.lf.www.utils.PagerUtils;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

/**
 * Controller utilise pour la mise a jour de la liste paginee des documents issus du fonds
 * "Jurisprudence financiere".
 *
 * @author Sopra-Steria.
 */
@RestController
@Scope("session")
public class SearchJufiAjaxControllerImpl extends AbstractSearchController implements SearchJufiAjaxController {

  @Override
  public JSONResult getJufiResults(HttpServletRequest request, HttpServletResponse response) {
    response.setHeader("Content-Disposition", "attachment; filename=result.json");
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    JSONResult result = new JSONResult();
    String htmlContent = null;

    // Initialisation du formulaire a partir des parametres de la requete HTTP.
    this.searchJufiForm = new SearchJufiForm(request);
      initSearch(this.searchJufiForm, thymeleafContext, SearchTab.JUFI);

      // Mise a jour des facettes a partir des elements saisis.
      Map<String, String[]> facettes = new HashMap<>();
      facettes.put(JufiFacet.PUBLICATION_RECUEIL.getField(),this.searchJufiForm.getSelectedFacetPublication());
      facettes.put(JufiFacet.JURIDICTION_NATURE.getField(), this.searchJufiForm.getSelectedFacetJuridiction());
    ResultContainerDTO resultContainerDTO = null;

      if(this.searchJufiForm.getPage() * this.searchJufiForm.getPageSize() < 10000) {
      // Recherche des documents de type "Jurisprudencne financiere".
      resultContainerDTO = this.searchService.searchJufi(this.searchJufiForm, facettes);
      // Calcul de la pagination.
      PagerUtils.calculPage(thymeleafContext, resultContainerDTO.getTotalResultNumber(), this.searchJufiForm);
      // Mise a jour des valeurs de facettes.
      Map<String, FacetDTO> resultFacets = resultContainerDTO.getFacets();
      if (MapUtils.isNotEmpty(resultFacets)) {
        this.searchJufiForm.updateFacetFromSearchResults(resultFacets.get(JufiFacet.PUBLICATION_RECUEIL.getField()), JufiFacet.PUBLICATION_RECUEIL.getName());
        this.searchJufiForm.updateFacetFromSearchResults(resultFacets.get(JufiFacet.JURIDICTION_NATURE.getField()), JufiFacet.JURIDICTION_NATURE.getName());
      }
      // Mise a jour de la vue.
      thymeleafContext.setVariable("nbResults", resultContainerDTO.getTotalResultNumber());
      thymeleafContext.setVariable("resultList", resultContainerDTO.getResults());
      thymeleafContext.setVariable("tooManyResult", false);
      result.setNbResult(resultContainerDTO.getTotalResultNumber());
      } else {
      this.searchJufiForm.setPage(0);
      this.searchJufiForm.setPageSize(0);
      resultContainerDTO = this.searchService.searchJufi(this.searchJufiForm, facettes);
      thymeleafContext.setVariable("nbResults", resultContainerDTO.getTotalResultNumber());
          thymeleafContext.setVariable("tooManyResult", true);
        }

    thymeleafContext.setVariable("id", "jufi");
    thymeleafContext.setVariable(REQUETE, this.searchJufiForm.getQuery());
    thymeleafContext.setVariable("searchJufiForm", this.searchJufiForm);
    thymeleafContext.setVariable("tabForm", this.searchJufiForm);

    //[ALM-1116] Mantis 13506 : Gestion de la numérotation des résultats de recherche
      SearchDTO pageInfo = new SearchDTO();
      pageInfo.setCurPage(searchJufiForm.getPage());
      pageInfo.setPageSize(searchJufiForm.getPageSize());
      thymeleafContext.setVariable("pageInfo", pageInfo);

    String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
      thymeleafContext.setVariable("searchParameter", searchParameter);

    htmlContent = this.templateEngine.process("fragments/mainContentJufi", thymeleafContext);
    result.setContent(htmlContent);
    result.setFormData(new SearchJufiForm(this.searchJufiForm));
    return result;
  }

}
