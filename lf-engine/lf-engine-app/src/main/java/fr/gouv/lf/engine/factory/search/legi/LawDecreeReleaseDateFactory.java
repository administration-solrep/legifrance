package fr.gouv.lf.engine.factory.search.legi;

import co.elastic.clients.elasticsearch._types.aggregations.*;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.msearch.MultiSearchItem;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.facet.LawDecreeFacet;
import fr.gouv.lf.commons.core.enums.nature.LODANature;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.search.SearchExtract;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.fond.ResultConfiguration;

import java.util.*;

public class LawDecreeReleaseDateFactory extends LegiReleaseDateFactory {

  /**
   * Constructeur privé
   */
  private LawDecreeReleaseDateFactory() {
    // NOP
  }

  private static class LawDecreeReleaseDateFactoryHolder {
    private LawDecreeReleaseDateFactoryHolder() {
      // NOP
    }

    private static final LawDecreeReleaseDateFactory instance = new LawDecreeReleaseDateFactory();
  }

  public static LawDecreeReleaseDateFactory getInstance() {
    return LawDecreeReleaseDateFactoryHolder.instance;
  }

  @Override
  public List<Facet> transformFacet(String key, Aggregate agg) {

    // TODO @rprevost @pfaucquenoy modif transfo facettes

    List<Facet> facets = new ArrayList<>();

    if (agg.isSterms() && key.equals(LawDecreeFacet.NATURE.getName())) {
      Map<String, Integer> map = new HashMap<>();
      for (LODANature cn : LODANature.values()) {
        map.put(cn.name(), 0);
      }

      for (StringTermsBucket bucket : agg.sterms().buckets().array()) {
        map.put(bucket.key().stringValue().toUpperCase(), (int) bucket.docCount());
      }
      Facet facet = new Facet();
      facet.setFacetElem(LawDecreeFacet.NATURE.toString());
      facet.setField(LawDecreeFacet.NATURE.getField());

      facet.setValues(map);

      facets.add(facet);

    } else if(key.equals("nestedarticles")){
      NestedAggregate nestedArticlesAggregation = agg.nested();

      FilterAggregate filterArticlesAggregation = nestedArticlesAggregation.aggregations().get("filterarticles").filter();

      StringTermsAggregate etatArticleAggregation = filterArticlesAggregation.aggregations()
        .get(LawDecreeFacet.ARTICLE_LEGAL_STATUS.getName()).sterms();

      Facet facet = createFacetBasedOnEnumConstants(etatArticleAggregation._toAggregate(),
        LawDecreeFacet.ARTICLE_LEGAL_STATUS, EtatJuridique.class);

      facet.setTotalElement(filterArticlesAggregation.docCount());
      facets.add(facet);
    }

    return facets;
  }

  @Override
  protected List<SearchExtract> getPertinentExtract(Map<String, List<String>> hf) {
    List<SearchExtract> lstExtract = new ArrayList<>();

    buildExtract(hf, lstExtract, "Notice", EsField.NOTICE_SEARCH, true);
    buildExtract(hf, lstExtract, "Nota", EsField.NOTA_SEARCH, true);
    buildExtract(hf, lstExtract, "Visas", EsField.VISAS_SEARCH, true);
    buildExtract(hf, lstExtract, "NOR", EsField.NOR_SEARCH, false);

    if (!lstExtract.stream()
      .anyMatch(searchExtract -> searchExtract.getSearchFieldName().equals("NOR"))) {
      buildExtract(hf, lstExtract, "NOR", EsField.NOR, false);
    }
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
