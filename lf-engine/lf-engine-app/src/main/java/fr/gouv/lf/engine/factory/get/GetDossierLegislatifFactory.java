package fr.gouv.lf.engine.factory.get;

import co.elastic.clients.elasticsearch._types.query_dsl.TermQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.dl.DossierLegislatif;
import fr.gouv.lf.engine.api.model.response.consult.ConsultDossierLegislatifResponse;
import org.springframework.stereotype.Component;

@Component
public class GetDossierLegislatifFactory extends AbstractGetFactory<DossierLegislatif> {

  private static final EsIndexEnum[] INDEXES = new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_DOSSIER_LEGISLATIF };

  public GetDossierLegislatifFactory() {
    // NOP
  }

  @Override
  public SearchRequest.Builder buildQuery(SearchRequest.Builder searchBuilder, Object... args) {
    EngineValidate.notNull(args);
    EngineValidate.notEmpty(args);
    EngineValidate.isTrue(args.length == 1);

    EngineValidate.isInstanceOf(String.class, args[0]);

    String dossierLegislatifId = (String) args[0];

    EngineValidate.notBlank(dossierLegislatifId);

    searchBuilder.query(TermQuery.of(tq -> tq.field("id").value(dossierLegislatifId))._toQuery());

    return searchBuilder;
  }

  @Override
  public ConsultDossierLegislatifResponse transform(SearchResponse<DossierLegislatif> esResponse, Object... args) {
    EngineValidate.notNull(esResponse);
    ConsultDossierLegislatifResponse response = new ConsultDossierLegislatifResponse();
    if (esResponse.hits().total().value() == 1) {
      Hit<DossierLegislatif> firstHit = esResponse.hits().hits().getFirst();

      DossierLegislatif dossierLegislatif;
      try {
        dossierLegislatif = firstHit.source();
      } catch (Exception e) {
        throw new RuntimeException(e);
      }
      response.setDossierLegislatif(dossierLegislatif);
      response.setExecutionTime(esResponse.took());
    }
    return response;
  }

  @Override
  public EsIndexEnum[] getIndex() {
    return INDEXES;
  }
}
