package fr.gouv.lf.engine.factory.search;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsBucket;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.msearch.MultiSearchItem;
import co.elastic.clients.elasticsearch.core.search.Hit;
import fr.gouv.lf.commons.core.enums.Fond;
import fr.gouv.lf.commons.core.enums.facet.AllFacet;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.search.SearchExtract;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.engine.api.model.response.search.SearchResult;
import fr.gouv.lf.engine.transformer.ResponseTransformer;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.fond.ResultConfiguration;

import java.util.*;

public class SearchAllFactory extends AbstractSearchFactory {

  /**
   * Constructeur privé
   */
  protected SearchAllFactory() {
    // NOP
  }

  private static class SearchAllFactoryHolder {
    private SearchAllFactoryHolder() {
      // NOP
    }

    private static final SearchAllFactory instance = new SearchAllFactory();
  }

  public static SearchAllFactory getInstance() {
    return SearchAllFactoryHolder.instance;
  }

  public SearchResult transformResult(Hit<?> sh) {
    SearchResult result = ResponseTransformer.transformText(sh);
    Map<String, List<String>> hf = sh.highlight();

    addPertinentExtract(result, getPertinentExtract(hf, result.getOrigin()));

    return result;
  }

  public List<Facet> transformFacet(String key, Aggregate agg) {
    List<Facet> facets = new ArrayList<>();

    if (key.equals(AllFacet.FOND.getName())) {
      Facet facet = createFacetBasedOnEnumConstants(agg, AllFacet.FOND, Fond.class);

      if (agg.isSterms()) {
        if (agg.sterms().buckets().isKeyed() && agg.sterms().buckets().keyed().get(Fond.LEGI.toString()) != null) {
          StringTermsBucket legiBucket = agg.sterms().buckets().keyed().get(Fond.LEGI.toString());
          Aggregate subAgg = legiBucket.aggregations().get("facetteNature");

          if (subAgg.isSterms() && subAgg.sterms().buckets().keyed().get("code") != null) {
            StringTermsBucket codeBucket = subAgg.sterms().buckets().keyed().get("code");

            if (codeBucket != null) {
              Integer codeCount = Math.toIntExact(codeBucket.docCount());
              facet.getValues().replace("CODE", codeCount);
              facet.getValues().replace("LEGI", facet.getValues().get("LEGI") - codeCount);
            }
          }
        } else if (agg.sterms().buckets().isArray() && !agg.sterms().buckets().array().isEmpty()) {

          Optional<StringTermsBucket> legiBucket = agg.sterms().buckets().array().stream()
            .filter(b -> Fond.LEGI.equals(Fond.getEnumFromString(b.key().stringValue())))
            .findFirst();

          if (legiBucket.isPresent()) {
            Aggregate subAgg = legiBucket.get().aggregations().get("facetteNature");

            if (subAgg.isSterms() && !subAgg.sterms().buckets().array().isEmpty()) {
              Optional<StringTermsBucket> codeBucket = subAgg.sterms().buckets().array().stream()
                .filter(b -> "code".equals(b.key().stringValue()))
                .findFirst();

              if (codeBucket.isPresent()) {
                Integer codeCount = Math.toIntExact(codeBucket.get().docCount());
                facet.getValues().replace("CODE", codeCount);
                facet.getValues().replace("LEGI", facet.getValues().get("LEGI") - codeCount);
              }
            }
          }
        }
      }
      facets.add(facet);
    }

    return facets;
  }

  protected List<SearchExtract> getPertinentExtract(Map<String, List<String>> hf, String origin) {
    List<SearchExtract> lstExtract = new ArrayList<>();

    if (!"CETAT".equals(origin) && !"JURI".equals(origin) && !"CONSTIT".equals(origin) && !"JUFI".equals(origin)) {
      buildExtract(hf, lstExtract, "Numéro de texte", EsField.NUM_SEARCH, false);
    } else {
      buildExtract(hf, lstExtract, "Numéro de décision", EsField.NUM_SEARCH, false);
    }

    buildExtract(hf, lstExtract, "ECLI", EsField.ECLI_SEARCH, false);
    if (lstExtract.stream().noneMatch(searchExtract -> searchExtract.getSearchFieldName().equals("ECLI"))) {
      buildExtract(hf, lstExtract, "ECLI", EsField.ECLI, false);
    }
    buildExtract(hf, lstExtract, "Résumé principal", EsField.SOMMAIRE_RESUME_PRINCIPAL_SEARCH, true);
    buildExtract(hf, lstExtract, "Abstract", EsField.SOMMAIRE_ABSTRATS_SEARCH, true);
    buildExtract(hf, lstExtract, "Résumé autre", EsField.SOMMAIRE_AUTRE_RESUME_SEARCH, true);
    buildExtract(hf, lstExtract, "Président", EsField.PRESIDENT_SEARCH, false);
    buildExtract(hf, lstExtract, "Avocats", EsField.AVOCATS_SEARCH, false);
    buildExtract(hf, lstExtract, "Rapporteur public", EsField.RAPPORTEUR_PUBLIC_SEARCH, false);
    buildExtract(hf, lstExtract, "Rapporteur", EsField.RAPPORTEUR_SEARCH, false);
    buildExtract(hf, lstExtract, "Numéro d'affaire", EsField.NUMERO_AFFAIRE_SEARCH, false);
    buildExtract(hf, lstExtract, "Texte appliqué", EsField.TEXTE_APPLIQUE_SEARCH, true);
    buildExtract(hf, lstExtract, "Précédent jurisprudentiel", EsField.PRECEDENT_JURISPRUDENTIEL_SEARCH, true);
    buildExtract(hf, lstExtract, "Notice", EsField.NOTICE_SEARCH, true);
    buildExtract(hf, lstExtract, "Nota", EsField.NOTA_SEARCH, true);
    buildExtract(hf, lstExtract, "Visas", EsField.VISAS_SEARCH, true);
    buildExtract(hf, lstExtract, "NOR", EsField.NOR_SEARCH, false);
    if (lstExtract.stream().noneMatch(searchExtract -> searchExtract.getSearchFieldName().equals("NOR"))) {
      buildExtract(hf, lstExtract, "NOR", EsField.NOR, false);
    }
    buildExtract(hf, lstExtract, "Mots clés", EsField.MOTS_CLES_SEARCH, false);
    buildExtract(hf, lstExtract, "IDCC", EsField.CONTENEURS_NUMERO_SEARCH, false);
    buildExtract(hf, lstExtract, "Code NAF ou APE", EsField.CODE_NAF_OU_APE, false);
    buildExtract(hf, lstExtract, "Numéro BO", EsField.NUMERO_BO_SEARCH, false);
    buildExtract(hf, lstExtract, "Numéro SIRET", EsField.SIRET_SEARCH, false);
    buildExtract(hf, lstExtract, "Code APE", EsField.CODE_APE_SEARCH, false);
    buildExtract(hf, lstExtract, "Numéro interne", EsField.NUMERO_SEARCH, false);
    buildExtract(hf, lstExtract, "Raison sociale", EsField.RAISON_SOCIALE_SEARCH, false);
    buildExtract(hf, lstExtract, "Travaux préparatoires", EsField.TRAVAUX_SEARCH, true);
    buildExtract(hf, lstExtract, "Signataires", EsField.LEGI_SIGNATAIRE_SEARCH, true);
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
