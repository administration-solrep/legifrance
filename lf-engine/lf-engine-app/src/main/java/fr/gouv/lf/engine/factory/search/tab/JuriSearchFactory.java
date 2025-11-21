package fr.gouv.lf.engine.factory.search.tab;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsBucket;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.msearch.MultiSearchItem;
import fr.gouv.lf.commons.core.enums.facet.JuriFacet;
import fr.gouv.lf.commons.core.enums.juri.Provenance;
import fr.gouv.lf.commons.core.exceptions.BusinessException;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.search.SearchExtract;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.fond.ResultConfiguration;
import org.apache.commons.lang3.EnumUtils;

import java.util.*;

public class JuriSearchFactory extends SearchTabFactory {

  /**
   * Constructeur privé
   */
  private JuriSearchFactory() {
    // NOP
  }

  private static class JorfSearchFactoryHolder {
    private JorfSearchFactoryHolder() {
      // NOP
    }

    private static final JuriSearchFactory instance = new JuriSearchFactory();
  }

  public static JuriSearchFactory getInstance() {
    return JorfSearchFactoryHolder.instance;
  }

  @Override
  public List<Facet> transformFacet(String key, Aggregate agg) {
    List<Facet> facets = new ArrayList<>();

    if ("provenance".equals(key)) {
      Map<JuriFacet, Facet> facetsMap = initFacetsMap();
      List<StringTermsBucket> buckets = agg.sterms().buckets().array();

      buckets.forEach(bucket -> transformProvenanceBucket(bucket, facetsMap));

      return new ArrayList<>(facetsMap.values());
    } else if (JuriFacet.JURIDICTION_JUDICIAIRE.getName().equals(key)) {
      Facet facet = createFacetWithAllValues(agg, JuriFacet.JURIDICTION_JUDICIAIRE);
      facets.add(facet);
    } else if (JuriFacet.CASSATION_DECISION_ATTAQUEE.getName().equals(key)) {
      Facet facet = createFacetWithAllValues(agg, JuriFacet.CASSATION_DECISION_ATTAQUEE);
      facets.add(facet);
    }

    return facets;

  }

  private void transformProvenanceBucket(StringTermsBucket provenanceBucket, Map<JuriFacet, Facet> facetsMap) {
    if (!EnumUtils.isValidEnum(Provenance.class, provenanceBucket.key().stringValue())) {
      throw new BusinessException(String.format("%s n'est pas une provenance valide", provenanceBucket.key().stringValue()));
    }
    if (provenanceBucket.aggregations() == null
      || provenanceBucket.aggregations().get("natureJuridiction") == null) {
      throw new BusinessException(
        String.format("La provenance %s ne contient pas de nature de juridiction",
          provenanceBucket.key().stringValue()));
    }
    Aggregate natureJuridiction = provenanceBucket.aggregations().get("natureJuridiction");
    if (!(natureJuridiction.isSterms())) {
      throw new BusinessException(String.format(
        "Les natures de juridiction de la provenance %s sont d'un type incorrect : %s",
        provenanceBucket.key().stringValue(), natureJuridiction.getClass().getName()));
    }
    List<StringTermsBucket> natureJuridictionbuckets = natureJuridiction.sterms().buckets().array();
    natureJuridictionbuckets.forEach(bucket -> computeNatureJuridictionBucket(
      Provenance.valueOf(provenanceBucket.key().stringValue()), bucket, facetsMap));
  }

  private void computeNatureJuridictionBucket(Provenance provenance, StringTermsBucket natureJuridiction,
                                              Map<JuriFacet, Facet> facetsMap) {
    switch (provenance) {
      case CASS:
      case CASC:
      case CASR:
        computeCourCassation(natureJuridiction.aggregations(), facetsMap);
        break;
      case CAPP:
        if ("Cour d'appel".equals(natureJuridiction.key().stringValue())) {
          computeCourAppel(natureJuridiction.aggregations(), facetsMap);
        } else {
          computeBucketValues(natureJuridiction,
            facetsMap.get(JuriFacet.PREMIER_DEGRE_TYPE_JURIDICTION).getValues());
        }
        break;
    }
  }

