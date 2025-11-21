package fr.gouv.lf.engine.factory.list;


import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.ResponseBody;
import fr.gouv.lf.commons.core.bundle.ValidationProperties;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.dl.DossierLegislatif;
import fr.gouv.lf.engine.api.model.request.list.DossiersLegislatifsRequest;
import fr.gouv.lf.engine.api.model.response.list.DossierLegislatifResult;
import fr.gouv.lf.engine.api.model.response.list.DossiersLegislatifsListResponse;
import fr.gouv.lf.engine.service.QueryUtil;
import fr.gouv.lf.engine.transformer.ListTransformer;
import fr.gouv.lf.search.enums.EsField;

public class ListDossierLegislatifFactory {

  private ListDossierLegislatifFactory() {
  }

  private static class ListDossierLegislatifFactoryHolder {
      private static final ListDossierLegislatifFactory INSTANCE = new ListDossierLegislatifFactory();

      private ListDossierLegislatifFactoryHolder() {
      }
  }

  public static ListDossierLegislatifFactory getInstance() {
      return ListDossierLegislatifFactoryHolder.INSTANCE;
  }

  public SearchRequest.Builder build(DossiersLegislatifsRequest request) {
      EngineValidate.notNull(request, ValidationProperties.REQUEST_NULL);
      EngineValidate.isTrue(request.getLegislatureId() != 0,
            ValidationProperties.REQUEST_FIELD_NULL, "Identifiant de legislature");
      EngineValidate.notNull(request.getType(), ValidationProperties.REQUEST_FIELD_NULL, "Type");

      SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(EsIndexEnum.DATA_NEXT_DOSSIER_LEGISLATIF);

      BoolQuery.Builder query = new BoolQuery.Builder();

      // -- TYPE
      final String type;
      switch (request.getType()) {
      case LOI_PUBLIEE:
        type = "LOI_PUBLIEE";
        break;
      case ORDONNANCE_PUBLIEE:
        type = "ORDONNANCE_PUBLIEE";
        break;
      case PROJET_LOI:
        type = "PROJET_LOI";
        break;
      case PROPOSITION_LOI:
        type = "PROPOSITION_LOI";
        break;
      default:
    	type = null;
      }
      query.filter(fq -> fq.term(tq -> tq.field("type").value(type)));

      // -- ID LEGISLATURE
      query.filter(fq -> fq.term(tq -> tq.field("legislature.id").value(request.getLegislatureId())));

      // -- SEARCH TEXT
      // TODO

      // Set query
      searchRequest.query(query.build()._toQuery());

      // SIZE
      searchRequest.size(100);

      searchRequest.sort(so -> so.field(fs -> fs.field("dateCreation").order(SortOrder.Desc)));
      searchRequest.sort(so -> so.field(fs -> fs.field(EsField.TITRE.getEsFieldName()).order(SortOrder.Desc)));

      return searchRequest;
  }

  public DossiersLegislatifsListResponse transform(ResponseBody<DossierLegislatif> response) {
      DossiersLegislatifsListResponse result = new DossiersLegislatifsListResponse();

      result.setExecutionTime(response.took());

      if (response.hits().total().value() > 0) {
        for (Hit<DossierLegislatif> searchHit : response.hits().hits()) {
            DossierLegislatif dl = ListTransformer.transforDossierLegislatif(searchHit);
            if (dl != null) {
              if (result.getLegislature() == null) {
                  result.setLegislature(dl.getLegislature());
              }

              DossierLegislatifResult dossierLegilsatifResult = ListTransformer.transformDossierLegislatifResult(dl);
              result.getDossiersLegislatifs().add(dossierLegilsatifResult);
            }
        }
      }

      return result;

  }
}
