package fr.gouv.lf.www.search.controller.kali;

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

import fr.gouv.lf.commons.core.enums.facet.KaliFacet;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.www.form.SearchKaliForm;
import fr.gouv.lf.www.search.base.SearchTab;
import fr.gouv.lf.www.search.controller.AbstractSearchController;
import fr.gouv.lf.www.search.dto.JSONResult;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;
import fr.gouv.lf.www.search.util.SearchUtil;
import fr.gouv.lf.www.utils.PagerUtils;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

@RestController
@Scope("session")
public class SearchKaliAjaxControllerImpl extends AbstractSearchController implements SearchKaliAjaxController {

  @Override
  public JSONResult getKaliResults(HttpServletRequest request, HttpServletResponse response) {
    response.setHeader("Content-Disposition", "attachment; filename=result.json");
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    JSONResult result = new JSONResult();
    String htmlContent = null;

    searchKaliForm = new SearchKaliForm(request);

    Map<String, String[]> facettes = new HashMap<>();
    facettes.put(KaliFacet.ACTIVITE.getName(), searchKaliForm.getSelectedFacetteActivite());
    facettes.put(KaliFacet.ARTICLE_LEGAL_STATUS.getName(), searchKaliForm.getSelectedFacetteEtatArticles());
    facettes.put(KaliFacet.LEGAL_STATUS.getName(), searchKaliForm.getSelectedFacetteEtat());
    facettes.put(KaliFacet.ARTICLE_QUESTION_USUELLE.getName(), searchKaliForm.getSelectedFacetteQuestUsuelle());
    facettes.put(KaliFacet.NATURE_TEXTE_CITE.getName(), searchKaliForm.getSelectedFacetteNatureTexteCite());
    facettes.put(KaliFacet.NOM_CODE_CITE.getName(), searchKaliForm.getSelectedFacetteNomCodeCite());
    facettes.put(KaliFacet.TEXTE_BASE.getName(), searchKaliForm.getSelectedFacetteTexteBase());

    initSearch(searchKaliForm, thymeleafContext, SearchTab.KALI);

    ResultContainerDTO lstResults = null;

    if (searchKaliForm.getPage() * searchKaliForm.getPageSize() < 10000) {
      lstResults = searchService.searchBranchAgreemt(searchKaliForm, facettes);

      searchKaliForm.updateFacetActivite(lstResults.getFacets().get(KaliFacet.ACTIVITE.getName()));
      searchKaliForm.updateFacetEtatArticle(lstResults.getFacets().get(KaliFacet.ARTICLE_LEGAL_STATUS.getName()));
      searchKaliForm.updateFacetEtat(lstResults.getFacets().get(KaliFacet.LEGAL_STATUS.getName()));
      searchKaliForm.updateFacetQuestUsuelle(
        lstResults.getFacets().get(KaliFacet.ARTICLE_QUESTION_USUELLE.getName()));

      searchKaliForm.updateFacetTexteBase(lstResults.getFacets().get(KaliFacet.TEXTE_BASE.getName()));

      // Setter la valeur du nombre total d'articles, lorsque des etats sont selectionnés au prealable
      if (searchKaliForm.getSelectedFacetteEtatArticles().length > 0) {
        SearchUtil.countNbArticles(searchKaliForm.getSelectedFacetteEtatArticles(), lstResults, KaliFacet.ARTICLE_LEGAL_STATUS.getName());
      }

      if (StringUtils.isNotBlank(searchKaliForm.getIdKaliCont())
        && lstResults.getResults() != null && !lstResults.getResults().isEmpty()) {
        searchKaliForm.addAdvancedKaliCont(
          lstResults.getResults().getFirst().getTitles().getFirst().getTitle(),
          searchKaliForm.getIdKaliCont());
      }

      boolean resultUnSeulKali = lstResults.getTotalResultNumber() == 1 && lstResults.getTypePagination().equals(TypePagination.ARTICLE);
      String champ = request.getParameter("searchField");
      if (resultUnSeulKali && (StringUtils.isBlank(champ) || (StringUtils.isNotBlank(champ) && !champ.equals("TITLE")))) {
        PagerUtils.calculPage(thymeleafContext, lstResults.getTotalArticleNumber(), searchKaliForm);
      } else {
        PagerUtils.calculPage(thymeleafContext, lstResults.getTotalResultNumber(), searchKaliForm);
      }

      // Setter la valeur du nombre total de texte, lorsque des etats par nature sont selectionnés au prealable
      SearchUtil.countNbTextesByEtatJuridique(searchKaliForm.getSelectedFacetteEtat(), lstResults, KaliFacet.LEGAL_STATUS.getName());

      // Mise à jour des données avec le retour de la réponse

      thymeleafContext.setVariable("nbResults", lstResults.getTotalResultNumber());
      thymeleafContext.setVariable("resultList", lstResults.getResults());
      thymeleafContext.setVariable("typePagination", lstResults.getTypePagination());
      thymeleafContext.setVariable("tooManyResult", false);
      thymeleafContext.setVariable("nbResultsArti", lstResults.getTotalArticleNumber());
      result.setNbResult(lstResults.getTotalResultNumber());
    } else {
      searchKaliForm.setPage(0);
      searchKaliForm.setPageSize(0);
      lstResults = searchService.searchBranchAgreemt(searchKaliForm, facettes);
      if (searchKaliForm.getSelectedFacetteEtatArticles().length > 0) {
        SearchUtil.countNbArticles(searchKaliForm.getSelectedFacetteEtatArticles(), lstResults, KaliFacet.ARTICLE_LEGAL_STATUS.getName());
      }
      thymeleafContext.setVariable("typePagination", searchKaliForm.getTypePagination());
      thymeleafContext.setVariable("nbResults", lstResults.getTotalResultNumber());
      thymeleafContext.setVariable("nbResultsArti", lstResults.getTotalArticleNumber());
      thymeleafContext.setVariable("tooManyResult", true);
    }

    thymeleafContext.setVariable("id", "kali");
    thymeleafContext.setVariable(REQUETE, searchKaliForm.getQuery());
    thymeleafContext.setVariable("searchKaliForm", searchKaliForm);
    thymeleafContext.setVariable("tabForm", searchKaliForm);
    thymeleafContext.setVariable("searchField", request.getParameter("searchField"));

    //[ALM-1116] Mantis 13506 : Gestion de la numérotation des résultats de recherche
    thymeleafContext.setVariable("pageInfo", null);

    String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
    thymeleafContext.setVariable("searchParameter", searchParameter);

    htmlContent = templateEngine.process("fragments/mainContent", thymeleafContext);
    result.setContent(htmlContent);
    result.setFormData(new SearchKaliForm(searchKaliForm));

    return result;
  }

}