  private void computeCourCassation(Map<String, Aggregate> aggregations, Map<JuriFacet, Facet> facetsMap) {
    computeAggregationBuckets(aggregations.get("natureDecision"), facetsMap.get(JuriFacet.CASSATION_NATURE_DECISION).getValues());
    computeAggregationBuckets(aggregations.get("formation"), facetsMap.get(JuriFacet.CASSATION_FORMATION).getValues());
    computeAggregationBuckets(aggregations.get("typePublicationBulletin"), facetsMap.get(JuriFacet.CASSATION_TYPE_PUBLICATION_BULLETIN).getValues());
    // computeDecisionAggregationBuckets(aggregations.get(JuriFacet.CASSATION_DECISION_ATTAQUEE.getName()),
    // facetsMap.get(JuriFacet.CASSATION_DECISION_ATTAQUEE).getValues());
  }

  private void computeCourAppel(Map<String, Aggregate> aggregations, Map<JuriFacet, Facet> facetsMap) {
    computeAggregationBuckets(aggregations.get("siegeAppel"), facetsMap.get(JuriFacet.APPEL_SIEGE_APPEL).getValues());
  }

  private void computeAggregationBuckets(Aggregate aggregation, Map<String, Integer> map) {
    if (aggregation == null || map == null || !(aggregation.isSterms())) {
      throw new BusinessException("Une aggrégation est invalide");
    }
    List<StringTermsBucket> buckets = aggregation.sterms().buckets().array();
    buckets.forEach(bucket -> computeBucketValues(bucket, map));
  }

  private void computeBucketValues(StringTermsBucket bucket, Map<String, Integer> values) {
    int value = values.getOrDefault(bucket.key().stringValue(), 0);
    value += bucket.docCount();
    values.put(bucket.key().stringValue(), value);
  }

  private Map<JuriFacet, Facet> initFacetsMap() {
    Map<JuriFacet, Facet> facetsMap = new EnumMap<>(JuriFacet.class);
    for (JuriFacet juriFacet : JuriFacet.values()) {
      if (!JuriFacet.JURIDICTION_JUDICIAIRE.equals(juriFacet) && !JuriFacet.CASSATION_DECISION_ATTAQUEE.equals(juriFacet)) {
        Facet facet = new Facet();
        facet.setFacetElem(juriFacet.toString());
        facet.setField(juriFacet.getField());
        facet.setValues(new HashMap<>());
        facetsMap.put(juriFacet, facet);
      }
    }
    return facetsMap;
  }

  protected List<SearchExtract> getPertinentExtract(Map<String, List<String>> hf) {
    List<SearchExtract> lstExtract = new ArrayList<>();

    buildExtract(hf, lstExtract, "Numéro d'affaire", EsField.NUMERO_AFFAIRE_SEARCH, false);
    if (lstExtract.stream().noneMatch(
      searchExtract -> searchExtract.getSearchFieldName().equals("Numéro d'affaire"))) {
      buildExtract(hf, lstExtract, "Numéro d'affaire", EsField.NUMERO_AFFAIRE, false);
    }
    buildExtract(hf, lstExtract, "Précédent jurisprudentiel",
      EsField.PRECEDENT_JURISPRUDENTIEL_SEARCH, true);
    buildExtract(hf, lstExtract, "Résumé principal", EsField.SOMMAIRE_RESUME_PRINCIPAL_SEARCH,
      true);
    buildExtract(hf, lstExtract, "Abstrat", EsField.SOMMAIRE_ABSTRATS_SEARCH, true);
    buildExtract(hf, lstExtract, "Résumé autre", EsField.SOMMAIRE_AUTRE_RESUME_SEARCH, true);
    buildExtract(hf, lstExtract, "Président", EsField.PRESIDENT_SEARCH, false);
    buildExtract(hf, lstExtract, "Avocats", EsField.AVOCATS_SEARCH, false);
    buildExtract(hf, lstExtract, "Avocat général", EsField.AVOCAT_GL_SEARCH, false);
    buildExtract(hf, lstExtract, "Texte appliqué", EsField.TEXTE_APPLIQUE_SEARCH, true);
    buildExtract(hf, lstExtract, "Rapporteur", EsField.RAPPORTEUR_SEARCH, false);
    buildExtract(hf, lstExtract, "ECLI", EsField.ECLI, false);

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
