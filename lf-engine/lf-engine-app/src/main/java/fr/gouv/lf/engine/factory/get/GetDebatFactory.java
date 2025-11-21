package fr.gouv.lf.engine.factory.get;

import co.elastic.clients.elasticsearch._types.query_dsl.TermQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import fr.gouv.lf.commons.core.bundle.ValidationProperties;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.debat.Debat;
import fr.gouv.lf.engine.api.model.response.consult.ConsultDebatResponse;
import org.springframework.stereotype.Component;

@Component
public class GetDebatFactory extends AbstractGetFactory<Debat> {

  private static final EsIndexEnum[] INDEXES = new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_DEBAT };

  public GetDebatFactory() {
    // Constructeur prive.
  }

  @Override
  public EsIndexEnum[] getIndex() {
    return INDEXES;
  }

  @Override
  public SearchRequest.Builder buildQuery(SearchRequest.Builder searchBuilder, Object... args) {
    EngineValidate.notNull(args);
    EngineValidate.notEmpty(args);
    EngineValidate.isTrue(args.length == 1);
    EngineValidate.isInstanceOf(String.class, args[0]);
    String id = (String) args[0];

    searchBuilder.query(TermQuery.of(tq -> tq.field("attachmentUrl").value(id))._toQuery());

    searchBuilder.source(sc -> sc.fetch(Boolean.TRUE));

    return searchBuilder;
  }

  @Override
  public ConsultDebatResponse transform(SearchResponse<Debat> esResponse, Object... args) {
    EngineValidate.notNull(esResponse, ValidationProperties.REQUEST_NULL);
    EngineValidate.isTrue(esResponse.hits().total().value() == 1, ValidationProperties.RESPONSE_RESULTS_SIZE, 1);
    Hit<Debat> hit = esResponse.hits().hits().getFirst();
    ConsultDebatResponse response = new ConsultDebatResponse();

    try {
      response.setDebat(hit.source());
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
    long responseTime = esResponse.took();
    response.setExecutionTime(responseTime);
    return response;
  }

}
