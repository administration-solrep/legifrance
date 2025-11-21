package fr.gouv.lf.search.builder;

import java.util.List;
import java.util.Map;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;

import co.elastic.clients.elasticsearch.core.msearch.RequestItem;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.search.fond.NestedConfiguration;
import fr.gouv.lf.search.fond.ResultConfiguration;

public interface RequestAndQueryBuilder {

  SearchRequest.Builder generateSearchRequest();

  RequestItem.Builder generateSearchRequest(EnumFacet facet);

  RequestAndQueryBuilder withFond(RechercheSpecifiqueDTO fond);

  /**
   * Informe le builder qu'il travaille pour une requête dans tous les fonds et pas pour une
   * requête uniquement sur son propre fond
   */
  RequestAndQueryBuilder setForAllFondsSearch();

  BoolQuery.Builder generateQuery();

  /**
   * Génère pour une liste de documents les requêtes associées à executer pour récupérer les champs
   * et les highlights
   *
   */
  Map<String, Map<ResultConfiguration, RequestItem.Builder>> generateSearchPartRequest(List<String> ids);

  BoolQuery.Builder generateBoolQueryForNestedAggregation(NestedConfiguration nestedConfiguration);

}
