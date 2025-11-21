package fr.gouv.lf.engine.service;

import fr.gouv.lf.engine.api.model.request.suggest.SuggestPdcRequest;
import fr.gouv.lf.engine.api.model.response.suggest.SuggestValue;
import fr.gouv.lf.engine.factory.suggest.*;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;

import org.springframework.stereotype.Service;

import fr.gouv.lf.commons.impl.enums.filter.SupplyFilter;
import fr.gouv.lf.engine.api.model.request.suggest.SuggestRequest;
import fr.gouv.lf.engine.api.model.request.suggest.SuggestSupplyRequest;
import fr.gouv.lf.engine.api.model.response.suggest.SuggestResponse;
import fr.gouv.lf.engine.api.model.response.suggest.acco.SuggestAccoResponse;

import java.util.*;

@Service
public class SuggestService extends ElasticService {

  public SuggestResponse suggest(SuggestSupplyRequest request) {
      SearchRequest.Builder srbTitleSuggest = TitleSuggestFactory.getInstance().build(request);
      SearchResponse<Object> responseTitle = serviceGeneral.executeSearch(srbTitleSuggest.build(), Object.class);
      SuggestResponse titleSuggest = TitleSuggestFactory.getInstance().transform(responseTitle);
      SuggestResponse sectionSuggest = new SuggestResponse();
      SuggestResponse articleSuggest = new SuggestResponse();
      SuggestResponse documentsDitsSuggest = new SuggestResponse();

      if (request.getSupplies() == null || request.getSupplies().isEmpty()
            || request.getSupplies().contains(SupplyFilter.ALL_SUGGEST)
            || request.getSupplies().contains(SupplyFilter.KALI_TEXT)
            || request.getSupplies().contains(SupplyFilter.JORF_SUGGEST)
            || request.getSupplies().contains(SupplyFilter.LODA_RELEASE_DATE_SUGGEST)
            || request.getSupplies().contains(SupplyFilter.CODE_RELEASE_DATE_SUGGEST)) {
        SearchRequest.Builder srbSectionSuggest = SectionSuggestFactory.getInstance().build(request);
        SearchResponse<Object> responseSection = serviceGeneral.executeSearch(srbSectionSuggest.build(), Object.class);
        sectionSuggest = SectionSuggestFactory.getInstance().transform(responseSection, request.getSearchText());

        SearchRequest.Builder srbArticleSuggest = ArticleSuggestFactory.getInstance().build(request);
        SearchResponse<Object> responseArticle = serviceGeneral.executeSearch(srbArticleSuggest.build(), Object.class);
        articleSuggest = ArticleSuggestFactory.getInstance().transform(responseArticle);

        if (request.getDocumentsDits()){
            SearchRequest.Builder srbDocumentsDitsSuggest = DocumentsDitsSuggestFactory.getInstance().build(request);
            SearchResponse<Object> responseDocumentsDits = serviceGeneral.executeSearch(srbDocumentsDitsSuggest.build(), Object.class);
            documentsDitsSuggest = DocumentsDitsSuggestFactory.getInstance().transform(responseDocumentsDits);
        }
      }
      return merge(titleSuggest, sectionSuggest, articleSuggest, documentsDitsSuggest);

  }

  public SuggestAccoResponse suggestAcco(SuggestRequest request) {
      SearchRequest.Builder searchSuggest = SuggestAccoFactory.getInstance().build(request);
      SearchResponse<Object> response = serviceGeneral.executeSearch(searchSuggest.build(), Object.class);
      return SuggestAccoFactory.getInstance().transform(response);
  }

  public SuggestResponse suggestPdc(SuggestPdcRequest request) {
      SearchRequest.Builder searchSuggest = SuggestPdcFactory.getInstance().buildRequest(request);
      SearchResponse<Object> response = serviceGeneral.executeSearch(searchSuggest.build(), Object.class);
      return SuggestPdcFactory.getInstance().transform(response);
  }

  private SuggestResponse merge(SuggestResponse... suggests) {
      // Si l'entrée est nulle ou vide, on retourne null pour éviter les erreurs.
      if (suggests == null || suggests.length == 0) {
        return null;
      }
      SuggestResponse suggestResponse = new SuggestResponse();

      long executionTime = 0;
      long totalResultNumber = 0;

      // Agrégation des données
      Arrays.stream(suggests).forEach(suggest -> {
        suggestResponse.setExecutionTime(suggestResponse.getExecutionTime() + suggest.getExecutionTime());
        suggestResponse.setTotalResultNumber(suggestResponse.getTotalResultNumber() + suggest.getTotalResultNumber());
        suggestResponse.getResults().addAll(suggest.getResults());
      });

      // tri et limitation au 10 premiers avec le meilleur score
      List<SuggestValue> top10Suggestions = suggestResponse.getResults().stream()
        .filter(sv -> !Float.isNaN(sv.getScore()))
        .sorted(Comparator.comparing(SuggestValue::getScore).reversed())
        .limit(10)
        .toList();
      suggestResponse.setResults(top10Suggestions);

      suggestResponse.setExecutionTime(executionTime);
      suggestResponse.setTotalResultNumber(totalResultNumber);

      return suggestResponse;
  }

}
