package fr.gouv.lf.www.search.controller.jorf;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import fr.gouv.lf.commons.core.search.enums.TypePagination;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Scope;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;

import fr.gouv.lf.commons.core.enums.facet.JorfFacet;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.www.form.SearchJorfForm;
import fr.gouv.lf.www.search.base.SearchTab;
import fr.gouv.lf.www.search.base.TabSelected;
import fr.gouv.lf.www.search.controller.AbstractSearchController;
import fr.gouv.lf.www.search.dto.JSONResult;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;
import fr.gouv.lf.www.utils.PagerUtils;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

@RestController
@Scope("session")
public class SearchJorfAjaxControllerImpl extends AbstractSearchController implements SearchJorfAjaxController {

  @Override
  public JSONResult getJorfResults(HttpServletRequest request, HttpServletResponse response) {
    response.setHeader("Content-Disposition", "attachment; filename=result.json");
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    JSONResult result = new JSONResult();

    boolean advancedResult = DataValidationUtil
      .validateBool(request.getParameter("isAdvancedResult"));

    searchJorfForm = new SearchJorfForm(request, advancedResult);

    initSearch(searchJorfForm, thymeleafContext, SearchTab.JORF);
    Map<String, String[]> facettes = new HashMap<>();
    String htmlContent = null;

    // Conversion des facettes pour avoir la bonne clé
    // XXX : Data validation
    String[] natures = DataValidationUtil
      .validateText(request.getParameterValues(JorfFacet.NATURE.getName()), Action.TEXT);
    if (natures != null) {
      facettes.put(JorfFacet.NATURE.getField(), natures);
    }
    // XXX : Data validation
    String[] emetteurs = DataValidationUtil
      .validateText(request.getParameterValues(JorfFacet.EMETTEUR.getName()), Action.TEXT);
    if (emetteurs != null) {
      facettes.put(JorfFacet.EMETTEUR.getField(), emetteurs);
    }
    // XXX : Data validation
    String[] delegations = DataValidationUtil
      .validateText(request.getParameterValues(JorfFacet.DELEGATION.getName()), Action.TEXT);
    if (delegations != null) {
      facettes.put(JorfFacet.DELEGATION.getField(), delegations);
    }
    // XXX : Data validation
    String[] decorations = DataValidationUtil
      .validateText(request.getParameterValues(JorfFacet.DECORATION.getName()), Action.TEXT);
    if (decorations != null) {
      facettes.put(JorfFacet.DECORATION.getField(), decorations);
    }

    //[ALM-781][|Mantis-12593] Ajout du nombre d'articles pour le JO suite à la recherche
    facettes.put(JorfFacet.ARTICLE_LEGAL_STATUS.getField(), new String[]{});
    ResultContainerDTO lstResults = null;
    if (searchJorfForm.getPage() * searchJorfForm.getPageSize() < 10000) {
      lstResults = searchService.searchJO(searchJorfForm, facettes);

      // Mise à jour des données avec le retour de la réponse
      searchJorfForm
        .updateFacetEmetteur(lstResults.getFacets().get(JorfFacet.EMETTEUR.getField()));
      searchJorfForm.updateFacetNature(lstResults.getFacets().get(JorfFacet.NATURE.getField()));

      boolean resultUnSeulJorf = (lstResults != null && lstResults.getTotalResultNumber() == 1 && lstResults.getTypePagination().equals(TypePagination.ARTICLE));
      String champ = request.getParameter("searchField");
      if (resultUnSeulJorf && (StringUtils.isBlank(champ) || (StringUtils.isNotBlank(champ) && !champ.equals("TITLE")))) {
        PagerUtils.calculPage(thymeleafContext, lstResults.getTotalArticleNumber(), searchJorfForm);
      } else {
        PagerUtils.calculPage(thymeleafContext, lstResults.getTotalResultNumber(), searchJorfForm);
      }

      thymeleafContext.setVariable("nbResults", lstResults.getTotalResultNumber());
      thymeleafContext.setVariable("resultList", lstResults.getResults());
      thymeleafContext.setVariable("nbResultsArti", lstResults.getTotalArticleNumber());
      thymeleafContext.setVariable("datePublication", searchJorfForm.getDatePublication());
      thymeleafContext.setVariable("dateSignature", searchJorfForm.getDatePublication());
      thymeleafContext.setVariable("typePagination", lstResults.getTypePagination());
      thymeleafContext.setVariable("tooManyResult", false);

      result.setNbResult(lstResults.getTotalResultNumber());
    } else {
      searchJorfForm.setPage(0);
      searchJorfForm.setPageSize(0);
      lstResults = searchService.searchJO(searchJorfForm, facettes);
      thymeleafContext.setVariable("nbResults", lstResults.getTotalResultNumber());
      thymeleafContext.setVariable("nbResultsArti", lstResults.getTotalArticleNumber());
      thymeleafContext.setVariable("tooManyResult", true);
      thymeleafContext.setVariable("typePagination", searchJorfForm.getTypePagination());
    }

    thymeleafContext.setVariable("id", "jorf");
    thymeleafContext.setVariable(REQUETE, searchJorfForm.getQuery());
    thymeleafContext.setVariable("searchJorfForm", searchJorfForm);
    thymeleafContext.setVariable("tabForm", searchJorfForm);
    thymeleafContext.setVariable(TAB_SELECTED, TabSelected.JORF);

    //[ALM-1116] Mantis 13506 : Gestion de la numérotation des résultats de recherche
    thymeleafContext.setVariable("pageInfo", null);

    thymeleafContext.setVariable("searchField", request.getParameter("searchField"));
    String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
    thymeleafContext.setVariable("searchParameter", searchParameter);

    htmlContent = templateEngine.process("fragments/mainContentJO", thymeleafContext);
    result.setContent(htmlContent);
    result.setFormData(new SearchJorfForm(searchJorfForm));

    return result;
  }

}
