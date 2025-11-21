package fr.gouv.lf.engine.factory.search.legi;

import co.elastic.clients.elasticsearch._types.aggregations.*;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.QueryBuilders;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.msearch.MultiSearchItem;
import com.google.common.collect.Maps;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.facet.CodeFacet;
import fr.gouv.lf.commons.core.search.dto.FiltreDTO;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.search.SearchExtract;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.search.fond.ResultConfiguration;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.*;

public class CodeLegalStatusFactory extends LegiLegalStatusFactory {

  private static final String ES_LABEL_BOOL = "bool";
  private static final String ES_LABEL_SHOULD = "should";
  private static final String ES_LABEL_QUERY = "query";
  private static final String ES_LABEL_MUST = "must";
  private static final String ES_LABEL_FUNCTION_SCORE = "function_score";
  private static final String ES_LABEL_NESTED = "nested";

  /**
   * Constructeur privé
   */
  private CodeLegalStatusFactory() {
    // NOP
  }

  private static class CodeLegalStatusfactoryHolder {
    private CodeLegalStatusfactoryHolder() {
      // NOP
    }

    private static final CodeLegalStatusFactory instance = new CodeLegalStatusFactory();
  }

  public static CodeLegalStatusFactory getInstance() {
    return CodeLegalStatusfactoryHolder.instance;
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
          .get(CodeFacet.ARTICLE_LEGAL_STATUS.getName()).sterms();

        Facet facet = createFacetBasedOnEnumConstants(etatArticleAggregation._toAggregate(),
          CodeFacet.ARTICLE_LEGAL_STATUS, EtatJuridique.class);
        facet.setTotalElement(filterArticlesAggregation.docCount());
        facets.add(facet);

        break;
      case "nestedtextTitles":
        NestedAggregate nestedTextTitlesAggregation = agg.nested();
        FilterAggregate filterTextTitlesAggregation = nestedTextTitlesAggregation.aggregations()
          .get("filtertextTitles").filter();

        StringTermsAggregate nomCodeAggregation = filterTextTitlesAggregation.aggregations()
          .get(CodeFacet.TEXT_NOM_CODE.getName()).sterms();
        StringTermsAggregate etatTexteAggregation = filterTextTitlesAggregation.aggregations()
          .get(CodeFacet.TEXT_LEGAL_STATUS.getName()).sterms();

        facets.add(createFacetBasedOnEnumConstants(etatTexteAggregation._toAggregate(),
          CodeFacet.TEXT_LEGAL_STATUS, EtatJuridique.class));
        facets.add(createFacetCode(nomCodeAggregation._toAggregate(), CodeFacet.TEXT_NOM_CODE, null));

        break;
      default:
        break;
    }

