package fr.gouv.lf.engine.factory.get;

import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.RangeQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.conteneur.FullConteneur;
import fr.gouv.lf.engine.api.model.response.consult.GetJorfContResponse;
import fr.gouv.lf.engine.service.QueryUtil;
import fr.gouv.lf.search.enums.EsField;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@JsonIgnoreProperties(ignoreUnknown = true)
public class GetLastJorfContFactory extends AbstractGetFactory<FullConteneur> {

  private static final EsIndexEnum[] INDEXES = new EsIndexEnum[] {
    EsIndexEnum.DATA_NEXT_JORF_CONT };

  /**
   * Constructeur privé
   */
  public GetLastJorfContFactory() {
    // NOP
  }

  @Override
  public SearchRequest.Builder buildQuery(SearchRequest.Builder searchBuilder, Object... args) {
    int resultNumber = 1;
    if (args.length != 0) {
      EngineValidate.isInstanceOf(Integer.class, args[0]);
      resultNumber = (int) args[0];
    }

    searchBuilder.query(
      RangeQuery.of(rq -> rq.date(drq -> drq.field("datePubli")
        .lt(""+LegifranceDateUtils.getNullValue().getTime()))
      )._toQuery()
    );

    QueryUtil.getInstance().buildSort(searchBuilder, "datePubli", SortOrder.Desc);
    QueryUtil.getInstance().buildSort(searchBuilder, EsField.NUM.getEsFieldName(), SortOrder.Desc);

    searchBuilder.source(sc -> sc.fetch(true));

    QueryUtil.getInstance().buildSize(searchBuilder, resultNumber);

    return searchBuilder;
  }

  /**
   * Transformation d'un résultat de recherche ES en conteneur. <br/>
   *
   * @param esResponse
   *            La réponse du moteur
   * @return    La réponse transfomée
   * @throws NullPointerException
   *            Si <code>esResponse</code> est null
   * @throws IllegalArgumentException
   *            Si <code>esResponse</code> contient plus d'un résultat
   */
  @Override
  public GetJorfContResponse transform(SearchResponse<FullConteneur> esResponse, Object... args) {
    EngineValidate.notNull(esResponse);
    GetJorfContResponse response = new GetJorfContResponse();

    List<Hit<FullConteneur>> hits = esResponse.hits().hits();
    try {
      if (!hits.isEmpty()) {
        for (Hit<FullConteneur> hit : hits) {
          response.getContainers().add(hit.source());
        }
      }
    } catch (Exception e) {
      throw new RuntimeException(e);
    }

    long responseTime = esResponse.took();
    response.setExecutionTime(responseTime);
    return response;
  }

  @Override
  public EsIndexEnum[] getIndex() {
    return INDEXES;
  }

}
