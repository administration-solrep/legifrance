package fr.gouv.lf.www.suggestion.controller;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

import org.assertj.core.api.BDDAssertions;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.ui.Model;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;

import fr.gouv.lf.www.suggestion.dto.SuggestionDTO;
import fr.gouv.lf.www.suggestion.service.SuggestionService;

public class SuggestionControllerTest {
  private static final String QUERY_WITH_DATA = "test retour avec données";
  private static final String REVENU_MINIMUM_QUERY = "revenu minimum";
  private static final String SEARCH_URL = "/search/{endpoint}?query=";
  private static final String EMPTY_JSON = "{}";

  @Test
  public void shouldReturnEmptyJSON()
        throws JsonProcessingException, UnsupportedEncodingException {
      SuggestionControllerImpl controller = new SuggestionControllerImpl();
      MockHttpServletRequest request = new MockHttpServletRequest();

      request.addParameter("query", "revenu \" minimum\"");
      request.addParameter("tab_selection", "all");

      BDDAssertions.assertThat(controller.getSearchSuggestion(request, Mockito.mock(Model.class)))
            .asString().isNotBlank().isEqualTo(EMPTY_JSON);

      request.removeAllParameters();
      request.addParameter("query", "revenu %");
      request.addParameter("tab_selection", "all");
      BDDAssertions.assertThat(controller.getSearchSuggestion(request, Mockito.mock(Model.class)))
            .asString().isNotBlank().isEqualTo(EMPTY_JSON);

      request.removeAllParameters();
      request.addParameter("query", "revenu *");
      request.addParameter("tab_selection", "all");
      BDDAssertions.assertThat(controller.getSearchSuggestion(request, Mockito.mock(Model.class)))
            .asString().isNotBlank().isEqualTo(EMPTY_JSON);

      request.removeAllParameters();
      request.addParameter("query", "(revenu)");
      request.addParameter("tab_selection", "all");
      BDDAssertions.assertThat(controller.getSearchSuggestion(request, Mockito.mock(Model.class)))
            .asString().isNotBlank().isEqualTo(EMPTY_JSON);

      request.removeAllParameters();
      request.addParameter("query", "+revenu");
      request.addParameter("tab_selection", "all");
      BDDAssertions.assertThat(controller.getSearchSuggestion(request, Mockito.mock(Model.class)))
            .asString().isNotBlank().isEqualTo(EMPTY_JSON);

      request.removeAllParameters();
      request.addParameter("query", "{revenu}");
      request.addParameter("tab_selection", "all");
      BDDAssertions.assertThat(controller.getSearchSuggestion(request, Mockito.mock(Model.class)))
            .asString().isNotBlank().isEqualTo(EMPTY_JSON);
  }

  @Test
  public void shouldOfferSuggestion()
        throws JsonProcessingException, UnsupportedEncodingException {

      SuggestionControllerImpl controller = new SuggestionControllerImpl();
      SuggestionService service = Mockito.mock(SuggestionService.class);
      List<String> filter = Lists.newArrayList("all");
      boolean documentsDits = false;
      MockHttpServletRequest request = new MockHttpServletRequest();

      controller.setSuggestService(service);

      Mockito.when(service.getSearchSuggestion(REVENU_MINIMUM_QUERY, filter, documentsDits))
            .thenReturn(buildFakeEmptyAnswer());

      request.addParameter("query", REVENU_MINIMUM_QUERY);
      request.addParameter("tab_selection", "all");
      request.addParameter("searchField", "ALL");
      BDDAssertions.assertThat(controller.getSearchSuggestion(request, Mockito.mock(Model.class)))
            .asString().isNotBlank().isEqualTo(getJSONValue(buildFakeEmptyAnswer()));

      Mockito.when(service.getSearchSuggestion(QUERY_WITH_DATA, filter, documentsDits))
            .thenReturn(buildFakeAnswer(QUERY_WITH_DATA));

      List<SuggestionDTO> lstSuggestion = buildFakeAnswer(QUERY_WITH_DATA);

      request.removeAllParameters();
      request.addParameter("query", QUERY_WITH_DATA);
      request.addParameter("tab_selection", "all");
      BDDAssertions.assertThat(controller.getSearchSuggestion(request, Mockito.mock(Model.class)))
            .asString().isNotBlank().isEqualTo("{}");

      request.removeAllParameters();
      request.addParameter("query", QUERY_WITH_DATA);
      request.addParameter("tab_selection", "all");
      request.addParameter("searchField", "ALL");
      BDDAssertions.assertThat(controller.getSearchSuggestion(request, Mockito.mock(Model.class)))
            .asString().isNotBlank().isEqualTo(getJSONValue(lstSuggestion));

  }

  public List<SuggestionDTO> buildFakeEmptyAnswer() {
      return new ArrayList<>();
  }

  public List<SuggestionDTO> buildFakeAnswer(String query) throws UnsupportedEncodingException {
      SuggestionDTO titleSearch = new SuggestionDTO();
      SuggestionDTO articleSearch = new SuggestionDTO();

      titleSearch.setDisplayLabel("Décret machin bidule");
      titleSearch.setInputLabel("Décret machin bidule");
      titleSearch.setIcon("title2.svg");
      titleSearch.setValue(SEARCH_URL + query);

      articleSearch.setDisplayLabel("Loi 2015-990");
      articleSearch.setInputLabel("Loi 2015-990");
      articleSearch.setIcon("article2.svg");
      articleSearch.setValue(SEARCH_URL + "%22" + URLEncoder.encode(query, "UTF-8") + "%22");

      return Lists.newArrayList(titleSearch, articleSearch);
  }

  public String getJSONValue(List<SuggestionDTO> lstSuggest) throws JsonProcessingException {

      ObjectMapper mapper = new ObjectMapper();

      return mapper.writeValueAsString(lstSuggest);
  }

}
