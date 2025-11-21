package fr.gouv.lf.engine.factory.search.tab;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.msearch.MultiSearchItem;
import fr.gouv.lf.commons.core.enums.facet.ConstitFacet;
import fr.gouv.lf.commons.core.enums.nature.ConstitAutreNature;
import fr.gouv.lf.commons.core.enums.nature.ConstitElectionNature;
import fr.gouv.lf.commons.core.enums.nature.ConstitNature;
import fr.gouv.lf.commons.core.enums.nature.ConstitNormeAutreNature;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.search.SearchExtract;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.fond.ResultConfiguration;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ConstitSearchFactory extends SearchTabFactory {

  /**
   * Constructeur privé
   */
  private ConstitSearchFactory() {
    // NOP
  }

  private static class ConstitSearchFactoryHolder {
    private ConstitSearchFactoryHolder() {
      // NOP
    }

    private static final ConstitSearchFactory instance = new ConstitSearchFactory();
  }

  public static ConstitSearchFactory getInstance() {
    return ConstitSearchFactoryHolder.instance;
  }

  @Override
  public List<Facet> transformFacet(String key, Aggregate agg) {
    List<Facet> facets = new ArrayList<>();
    if (agg.isSterms()) {
      ConstitFacet facet = ConstitFacet.getFacetFromName(key);
      Facet convertedFacet;
      switch (facet) {
        case SOLUTION_CONSTIT:
        case SOLUTION_AUTRE:
        case SOLUTION_ELECT:
          convertedFacet = createFacetWithAllValues(agg, facet);
          if (convertedFacet != null) {
            facets.add(convertedFacet);
          }
          break;
        case NATURE_AUTRE:
          convertedFacet = createStrictFacet(agg, facet, ConstitAutreNature.AVIS);
          if (convertedFacet != null) {
            facets.add(convertedFacet);
          }
          break;
        case NATURE_CONSTIT:
          convertedFacet = createStrictFacet(agg, facet, ConstitNature.COMP_OUTRE_MER);
          if (convertedFacet != null) {
            facets.add(convertedFacet);
          }
          break;
        case NATURE_NORME_AUTRE:
          convertedFacet = createStrictFacet(agg, facet, ConstitNormeAutreNature.DELEGALISATION);
          if (convertedFacet != null) {
            facets.add(convertedFacet);
          }
          break;
        case NATURE_ELCT:
          convertedFacet = createStrictFacet(agg, facet, ConstitElectionNature.AN);
          if (convertedFacet != null) {
            facets.add(convertedFacet);
          }
          break;
        default:
          break;
      }

    } else if (agg.isFilter()) {

      Aggregate filteredSolution;
      ConstitFacet facet = null;
      switch (key) {
        case "filterAutre":
          filteredSolution = agg.filter().aggregations().get(ConstitFacet.SOLUTION_AUTRE.getName());
          facet = ConstitFacet.SOLUTION_AUTRE;
          break;
        case "filterConstit":
          filteredSolution = agg.filter().aggregations().get(ConstitFacet.SOLUTION_CONSTIT.getName());
          facet = ConstitFacet.SOLUTION_CONSTIT;
          break;
        case "filterElect":
          filteredSolution = agg.filter().aggregations().get(ConstitFacet.SOLUTION_ELECT.getName());
          facet = ConstitFacet.SOLUTION_ELECT;
          break;
        default:
          filteredSolution = null;
          break;
      }

      if (filteredSolution != null) {
        Facet convertedFacet = createFacetWithAllValues(filteredSolution, facet);
        if (convertedFacet != null) {
          facets.add(convertedFacet);
        }
      }

    }
    return facets;
  }

  protected List<SearchExtract> getPertinentExtract(Map<String, List<String>> hf) {
    List<SearchExtract> lstExtract = new ArrayList<>();

    buildExtract(hf, lstExtract, "Numéro décision", EsField.NUM_SEARCH, false);
    if (lstExtract.stream().noneMatch(
      searchExtract -> searchExtract.getSearchFieldName().equals("Numéro décision"))) {
      buildExtract(hf, lstExtract, "Numéro décision", EsField.NUM, false);
    }
    buildExtract(hf, lstExtract, "NOR", EsField.NOR_SEARCH, false);
    if (lstExtract.stream()
      .noneMatch(searchExtract -> searchExtract.getSearchFieldName().equals("NOR"))) {
      buildExtract(hf, lstExtract, "NOR", EsField.NOR, false);
    }
    buildExtract(hf, lstExtract, "Résumé principal", EsField.SOMMAIRE_RESUME_PRINCIPAL_SEARCH, true);
    buildExtract(hf, lstExtract, "Abstract", EsField.SOMMAIRE_ABSTRATS_SEARCH, true);
    buildExtract(hf, lstExtract, "Résumé autre", EsField.SOMMAIRE_AUTRE_RESUME_SEARCH, true);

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
