package fr.gouv.lf.engine.factory.get;

import co.elastic.clients.elasticsearch._types.query_dsl.TermQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Highlight.Builder;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.google.common.collect.ImmutableSet;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.texte.TexteSimple;
import fr.gouv.lf.engine.api.model.response.consult.ConsultCnilTextResponse;
import fr.gouv.lf.engine.service.HighlightProcessService;
import fr.gouv.lf.engine.util.TransformUtils;
import fr.gouv.lf.search.fond.HighlightFieldConfiguration;
import fr.gouv.lf.search.fond.cnil.CnilConfiguration;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class GetCnilTextFactory extends AbstractGetFactory<TexteSimple> {

  private static final EsIndexEnum[] INDEXES = new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_CNIL };

  private static final Logger logger = LoggerFactory.getLogger(GetCnilTextFactory.class);

  /**
   * Constructeur privé
   */
  public GetCnilTextFactory() {
      // NOP
  }

  @Override
  public SearchRequest.Builder buildQuery(SearchRequest.Builder searchBuilder, Object... args) {
      EngineValidate.notNull(args);
      EngineValidate.notEmpty(args);

      if(args.length == 2){

          EngineValidate.isInstanceOf(String.class, args[0]);
          EngineValidate.isInstanceOf(String.class, args[1]);


          String id = (String) args[0];
          String searchedString = (String) args[1];

          searchBuilder.query(TermQuery.of(tq -> tq.field("id").value(id))._toQuery());

          ImmutableSet<HighlightFieldConfiguration> highlightFieldsConsultation = CnilConfiguration.HIGHLIGHT_FIELDS_CONSULTATION;
        List<String> fieldsToHighlight = TransformUtils.extractEsFieldNameToList(highlightFieldsConsultation);

        //global highlight query part
          Builder globalHighlight = QueryBuilderUtils.createHighlightBuilderWithMultiMatchQuery(searchedString, fieldsToHighlight);

          if(globalHighlight != null) {
        	  searchBuilder.highlight(globalHighlight.build());
          }

          searchBuilder.source(sc -> sc.fetch(true));

          return searchBuilder;


      }
      EngineValidate.isTrue(args.length == 1);

      EngineValidate.isInstanceOf(String.class, args[0]);

      String id = (String) args[0];

      searchBuilder.query(TermQuery.of(tq -> tq.field("id").value(id))._toQuery());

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
  public ConsultCnilTextResponse transform(SearchResponse<TexteSimple> esResponse, Object... args) {
      EngineValidate.notNull(esResponse);
      EngineValidate.isTrue(esResponse.hits().total().value() == 1);

      Hit<TexteSimple> hit = esResponse.hits().hits().getFirst();

      ConsultCnilTextResponse response = new ConsultCnilTextResponse();
      Map<String, List<String>> esHlight= hit.highlight();
      logger.debug("esHlight :"+esHlight);

      try {
        response.setText(hit.source());
      } catch (Exception e) {
        throw new RuntimeException(e);
      }

      long responseTime = esResponse.took();
      response.setExecutionTime(responseTime);
      HighlightProcessService.highlightProcess(response, esHlight, CnilConfiguration.HIGHLIGHT_FIELDS_CONSULTATION);
      return response;
  }

  @Override
  public EsIndexEnum[] getIndex() {
      return INDEXES;
  }

}
