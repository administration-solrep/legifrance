package fr.gouv.lf.www.search.controller.jorf;

import java.util.HashMap;
import java.util.Map;

import fr.gouv.lf.commons.core.search.enums.TypePagination;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.context.annotation.SessionScope;

import fr.gouv.lf.commons.core.enums.facet.JorfFacet;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.www.form.SearchJorfForm;
import fr.gouv.lf.www.search.base.SearchTab;
import fr.gouv.lf.www.search.controller.AbstractSearchController;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;
import fr.gouv.lf.www.shared.dto.SearchBase;
import fr.gouv.lf.www.utils.PagerUtils;

@Controller
@SessionScope
public class SearchJorfControllerImpl extends AbstractSearchController implements SearchJorfController {
  private static final String JO_RESULT_LIST_PARAM = "joResultList";

  @RequestMapping(value = "/search/jorf", method = RequestMethod.GET)
  @Override
  public String getJorfResults(HttpServletRequest request, Model model) {

    resetMenu(model);

    boolean advancedResult = DataValidationUtil.validateBool(request.getParameter("isAdvancedResult"));

    searchJorfForm = new SearchJorfForm(request, advancedResult);

    initSearch(searchJorfForm, model, SearchTab.JORF, request);
    String tabSelection = DataValidationUtil.validateText(request.getParameter(TAB_SELECTION), Action.TEXT,
        "tab sélectionnée");
    String searchField = DataValidationUtil.validateText(request.getParameter("searchField"), Action.TEXT,
        "champ de recherche");
    if (StringUtils.isBlank(searchField)) {
      model.addAttribute("searchField", TargetType.ALL);
    }
    if (StringUtils.isBlank(tabSelection)){
      model.addAttribute("selectedBase", SearchBase.JORF);
    }
    Map<String, String[]> facettes = new HashMap<>();

    // Conversion des facettes pour avoir la bonne clé
    // XXX : Data validation
    String[] natures = DataValidationUtil.validateText(request.getParameterValues(JorfFacet.NATURE.getName()),
        Action.TEXT);
    if (natures != null) {
      facettes.put(JorfFacet.NATURE.getField(), natures);
    }
    // XXX : Data validation
    String[] emetteurs = DataValidationUtil.validateText(request.getParameterValues(JorfFacet.EMETTEUR.getName()),
        Action.TEXT);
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
    // XXX : Data validation
    String[] autorites = DataValidationUtil.validateText(request.getParameterValues(JorfFacet.AUTORITE.getName()),
        Action.TEXT);
    if (autorites != null) {
      facettes.put(JorfFacet.AUTORITE.getField(), autorites);
    }

    //[ALM-781][|Mantis-12593] Ajout du nombre d'articles pour le JO suite à la recherche
    facettes.put(JorfFacet.ARTICLE_LEGAL_STATUS.getField(), new String[] {});
    ResultContainerDTO lstResults = null;

    if (searchJorfForm.getPage() * searchJorfForm.getPageSize() < 10000) {
      lstResults = searchService.searchJO(searchJorfForm, facettes);

      boolean resultUnSeulJorf = (lstResults!=null && lstResults.getTotalResultNumber()==1 && lstResults.getTypePagination().equals(TypePagination.ARTICLE));
      String champ = request.getParameter("searchField");
      if(resultUnSeulJorf && (StringUtils.isBlank(champ) || (StringUtils.isNotBlank(champ) && !champ.equals("TITLE")))){
        PagerUtils.calculPage(model, lstResults.getTotalArticleNumber(), searchJorfForm);
      } else {
        PagerUtils.calculPage(model, lstResults.getTotalResultNumber(), searchJorfForm);
      }

      // Mise à jour des données avec le retour de la réponse
      searchJorfForm.updateFacetEmetteur(lstResults.getFacets().get(JorfFacet.EMETTEUR.getField()));
      searchJorfForm.updateFacetNature(lstResults.getFacets().get(JorfFacet.NATURE.getField()));

      model.addAttribute(JO_RESULT_LIST_PARAM, lstResults.getResults());
      model.addAttribute(JO_RESULT_FACET_DATE_SIGNATURE, searchJorfForm.getDateSignature());
      model.addAttribute(JO_RESULT_FACET_DATE_PUBLICATION, searchJorfForm.getDatePublication());
      model.addAttribute(NB_JORF_RESULTS_AFFINER, lstResults.getTotalResultNumber());

      model.addAttribute(SearchTab.JORF.getResultListVarName(), lstResults.getResults());
      model.addAttribute(SearchTab.JORF.getResultFilterVarName(), lstResults.getTotalResultNumber());
      model.addAttribute(SearchTab.JORF.getResultNumberVarName(), lstResults.getTotalResultNumber());
      model.addAttribute(SearchTab.JORF.getResultNumberVarArticleName(), lstResults.getTotalArticleNumber());

      model.addAttribute("typePagination", lstResults.getTypePagination());
      model.addAttribute("tooManyResult", false);

      //[ALM-1116] Mantis 13506 : Gestion de la numérotation des résultats de recherche
          model.addAttribute("pageInfo", null);
      String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
          model.addAttribute("searchParameter", searchParameter);

    } else {
      searchJorfForm.setPage(0);
      searchJorfForm.setPageSize(0);
      lstResults = searchService.searchJO(searchJorfForm, facettes);
      model.addAttribute(SearchTab.JORF.getResultFilterVarName(), lstResults.getTotalResultNumber());
      model.addAttribute(SearchTab.JORF.getResultNumberVarName(), lstResults.getTotalResultNumber());
      model.addAttribute(SearchTab.JORF.getResultNumberVarArticleName(), lstResults.getTotalArticleNumber());

      model.addAttribute("typePagination", searchJorfForm.getTypePagination());
      model.addAttribute("tooManyResult", true);
    }
    model.addAttribute("searchField", request.getParameter("searchField"));
    model.addAttribute("tabForm", searchJorfForm);
    model.addAttribute("searchJorfForm", searchJorfForm);

    return RESULT_VIEW;
  }

}
