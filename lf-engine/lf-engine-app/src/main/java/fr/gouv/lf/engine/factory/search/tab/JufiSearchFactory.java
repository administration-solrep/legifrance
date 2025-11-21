package fr.gouv.lf.engine.factory.search.tab;

import java.util.*;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsBucket;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.msearch.MultiSearchItem;
import co.elastic.clients.elasticsearch.core.search.Hit;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.search.fond.ResultConfiguration;


import fr.gouv.lf.commons.core.enums.Juridictions;
import fr.gouv.lf.commons.core.enums.PublicationRecueil;
import fr.gouv.lf.commons.core.enums.facet.JufiFacet;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.search.SearchExtract;
import fr.gouv.lf.engine.api.model.response.search.SearchResult;
import fr.gouv.lf.engine.factory.search.AbstractSearchFactory;
import fr.gouv.lf.engine.transformer.ResponseTransformer;
import fr.gouv.lf.search.enums.EsField;

/**
 * Factory pour le fonds "Jurisprudence financiere", utilisee pour :
 * <li>La transformation des resultats de recherche.</li>
 * <li>La transformation des facettes.</li>
 *
 * @author Sopra-Steria.
 */
public class JufiSearchFactory extends AbstractSearchFactory {

  private static final String PUBLICATION_VALEUR_NON_PUBLIE = "C";

  private JufiSearchFactory() {
    // Constructeur prive.
  }

  private static class JufiSearchFactoryHolder {
    private JufiSearchFactoryHolder() {
    }
    private static final JufiSearchFactory INSTANCE = new JufiSearchFactory();
  }

  public static JufiSearchFactory getInstance() {
    return JufiSearchFactoryHolder.INSTANCE;
  }

  @Override
  public SearchResult transformResult(Hit<?> sh) {
    SearchResult result = ResponseTransformer.transformText(sh);
    Map<String, List<String>> hf = sh.highlight();

    addPertinentExtract(result, getPertinentExtract(hf));

    return result;
  }

  @Override
  public List<Facet> transformFacet(String key, Aggregate agg) {
    List<Facet> facets = new ArrayList<>();
    if (agg.isSterms()) {
      Facet facet = new Facet();
      String facetField = null;
      Map<String, Integer> facetValuesAndCount = new HashMap<>();
      if(JufiFacet.PUBLICATION_RECUEIL.getName().equals(key)) {
        facetField = JufiFacet.PUBLICATION_RECUEIL.getField();
        computeFacetsForJuridiction(facet, agg, facetValuesAndCount);
      } else if(JufiFacet.JURIDICTION_NATURE.getName().equals(key)) {
        facetField = JufiFacet.JURIDICTION_NATURE.getField();
        computeFacetsForPublication(facet, agg, facetValuesAndCount);
      }
      facet.setField(facetField);
      facet.setValues(facetValuesAndCount);
      facets.add(facet);
    }
    return facets;
  }

  private void computeFacetsForJuridiction(Facet facet, Aggregate agg, Map<String, Integer> facetValuesAndCount) {
    facet.setFacetElem(JufiFacet.PUBLICATION_RECUEIL.toString());
    List<StringTermsBucket> buckets = agg.sterms().buckets().array();
    for (StringTermsBucket bucket : buckets) {
      if (bucket.key().stringValue().equals(PUBLICATION_VALEUR_NON_PUBLIE)) {
        facetValuesAndCount.put(PublicationRecueil.NON_PUBLIE.name(), (int) bucket.docCount());
      } else {
        facetValuesAndCount.put(PublicationRecueil.PUBLIE.name(), (int) bucket.docCount());
      }
    }
  }

  private void computeFacetsForPublication(Facet facet, Aggregate agg, Map<String, Integer> facetValuesAndCount) {
    facet.setFacetElem(JufiFacet.JURIDICTION_NATURE.toString());
    // Initialisation des cles/valeurs de la map avec compteurs a 0.
    for (Juridictions juridictionEnum : Juridictions.values()) {
      facetValuesAndCount.put(juridictionEnum.getValue(), 0);
    }
    for (StringTermsBucket bucket : agg.sterms().buckets().array()) {
      String natureJuridiction = bucket.key().stringValue();
      if (Juridictions.COURS_DE_DISCIPLINE.getValue().equals(natureJuridiction)) {
        facetValuesAndCount.put(Juridictions.COURS_DE_DISCIPLINE.name(), (int) bucket.docCount());
      } else {
        facetValuesAndCount.put(natureJuridiction, (int) bucket.docCount());
      }
    }
  }

  private List<SearchExtract> getPertinentExtract(Map<String, List<String>> hf) {
        List<SearchExtract> lstExtract = new ArrayList<>();

        buildExtract(hf, lstExtract, "Numéro décision", EsField.NUM, false);
        if (lstExtract.stream().noneMatch(
              searchExtract -> searchExtract.getSearchFieldName().equals("Numéro décision"))) {
          buildExtract(hf, lstExtract, "Numéro décision", EsField.NUM_SEARCH, false);
        }
        buildExtract(hf, lstExtract, "ECLI", EsField.ECLI, false);
        buildExtract(hf, lstExtract, "Résumé principal", EsField.SOMMAIRE_RESUME_PRINCIPAL_SEARCH,
              true);
        buildExtract(hf, lstExtract, "Abstrat", EsField.SOMMAIRE_ABSTRATS_SEARCH, true);
        buildExtract(hf, lstExtract, "Résumé autre", EsField.SOMMAIRE_AUTRE_RESUME_SEARCH, true);
        buildExtract(hf, lstExtract, "Président", EsField.PRESIDENT_SEARCH, false);
        buildExtract(hf, lstExtract, "Avocats", EsField.AVOCATS_SEARCH, false);
        buildExtract(hf, lstExtract, "Rapporteur public", EsField.RAPPORTEUR_PUBLIC_SEARCH, false);
        buildExtract(hf, lstExtract, "Rapporteur", EsField.RAPPORTEUR_SEARCH, false);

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
