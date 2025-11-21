package fr.gouv.lf.engine.factory.get;

import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Highlight;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.google.common.collect.ImmutableSet;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.nomenclature.Nomenclature;
import fr.gouv.lf.engine.api.model.request.consult.JuriPlanClassementRequest;
import fr.gouv.lf.engine.api.model.response.consult.GetListPlanClassementJuriResponse;
import fr.gouv.lf.engine.service.QueryUtil;
import fr.gouv.lf.engine.util.TransformUtils;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.fond.HighlightFieldConfiguration;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class GetPlanClassementJuriFactory extends AbstractGetFactory<Nomenclature> {

  private static final EsIndexEnum[] INDEXES_JURI = new EsIndexEnum[] { EsIndexEnum.DATA_NOMENCLATURE_JURI };
  private static final EsIndexEnum[] INDEXES_CETA = new EsIndexEnum[] { EsIndexEnum.DATA_NOMENCLATURE_CETA };

  /**
   * 	HIGHLIGHT_FIELDS_CONSULTATION used when we want to do highlight on consultation
   * */
  public static final ImmutableSet<HighlightFieldConfiguration> HIGHLIGHT_FIELDS = ImmutableSet
    .<HighlightFieldConfiguration>builder()
    .addAll(HighlightFieldConfiguration.standardHighlightWithCustomConfig(0, 0,
      EsField.PDC_LIBELLE_ARBO,
      EsField.PDC_LIBELLE_ARBO_SEARCH,
      EsField.PDC_LIBELLE_ARBO_AUTOCOMPLETION))
    .build();

  /**
   * Constructeur privé
   */
  protected GetPlanClassementJuriFactory() {
    // NOP
  }

  private static class GetPlanClassementJuriFactoryHolder {
    private GetPlanClassementJuriFactoryHolder() {
      // NOP
    }

    private static final GetPlanClassementJuriFactory instance = new GetPlanClassementJuriFactory();
  }

  public static GetPlanClassementJuriFactory getInstance() {
    return GetPlanClassementJuriFactoryHolder.instance;
  }

  @Override
  public SearchRequest.Builder buildQuery(SearchRequest.Builder searchBuilder, Object... args) {
    return searchBuilder;
  }

  public SearchRequest.Builder buildQueryPdc(Object... args) {
    EngineValidate.notNull(args);
    EngineValidate.notEmpty(args);

    EngineValidate.isInstanceOf(JuriPlanClassementRequest.class, args[0]);

    JuriPlanClassementRequest request = (JuriPlanClassementRequest) args[0];

    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(getIndex(request.getFond()));
    BoolQuery.Builder boolQuery;

    // lorsqu'on fait une recherche par niveau
    if(request.isSearchByNiveau()){
      BoolQuery.Builder boolQuerySearchByNiveau = new BoolQuery.Builder();

      if(request.getNiveau()==0){     // lorsqu'on se trouve au niveau 0
        boolQuerySearchByNiveau.must(MatchQuery.of(mq -> mq.field("niveau").query("0"))._toQuery());
        boolQuery = boolQuerySearchByNiveau;
      }else{
        boolQuerySearchByNiveau.must(MatchQuery.of(mq -> mq.field("parent").query(request.getId()))._toQuery());
        boolQuerySearchByNiveau.must(MatchQuery.of(mq -> mq.field("niveau").query(request.getNiveau()))._toQuery());
        boolQuery = boolQuerySearchByNiveau;
      }
      searchRequest.query(boolQuery.build()._toQuery());
      searchRequest.sort(so -> so.field(fs -> fs.field(EsField.PDC_LIBELLE_NIVEAU_NORMALIZER.getEsFieldName()).order(SortOrder.Asc)));
    }else{
      BoolQuery.Builder boolQuerySearchByLibelle = new BoolQuery.Builder();

      MultiMatchQuery matchQuery = MultiMatchQuery.of(mmq -> mmq
        .fields(List.of(
          request.getLibelle(),
          EsField.PDC_LIBELLE_NIVEAU_AUTOCOMPLETION.getEsFieldName(),
          EsField.PDC_LIBELLE_NIVEAU_SEARCH.getEsFieldName())
        )
        .type(TextQueryType.CrossFields)
        .operator(Operator.And)
      );

      boolQuerySearchByLibelle.must(matchQuery._toQuery());

      boolQuery = boolQuerySearchByLibelle;

      // Highlight
      List<String> fieldsToHighlight = TransformUtils.extractEsFieldNameToList(HIGHLIGHT_FIELDS);
      Pair<Query, Highlight.Builder> queryAndHighlight = QueryBuilderUtils.buildHighlightConsultationQueryPdc(request.getLibelle(),boolQuery,fieldsToHighlight);
      searchRequest.query(queryAndHighlight.getLeft());
      searchRequest.highlight(queryAndHighlight.getRight().build());
      searchRequest.sort(so -> so.field(fs -> fs.field(EsField.PDC_LIBELLE_ARBO_NORMALIZER.getEsFieldName()).order(SortOrder.Asc)));
    }

    searchRequest.size(50);
    searchRequest.from((request.getPage()-1)*50);

    searchRequest.source(sc -> sc.fetch(true));

    return searchRequest;
  }

  /**
   * Transformation d'un résultat de recherche ES en GetJosResponse. <br/>
   *
   * @param esResponse
   * @return
   * @throws NullPointerException
   *            Si <code>esResponse</code> est null
   * @throws IllegalArgumentException
   *            Si <code>esResponse</code> contient plus d'un résultat
   */
  @Override
  public GetListPlanClassementJuriResponse transform(SearchResponse<Nomenclature> esResponse, Object... args) {
    EngineValidate.notNull(esResponse);
    GetListPlanClassementJuriResponse response = new GetListPlanClassementJuriResponse();
    if (esResponse.hits().total().value() > 0) {
      for (Hit<Nomenclature> hit : esResponse.hits().hits()) {
        Nomenclature planClassement = hit.source();
        planClassement.setLibelleArbo(getLibelleArboHighlightFromHit(planClassement.getLibelleArbo(), hit.highlight()));
        response.getListPlanClassementJuri().add(planClassement);
      }

    }
    long responseTime = esResponse.took();
    response.setExecutionTime(responseTime);
    response.setTotalNbResult(esResponse.hits().total().value());
    return response;
  }


  public EsIndexEnum[] getIndex() {return INDEXES_JURI;}

  public EsIndexEnum[] getIndex(String fond) {
    if(fond.equals("cetat") || fond.equals("ceta")) {
      return INDEXES_CETA;
    }
    return INDEXES_JURI;
  }

  private static String getLibelleArboHighlightFromHit(String defaultLib, Map<String, List<String>> highlightFieldsMap) {
    List<String> libelle = highlightFieldsMap.get(EsField.PDC_LIBELLE_ARBO_AUTOCOMPLETION.getEsFieldName());
    if (libelle != null && !libelle.isEmpty()) {
      return libelle.getFirst();
    }
    return defaultLib;
  }
}
