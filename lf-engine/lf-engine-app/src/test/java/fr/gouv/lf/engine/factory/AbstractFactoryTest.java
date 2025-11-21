package fr.gouv.lf.engine.factory;

import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.HitsMetadata;
import co.elastic.clients.elasticsearch.core.search.TotalHitsRelation;
import co.elastic.clients.json.JsonpUtils;
import org.json.JSONObject;

import java.io.StringReader;
import java.util.List;

import static co.elastic.clients.json.SimpleJsonpMapper.INSTANCE_REJECT_UNKNOWN_FIELDS;

/**
 * Classe abstraite regroupant le code commun utilise pour les classes de tests des factories.
 *
 * @author Sopra-Steria.
 *
 */
public abstract class AbstractFactoryTest<T> {

  /**
   * Methode permettant de convertir un objet de type {@code QueryBuilder} en {@code JSONObject}.
   *
   * @param qb QueryBuilder a convertir.
   * @return Objet {@code JSONObject} converti.
   */
  protected JSONObject convertToJson(Query qb) {
    if (qb != null) {
      return new JSONObject(JsonpUtils.toJsonString(qb, INSTANCE_REJECT_UNKNOWN_FIELDS));
    }
    return null;
  }

  /**
   * Methode permettant de construire une reponse provenant d'ElasticSearch.
   *
   * @return Une reponse dummy correspondant a celle fournit par ElasticSearch.
   */
  protected SearchResponse<T> buildSearchResponse() {

    String response = "{\"took\":77,\"timed_out\":false,\"_shards\":{\"total\":1,\"successful\":1,\"skipped\":0,\"failed\":0},\"hits\":" +
      "{\"total\":12,\"max_score\":null,\"hits\":[{\"_index\":\"data_questions_ecrites\"," +
      "\"_id\":\"REDIF_SEQ20180028.xml\",\"_score\":null,\"fields\":{\"dateJO\":[\"2018-07-12\"],\"source\":[\"SENAT\"]," +
      "\"numJO\":[\"20180028\"]},\"sort\":[\"2018-07-12\"]},{\"_index\":\"data_questions_ecrites\"," +
      "\"_id\":\"REDIF_ANQ20180028.xml\",\"_score\":null,\"fields\":{\"dateJO\":[\"2018-07-10\"],\"source\":[\"AN\"]," +
      "\"numJO\":[\"20180028\"]},\"sort\":[\"2018-07-10\"]},{\"_index\":\"data_questions_ecrites\"," +
      "\"_id\":\"REDIF_SEQ20180027.xml\",\"_score\":null,\"fields\":{\"dateJO\":[\"2018-07-05\"],\"source\":[\"SENAT\"]," +
      "\"numJO\":[\"20180027\"]},\"sort\":[\"2018-07-05\"]},{\"_index\":\"data_questions_ecrites\"," +
      "\"_id\":\"REDIF_ANQ20180025.xml\",\"_score\":null,\"fields\":{\"dateJO\":[\"2018-06-19\"],\"source\":[\"AN\"]," +
      "\"numJO\":[\"20180025\"]},\"sort\":[\"2018-06-19\"]},{\"_index\":\"data_questions_ecrites\"," +
      "\"_id\":\"REDIF_SEQ20180023.xml\",\"_score\":null,\"fields\":{\"dateJO\":[\"2018-06-07\"],\"source\":[\"SENAT\"]," +
      "\"numJO\":[\"20180023\"]},\"sort\":[\"2018-06-07\"]},{\"_index\":\"data_questions_ecrites\"," +
      "\"_id\":\"REDIF_ANQ20180023.xml\",\"_score\":null,\"fields\":{\"dateJO\":[\"2018-06-05\"],\"source\":[\"AN\"],\"numJO\":[\"20180023\"]}," +
      "\"sort\":[\"2018-06-05\"]},{\"_index\":\"data_questions_ecrites\",\"_id\":\"REDIF_SEQ20180022.xml\"," +
      "\"_score\":null,\"fields\":{\"dateJO\":[\"2018-05-31\"],\"source\":[\"SENAT\"],\"numJO\":[\"20180022\"]},\"sort\":[\"2018-05-31\"]}," +
      "{\"_index\":\"data_questions_ecrites\",\"_id\":\"REDIF_ANQ20180022.xml\",\"_score\":null," +
      "\"fields\":{\"dateJO\":[\"2018-05-29\"],\"source\":[\"AN\"],\"numJO\":[\"20180022\"]},\"sort\":[\"2018-05-29\"]}," +
      "{\"_index\":\"data_questions_ecrites\",\"_id\":\"REDIF_SEQ20180020.xml\",\"_score\":null," +
      "\"fields\":{\"dateJO\":[\"2018-05-17\"],\"source\":[\"SENAT\"],\"numJO\":[\"20180020\"]},\"sort\":[\"2018-05-17\"]}," +
      "{\"_index\":\"data_questions_ecrites\",\"_id\":\"REDIF_ANQ20180007.xml\",\"_score\":null," +
      "\"fields\":{\"dateJO\":[\"2018-02-13\"],\"source\":[\"AN\"],\"numJO\":[\"20180007\"]},\"sort\":[\"2018-02-13\"]}]}," +
      "\"aggregations\":{\"sterms#facetteTypeParlement\":{\"doc_count_error_upper_bound\":0,\"sum_other_doc_count\":0," +
      "\"buckets\":[{\"key\":\"SENAT\",\"doc_count\":7},{\"key\":\"AN\",\"doc_count\":5}]}}}";

    SearchResponse<T> res = SearchResponse.of(b -> b.withJson(new StringReader(response)));

    List<Hit<T>> hits = res.hits().hits();

    HitsMetadata<T> hitMeta = HitsMetadata.of(b -> b
      .total(th -> th.value(5).relation(TotalHitsRelation.Eq))
      .hits(hits)
      .maxScore(10d)
    );

    return SearchResponse.of(b -> b
      .hits(hitMeta)
      .numReducePhases(5L)
      .shards(sb -> sb.total(8).successful(8).failed(0).skipped(0))
      .took(8L)
      .timedOut(false)
    );
  }
}
