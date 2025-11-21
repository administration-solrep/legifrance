package fr.gouv.lf.engine.factory.get;

import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.TermQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Highlight;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.InnerHitsResult;
import com.google.common.collect.ImmutableSet;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.texte.FlatTexteVersion;
import fr.gouv.lf.engine.api.model.response.consult.ConsultJorfResponse;
import fr.gouv.lf.engine.service.HighlightProcessService;
import fr.gouv.lf.engine.util.TransformUtils;
import fr.gouv.lf.search.fond.HighlightFieldConfiguration;
import fr.gouv.lf.search.fond.jorf.JorfConfiguration;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class GetJorfFullTextFactory extends AbstractGetFactory<FlatTexteVersion> {

  private static final Logger logger = LoggerFactory.getLogger(GetJorfFullTextFactory.class);

  private static final EsIndexEnum[] INDEXES = new EsIndexEnum[] {
    EsIndexEnum.DATA_NEXT_JORF };

  /**
   * Constructeur privé
   */
  public GetJorfFullTextFactory() {
    // NOP
  }

  @Override
  public SearchRequest.Builder buildQuery(SearchRequest.Builder searchBuilder, Object... args) {

    logger.debug("buildQuery");

    EngineValidate.notNull(args);
    EngineValidate.notEmpty(args);
    EngineValidate.isTrue(args.length <=2);

    EngineValidate.isInstanceOf(String.class, args[0]);

    String txtCid = (String) args[0];

    EngineValidate.notBlank(txtCid);

    // construction de la partie filtre de la bool query
    TermQuery termQuery = new TermQuery.Builder()
      .field("cid")
      .value(txtCid)
      .build();

    if (args.length==2) {
      EngineValidate.isInstanceOf(String.class, args[1]);
      String searchedString = (String) args[1];

      ImmutableSet<HighlightFieldConfiguration> highlightFieldsConsultation = JorfConfiguration.HIGHLIGHT_FIELDS_CONSULTATION;
      List<String> fieldsToHighlight = TransformUtils.extractEsFieldNameToList(highlightFieldsConsultation);

      ImmutableSet<HighlightFieldConfiguration> highlightNestedFieldsConsultation = JorfConfiguration.HIGHLIGHT_NESTED_FIELDS_CONSULTATION;
      List<String> nestedFieldsToHighlight = TransformUtils.extractEsFieldNameToList(highlightNestedFieldsConsultation);

      Pair<Query, Highlight.Builder> queryAndHighlight = QueryBuilderUtils.buildHighlightConsultationQuery(
        searchedString,
        termQuery,
        fieldsToHighlight,
        nestedFieldsToHighlight
      );

      if(queryAndHighlight != null) {
        searchBuilder.query(queryAndHighlight.getLeft());
        searchBuilder.highlight(queryAndHighlight.getRight().build());
      } else {
        searchBuilder.query(termQuery._toQuery());
      }


    } else {
      searchBuilder.query(termQuery._toQuery());
    }

    return searchBuilder;
  }

  /**
   * Transformation d'un résultat de recherche ES en texte consultable. <br/>
   * Attention ! Pré-requis le résultat de recherche passé en paramètre ne doit contenir qu'un
   * résultat au plus.
   *
   * @param esResponse
   * @return
   * @throws NullPointerException
   *            Si <code>esResponse</code> est null
   * @throws IllegalArgumentException
   *            Si <code>esResponse</code> contient plus d'un résultat
   */
  @Override
  public ConsultJorfResponse transform(SearchResponse<FlatTexteVersion> esResponse, Object... args) {
    EngineValidate.notNull(esResponse);
    EngineValidate.isTrue(esResponse.hits().total().value() == 1);

    Hit<FlatTexteVersion> firstHit = esResponse.hits().hits().getFirst();

    FlatTexteVersion esText = firstHit.source();
    logger.debug("esText :"+esText);

    Map<String, List<String>> esHlight= firstHit.highlight();
    logger.debug("esHlight :"+esHlight);

    Map<String, InnerHitsResult> innerHits = firstHit.innerHits();
    logger.debug("innerHits :"+innerHits);

    long responseTime = esResponse.took();

    ConsultJorfResponse consultJorfResponse = new ConsultJorfResponse(responseTime, esText);
    HighlightProcessService.highlightProcess(
      consultJorfResponse,
      esHlight,
      innerHits,
      JorfConfiguration.HIGHLIGHT_FIELDS_CONSULTATION,
      JorfConfiguration.HIGHLIGHT_NESTED_FIELDS_CONSULTATION
    );
    return consultJorfResponse;
  }


  /**
   * <p>Methode permettant de construire un {@code SearchSourceBuilder} contenant la requete à exécuter.</p>
   * @param fields Liste de 1 à N champs cote ElasticSearch.
   * @param value Valeur a recherche pour les champs contenus dans {@code fields}.
   * @return La requete à exécuter dans ElasticSearch.
   */
  public SearchRequest.Builder buildQueryWithFields(SearchRequest.Builder searchBuilder, List<String> fields, String value) {
    searchBuilder.query(QueryBuilderUtils.buildValueFromFields(fields, value));
    return searchBuilder;
  }

  @Override
  public EsIndexEnum[] getIndex() {
    return INDEXES;
  }


}
