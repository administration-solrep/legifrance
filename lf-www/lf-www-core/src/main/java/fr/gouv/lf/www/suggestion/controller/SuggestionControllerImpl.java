package fr.gouv.lf.www.suggestion.controller;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.www.suggestion.dto.SuggestionDTO;
import fr.gouv.lf.www.suggestion.service.SuggestionService;

@Controller
public class SuggestionControllerImpl implements SuggestionController {

  private static final String FORBIDDEN_CHAR = "+\"()%*{}";
  private static final String AUTHORIZED_FIELD = "ALL TITLE";

  @Autowired
  private SuggestionService suggestService;

  @Override
  public String getSearchSuggestion(HttpServletRequest request, Model model)
        throws JsonProcessingException, UnsupportedEncodingException {
      // XXX : Data validation
      String inputValue = DataValidationUtil.validateText(
            StringUtils.trimToEmpty(request.getParameter("query")), Action.TEXT, "requête");
      String field = DataValidationUtil.validateText(request.getParameter("searchField"),
            Action.TEXT, "champ de recherche");
      List<String> selectTabs = Arrays.asList(DataValidationUtil
            .validateText(request.getParameterValues("tab_selection"), Action.TEXT));

      boolean correctField = StringUtils.isNotBlank(field) && AUTHORIZED_FIELD.contains(field);

      if (StringUtils.isNotBlank(inputValue) && !StringUtils.containsAny(inputValue, FORBIDDEN_CHAR)
            && correctField) {

        List<SuggestionDTO> lstSuggest = new ArrayList<>();
        if(request.getParameter("searchField").equals("ALL") && (selectTabs.contains("jorf")
                                                                    || selectTabs.contains("lawarticledecree")
                                                                    || selectTabs.contains("all"))) {
            lstSuggest = suggestService.getSearchSuggestion(inputValue,
                    selectTabs, true);
        }else {
            lstSuggest = suggestService.getSearchSuggestion(inputValue,
                    selectTabs, false);
        }

        ObjectMapper mapper = new ObjectMapper();

        return mapper.writeValueAsString(lstSuggest);

      }

      return "{}";
  }

  @Override
  public String getSearchSuggestionPdc(HttpServletRequest request, Model model) throws JsonProcessingException, UnsupportedEncodingException {
      // XXX : Data validation
      String inputValue = DataValidationUtil.validateText(
              StringUtils.trimToEmpty(request.getParameter("pdcSearchArbo")), Action.TEXT, "requête");
      String fond = DataValidationUtil.validateText(request.getParameter("tab_selection"),
              Action.TEXT, "fond de recherche");
      String origin = DataValidationUtil.validateText(
              StringUtils.trimToEmpty(request.getParameter("origin")), Action.TEXT, "origine");

      if (StringUtils.isNotBlank(inputValue) && !StringUtils.containsAny(inputValue, FORBIDDEN_CHAR)) {
        List<SuggestionDTO> lstSuggest = suggestService.getPdcSuggestion(inputValue, fond, origin);

        ObjectMapper mapper = new ObjectMapper();
        return mapper.writeValueAsString(lstSuggest);
      }
      return "{}";
  }

  protected void setSuggestService(SuggestionService service) {
      suggestService = service;
  }

}