    return facets;
  }

  @Override
  protected List<SearchExtract> getPertinentExtract(Map<String, List<String>> hf) {
    return new ArrayList<>();
  }

  /**
   * <p>
   * <b>Quoi </b>: Ajoute l'état du code dans les enfants pour filtrer (mantis 11134)
   * </p>
   * <p>
   * <b>Pourquoi </b>: La liste déroulante des codes dans la recherche simple proposait les codes
   * modifiés. Etant donné que le mapping <i>text_arti</i> met à plat le nom des codes et le statut
   * de leur état, on se retrouvait avec des codes modifiés et en vigueur.
   * <p>
   * Il a fallu rajouter une aggrégation pour avoir l'état associé au nom du code. Cet aggrégation
   * est ajoutée en tant que facette fille. Ici on ajoute cette aggrégation en tant que facette
   * fille.
   * <p>
   *
   * </p>
   *
   * @param agg
   * @param facetElem
   * @param enumType
   * @return
   */
  protected <T extends Enum<T>> Facet createFacetCode(Aggregate agg, EnumFacet facetElem, Class<T> enumType) {

    Map<String, Integer> map = new TreeMap<>();
    if (enumType != null) {
      for (T ej : enumType.getEnumConstants()) {
        map.put(ej.name(), 0);
      }
    }

    if (agg.isSterms()) {
      Facet facet = new Facet();

      for (StringTermsBucket bucket : agg.sterms().buckets().array()) {
        addTermsBucketDocCountToMap(map, bucket);

        if (bucket.aggregations() != null
          && bucket.aggregations().get(CodeFacet.TEXT_LEGAL_STATUS.getName()) != null
          && bucket.aggregations()
          .get(CodeFacet.TEXT_LEGAL_STATUS.getName()).isSterms()) {

          Facet innerfacet = new Facet();

          StringTermsAggregate term = bucket.aggregations()
            .get(CodeFacet.TEXT_LEGAL_STATUS.getName()).sterms();

          if (term.buckets().array().getFirst() != null) {
            String actualStatus = term.buckets().array().getFirst().key().toString();
            String status = "";

            switch (actualStatus) {
              case "VIGUEUR":
                status = EtatJuridique.VIGUEUR.toString();
                break;
              case "ABROGE":
                status = EtatJuridique.ABROGE.toString();
                break;
              case "VIGUEUR_DIFF":
                status = EtatJuridique.VIGUEUR_DIFF.toString();
                break;
              case "ABROGE_DIFF":
                status = EtatJuridique.ABROGE_DIFF.toString();
                break;
              default:
                break;
            }
            innerfacet.setField(CodeFacet.TEXT_LEGAL_STATUS.getField());
            innerfacet.setFacetElem(status);
            Map<String, Integer> innermap = Maps.newLinkedHashMap();
            innermap.put(status, 1);
            innerfacet.setValues(innermap);

            facet.getChilds().put(bucket.key().stringValue(), innerfacet);
          }
        }
      }

      facet.setField(facetElem.getField());
      facet.setFacetElem(facetElem.toString());
      facet.setValues(map);

      return facet;
    }
    return null;
  }

  /**
   * Methode permettant de completer la requete cible a partir des filtres selectionnes dans les facettes.
   *
   * @param origineQuery Requete d'origine.
   * @param filters Filtres de recherche.
   * @return Requete cible mise a jour a partir des filtres selectionnes dans les facettes.
   */
  public static Query completeQueryWithFilters(BoolQuery.Builder origineQuery, List<FiltreDTO> filters) {
    // Conversion de la requete en JSONObject.

    BoolQuery query = origineQuery.build();
    JSONObject queryJsonObject = QueryBuilderUtils.convertToJson(query._toQuery());
    if (queryJsonObject != null) {
      JSONObject boolObject = queryJsonObject.getJSONObject(ES_LABEL_BOOL);
      JSONArray firstMustArray = extractFirstMustArray(boolObject);
      if (firstMustArray != null) {
        JSONObject firstElementMustArray = (JSONObject) firstMustArray.get(0);
        JSONArray secondMustArray = extractMustArray(firstElementMustArray, ES_LABEL_FUNCTION_SCORE);
        if (secondMustArray != null) {
          FiltreDTO specificFilter = getSpecificFilter(filters);
          if (specificFilter != null && !specificFilter.getValeurs().isEmpty()) {
            // Construction de la termQuery sur les etats des articles selectionnes
            // dans la facette "ARTICLE_LEGAL_STATUS".
            JSONObject newTermQuery = QueryBuilderUtils.convertToJson(
              QueryBuilderUtils.buildTermsCriteria(specificFilter.getValeurs(), "articles.etat"));
            // Mise a jour du tableau.
            secondMustArray.put(secondMustArray.length(), newTermQuery);
          }
          // Mise a jour du tableau.
          firstElementMustArray.getJSONObject(ES_LABEL_FUNCTION_SCORE)
            .getJSONObject(ES_LABEL_QUERY)
            .getJSONObject(ES_LABEL_BOOL)
            .put(ES_LABEL_MUST, secondMustArray);
          firstMustArray.put(0, firstElementMustArray);
          // Construction de la requete mise a jour.
          return QueryBuilders.wrapper((wq -> wq
            .query(Base64.getEncoder().encodeToString(queryJsonObject.toString().getBytes(StandardCharsets.UTF_8)))));
        }
      }
    }
    // Retour par defaut.
    return query._toQuery();
  }

  /**
   * Methode permettant d'extraire le premier tableau "must" present dans la query cible.
   *
   * @param boolObject Contenu de la requete cible.
   * @return Un objet de type {@code JSONArray} ou null.
   */
  private static JSONArray extractFirstMustArray(JSONObject boolObject) {
    JSONArray firstMustArray = null;
    if (boolObject.has(ES_LABEL_SHOULD) && boolObject.getJSONArray(ES_LABEL_SHOULD) != null) {
      JSONArray shouldArrayMain = boolObject.getJSONArray(ES_LABEL_SHOULD);
      firstMustArray = extractMustArray((JSONObject) shouldArrayMain.get(0), ES_LABEL_NESTED);
    }
    return firstMustArray;
  }

  /**
   * Methode permettant d'extraire un tableau "must" dans un objet {@code JSONObject}.
   *
   * @param parentObject Objet {@code JSONObject} parent.
   * @param parentRef Reference de l'objet parent.
   * @return Un objet de type {@code JSONArray} ou null.
   */
  private static JSONArray extractMustArray(JSONObject parentObject, String parentRef) {
    if(parentObject != null && parentObject.has(parentRef)) {
      JSONObject obj = parentObject.getJSONObject(parentRef)
        .getJSONObject(ES_LABEL_QUERY)
        .getJSONObject(ES_LABEL_BOOL);
      return obj.has(ES_LABEL_MUST) ? obj.getJSONArray(ES_LABEL_MUST) : null;
    }
    return null;
  }

  /**
   * Methode permettant de recuperer un filtre en particulier parmi ceux selectionnes
   * dans les facettes (ici, on recherche celui pour les status des articles).
   *
   * @param filters Filtres selectionnes.
   * @return Le filtre specifique au statut de l'etat des articles (ou null si non present dans la liste).
   */
  private static FiltreDTO getSpecificFilter(List<FiltreDTO> filters) {
    return filters.stream()
      .filter(filter -> CodeFacet.ARTICLE_LEGAL_STATUS.name().equals(filter.getFacette()))
      .findAny()
      .orElse(null);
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
