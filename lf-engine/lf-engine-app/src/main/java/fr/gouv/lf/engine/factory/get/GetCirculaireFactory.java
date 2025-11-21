package fr.gouv.lf.engine.factory.get;

import co.elastic.clients.elasticsearch._types.query_dsl.TermQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Highlight.Builder;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.google.common.collect.ImmutableSet;
import fr.gouv.lf.commons.core.bundle.ValidationProperties;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.circulaire.Circulaire;
import fr.gouv.lf.engine.api.model.response.consult.ConsultCirculaireResponse;
import fr.gouv.lf.engine.service.HighlightProcessService;
import fr.gouv.lf.engine.util.TransformUtils;
import fr.gouv.lf.search.fond.HighlightFieldConfiguration;
import fr.gouv.lf.search.fond.circ.CircConfiguration;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Component
public class GetCirculaireFactory extends AbstractGetFactory<Circulaire> {

  private static final EsIndexEnum[] INDEXES = new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_CIRCULAIRE };

  private static final Logger logger = LoggerFactory.getLogger(GetCirculaireFactory.class);

  /**
   * Constructeur privé
   */
  public GetCirculaireFactory() {
    // NOP
  }


  @Override
  public SearchRequest.Builder buildQuery(SearchRequest.Builder searchBuilder, Object... args) {
    EngineValidate.notNull(args);
    EngineValidate.notEmpty(args);

    String[] excludeFields = new CircConfiguration().getExcludeFields().toArray(new String[0]);

    if(args.length == 2) {

      EngineValidate.isInstanceOf(String.class, args[0]);
      EngineValidate.isInstanceOf(String.class, args[1]);

      String id = (String) args[0];
      String searchedString = (String) args[1];

      ImmutableSet<HighlightFieldConfiguration> highlightFieldsConsultation = CircConfiguration.HIGHLIGHT_FIELDS_CONSULTATION;
      List<String> fieldsToHighlight = TransformUtils.extractEsFieldNameToList(highlightFieldsConsultation);

      //global highlight query part
      Builder globalHighlight = QueryBuilderUtils.createHighlightBuilderWithMultiMatchQuery(searchedString, fieldsToHighlight);

      searchBuilder.query(TermQuery.of(tq -> tq.field("id").value(id))._toQuery());

      if(globalHighlight != null) {
        searchBuilder.highlight(globalHighlight.build());
      }
      searchBuilder.source(sc -> sc.filter(sf -> sf.excludes(Arrays.asList(excludeFields))));

      return searchBuilder;

    }
    EngineValidate.isTrue(args.length == 1);

    EngineValidate.isInstanceOf(String.class, args[0]);

    String id = (String) args[0];

    searchBuilder.query(TermQuery.of(tq -> tq.field("id").value(id))._toQuery());

    searchBuilder.source(sc -> sc.filter(sf -> sf.excludes(Arrays.asList(excludeFields))));

    return searchBuilder;
  }

  /**
   * Transformation d'un résultat de recherche ES en conteneur. <br/>
   *
   * @param esResponse Résultat de recherche ES
   * @return Conteneur de réponse de consultation de circulaire
   * @throws NullPointerException     Si <code>esResponse</code> est null
   * @throws IllegalArgumentException Si <code>esResponse</code> contient plus d'un résultat
   */
  @Override
  public ConsultCirculaireResponse transform(SearchResponse<Circulaire> esResponse, Object... args) {
    EngineValidate.notNull(esResponse, ValidationProperties.REQUEST_NULL);
    EngineValidate.isTrue(esResponse.hits().total().value() == 1,
      ValidationProperties.RESPONSE_RESULTS_SIZE, 1);

    Hit<Circulaire> hit = esResponse.hits().hits().getFirst();
    ConsultCirculaireResponse response = new ConsultCirculaireResponse();

    Map<String, List<String>> esHlight= hit.highlight();
    logger.debug("esHlight :"+esHlight);

    Circulaire resultCirculaire;
    try {
      resultCirculaire = hit.source();
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
    if (resultCirculaire.getDateExport() == null && resultCirculaire.getDateDepot() != null) {
      resultCirculaire.setDateExport(resultCirculaire.getDateDepot());
    }
    response.setCirculaire(resultCirculaire);

    long responseTime = esResponse.took();
    response.setExecutionTime(responseTime);

    HighlightProcessService.highlightProcess(response, esHlight, CircConfiguration.HIGHLIGHT_FIELDS_CONSULTATION);
    return response;
  }

  @Override
  public EsIndexEnum[] getIndex() {
    return INDEXES;
  }

}
