package fr.gouv.lf.www.search.controller.acco;

import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import org.thymeleaf.context.WebContext;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.gouv.lf.commons.core.enums.facet.AccoFacet;
import fr.gouv.lf.commons.core.util.LegifranceUrlUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.www.form.SearchAccoForm;
import fr.gouv.lf.www.search.base.SearchTab;
import fr.gouv.lf.www.search.controller.AbstractSearchController;
import fr.gouv.lf.www.search.dto.AccoResultContainerDTO;
import fr.gouv.lf.www.search.dto.JSONResult;
import fr.gouv.lf.www.suggestion.dto.SuggestionDTO;
import fr.gouv.lf.www.suggestion.service.SuggestionService;
import fr.gouv.lf.www.utils.PagerUtils;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

@RestController
public class SearchAccoAjaxControllerImpl extends AbstractSearchController
  implements SearchAccoAjaxController {

  @Autowired
  private SuggestionService suggestService;

  @Override
  public JSONResult getAccoResults(HttpServletRequest request, HttpServletResponse response) {
    response.setHeader("Content-Disposition", "attachment; filename=result.json");
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);
    JSONResult result = new JSONResult();

    searchAccoForm = new SearchAccoForm(request);

    initSearch(searchAccoForm, thymeleafContext, SearchTab.ACCO);

    AccoResultContainerDTO lstResults = null;
    String htmlContent = null;

    Map<String, String[]> facettes = new HashMap<>();
    facettes.put(AccoFacet.SIGNATAIRE.getField(),
      searchAccoForm.getSelectedFacetteSyndicat());
    facettes.put(AccoFacet.THEME.getField(),
      searchAccoForm.getSelectedFacetTheme());

    if (searchAccoForm.getPage() * searchAccoForm.getPageSize() < 10000) {
      lstResults = searchService.searchAcco(searchAccoForm, facettes);

      searchAccoForm.updateFacetteSyndicat(lstResults.getFacets().get(AccoFacet.SIGNATAIRE.getField()));
      searchAccoForm.updateFacetTheme(lstResults.getFacets().get(AccoFacet.THEME.getField()));

      PagerUtils.calculPage(thymeleafContext, lstResults.getTotalResultNumber(), searchAccoForm);
      // Mise à jour des données avec le retour de la réponse

      thymeleafContext.setVariable("nbResults", lstResults.getTotalResultNumber());
      thymeleafContext.setVariable("resultList", lstResults.getResults());
      thymeleafContext.setVariable("tooManyResult", false);

      result.setNbResult(lstResults.getTotalResultNumber());
    } else {
      searchAccoForm.setPage(0);
      searchAccoForm.setPageSize(0);
      lstResults = searchService.searchAcco(searchAccoForm, facettes);
      thymeleafContext.setVariable("nbResults", lstResults.getTotalResultNumber());
      thymeleafContext.setVariable("tooManyResult", true);
    }
    thymeleafContext.setVariable("id", "acco");
    thymeleafContext.setVariable(REQUETE, searchAccoForm.getQuery());
    thymeleafContext.setVariable("searchAccoForm", searchAccoForm);
    thymeleafContext.setVariable("tabForm", searchAccoForm);

    //[ALM-1116] Mantis 13506 : Gestion de la numérotation des résultats de recherche
    thymeleafContext.setVariable("pageInfo", null);

    String searchParameter = LegifranceUrlUtil.getAdressBarParameter(request.getParameterNames(), request.getParameterMap(), "", "");
    thymeleafContext.setVariable("searchParameter", searchParameter);

    htmlContent = templateEngine.process("fragments/mainContent", thymeleafContext);
    result.setContent(htmlContent);
    result.setFormData(new SearchAccoForm(searchAccoForm));

    return result;
  }

  @Override
  public String getSiret(HttpServletRequest request, HttpServletResponse response)
    throws JsonProcessingException, UnsupportedEncodingException {
    String inputValue = DataValidationUtil.validateText(
      StringUtils.trimToEmpty(request.getParameter("siret")), Action.TEXT, "");


    if (StringUtils.isNotBlank(inputValue)) {

      List<SuggestionDTO> lstSuggest = suggestService.getSiretSuggestion(inputValue);
      ObjectMapper mapper = new ObjectMapper();

      return mapper.writeValueAsString(lstSuggest);

    }

    return "{}";
  }

}
