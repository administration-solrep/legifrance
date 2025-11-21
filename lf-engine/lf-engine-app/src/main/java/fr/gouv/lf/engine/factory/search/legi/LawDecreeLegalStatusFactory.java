package fr.gouv.lf.engine.factory.search.legi;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.aggregations.FilterAggregate;
import co.elastic.clients.elasticsearch._types.aggregations.NestedAggregate;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsAggregate;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.msearch.MultiSearchItem;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.search.fond.ResultConfiguration;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.facet.LawDecreeFacet;
import fr.gouv.lf.commons.core.enums.nature.LODANature;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.search.SearchExtract;
import fr.gouv.lf.search.enums.EsField;

public class LawDecreeLegalStatusFactory extends LegiLegalStatusFactory {

  /**
   * Constructeur privé
   */
  private LawDecreeLegalStatusFactory() {
      // NOP
  }

  private static class LawDecreeLegalStatusFactoryHolder {
      private LawDecreeLegalStatusFactoryHolder() {
        // NOP
      }

      private static final LawDecreeLegalStatusFactory instance = new LawDecreeLegalStatusFactory();
  }

  public static LawDecreeLegalStatusFactory getInstance() {
      return LawDecreeLegalStatusFactoryHolder.instance;
  }

  @Override
  public List<Facet> transformFacet(String key, Aggregate agg) {

      List<Facet> facets = new ArrayList<>();

      switch (key) {

      case "nestedarticles":
        NestedAggregate nestedArticlesAggregation = agg.nested();
        FilterAggregate filterArticlesAggregation = nestedArticlesAggregation.aggregations()
              .get("filterarticles").filter();
        StringTermsAggregate etatArticleAggregation = filterArticlesAggregation.aggregations()
              .get(LawDecreeFacet.ARTICLE_LEGAL_STATUS.getName()).sterms();

        Facet facet = createFacetBasedOnEnumConstants(etatArticleAggregation._toAggregate(),
            LawDecreeFacet.ARTICLE_LEGAL_STATUS, EtatJuridique.class);
        facet.setTotalElement(filterArticlesAggregation.docCount());
        facets.add(facet);

        break;
      case "nestedtextTitles":
        NestedAggregate nestedTextTitlesAggregation = agg.nested();
        FilterAggregate filterTextTitlesAggregation = nestedTextTitlesAggregation.aggregations()
              .get("filtertextTitles").filter();
        StringTermsAggregate natureAggregation = filterTextTitlesAggregation.aggregations()
              .get(LawDecreeFacet.TEXT_NATURE.getName()).sterms();
        StringTermsAggregate etatTexteAggregation = filterTextTitlesAggregation.aggregations()
              .get(LawDecreeFacet.TEXT_LEGAL_STATUS.getName()).sterms();
        facets.add(createFacetBasedOnEnumConstants(etatTexteAggregation._toAggregate(),
              LawDecreeFacet.TEXT_LEGAL_STATUS, EtatJuridique.class));

        facets.add(buildNatureFacet(natureAggregation._toAggregate()));

        break;

      default:
        break;
      }

      return facets;
  }

  private Facet buildNatureFacet(Aggregate natureAggregation) {
      return createFacetForFieldLowercase(natureAggregation, LawDecreeFacet.TEXT_NATURE,
            LODANature.class);
  }

  @Override
  protected List<SearchExtract> getPertinentExtract(Map<String, List<String>> hf) {
      List<SearchExtract> lstExtract = new ArrayList<>();

      buildExtract(hf, lstExtract, "Notice", EsField.NOTICE_SEARCH, true);
      buildExtract(hf, lstExtract, "Nota", EsField.NOTA_SEARCH, true);
      buildExtract(hf, lstExtract, "Visas", EsField.VISAS_SEARCH, true);
      buildExtract(hf, lstExtract, "NOR", EsField.NOR, false);
      buildExtract(hf, lstExtract, "Numéro de texte", EsField.NUM_SEARCH, false);

      if (!lstExtract.stream().anyMatch(
            searchExtract -> searchExtract.getSearchFieldName().equals("Numéro de texte"))) {
        buildExtract(hf, lstExtract, "Numéro de texte", EsField.NUM, false);
      }
      buildExtract(hf, lstExtract, "Travaux préparatoires", EsField.TRAVAUX_SEARCH, true);
      buildExtract(hf, lstExtract, "Signatures", EsField.LEGI_SIGNATAIRE_SEARCH, true);
      buildExtract(hf, lstExtract, "Intitulé(s) non officiel(s)", EsField.APPELLATIONS_SUGGEST, false);

      return lstExtract;
  }

  @Override
  public SearchResponseDTO transform(SearchResponse<?> firstResponse, Map<String, Map<ResultConfiguration, MultiSearchItem<?>>> secondaryResponses2, long totalHits, LinkedHashMap<String, List<String>> cachedFacets) {
      return null;
  }

  @Override
  public List<Facet> transformFacet(String key, Aggregate agg, LinkedHashMap<String, List<String>> cachedFacets) {
      return null;
  }

}
