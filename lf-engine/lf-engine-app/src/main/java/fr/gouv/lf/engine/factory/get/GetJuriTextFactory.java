package fr.gouv.lf.engine.factory.get;

import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.TermQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Highlight;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.google.common.collect.ImmutableSet;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.texte.TexteSimple;
import fr.gouv.lf.engine.api.model.response.consult.ConsultJuriTextResponse;
import fr.gouv.lf.engine.service.HighlightProcessService;
import fr.gouv.lf.engine.util.TransformUtils;
import fr.gouv.lf.search.fond.HighlightFieldConfiguration;
import fr.gouv.lf.search.fond.juri.JuriConfiguration;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import fr.gouv.lf.search.util.StringOperationsUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class GetJuriTextFactory extends AbstractGetFactory<TexteSimple> {

  private static final Logger logger = LoggerFactory.getLogger(GetJuriTextFactory.class);
  private static final EsIndexEnum[] INDEXES = new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_JURI };

  /**
   * Constructeur privé
   */
  public GetJuriTextFactory() {
    // NOP
  }

  @Override
  public SearchRequest.Builder buildQuery(SearchRequest.Builder searchBuilder, Object... args) {
    EngineValidate.notNull(args);
    EngineValidate.notEmpty(args);
    EngineValidate.isTrue(args.length <= 2);

    EngineValidate.isInstanceOf(String.class, args[0]);

    String id = (String) args[0];
    TermQuery termQuery = new TermQuery.Builder().field("id").value(id).build();

    if(args.length==2) {
      EngineValidate.isInstanceOf(String.class, args[1]);
      String searchedString = (String) args[1];
      EngineValidate.notBlank(searchedString);

      searchedString = StringOperationsUtils.escapeColon(searchedString);

      ImmutableSet<HighlightFieldConfiguration> highlightFieldsConsultation = JuriConfiguration.HIGHLIGHT_FIELDS_CONSULTATION;
      List<String> fieldsToHighlight = TransformUtils.extractEsFieldNameToList(highlightFieldsConsultation);


      Pair<Query, Highlight.Builder> queryAndHighlight = QueryBuilderUtils.buildHighlightConsultationQuery(
        searchedString,
        termQuery,
        fieldsToHighlight,
        List.of()
      );
      searchBuilder.query(queryAndHighlight.getLeft());
      searchBuilder.highlight(queryAndHighlight.getRight().build());
    } else {
      searchBuilder.query(termQuery._toQuery());
    }

    searchBuilder.source(sc -> sc.fetch(true));

    return searchBuilder;
  }

  /**
   * Transformation d'un résultat de recherche ES en conteneur. <br/>
   *
   * @param esResponse
   * @return
   * @throws NullPointerException
   *            Si <code>esResponse</code> est null
   * @throws IllegalArgumentException
   *            Si <code>esResponse</code> contient plus d'un résultat
   */
  @Override
  public ConsultJuriTextResponse transform(SearchResponse<TexteSimple> esResponse, Object... args) {
    EngineValidate.notNull(esResponse);
    EngineValidate.isTrue(esResponse.hits().total().value() == 1);

    Hit<TexteSimple> hit = esResponse.hits().hits().getFirst();
    ConsultJuriTextResponse response = new ConsultJuriTextResponse();

    Map<String, List<String>> esHlight= hit.highlight();
    logger.debug("esHlight :"+esHlight);

    try {
      response.setText(hit.source());
    } catch (Exception e) {
      throw new RuntimeException(e);
    }

    long responseTime = esResponse.took();
    response.setExecutionTime(responseTime);
    HighlightProcessService.highlightProcess(response, esHlight, JuriConfiguration.HIGHLIGHT_FIELDS_CONSULTATION);

    return response;
  }

  @Override
  public EsIndexEnum[] getIndex() {
    return INDEXES;
  }

}
