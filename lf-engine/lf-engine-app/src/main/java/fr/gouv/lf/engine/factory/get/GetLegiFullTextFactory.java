package fr.gouv.lf.engine.factory.get;

import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.search.Highlight;
import com.google.common.collect.ImmutableSet;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.engine.service.QueryUtil;
import fr.gouv.lf.engine.util.LegiSourceIncludeOption;
import fr.gouv.lf.engine.util.TransformUtils;
import fr.gouv.lf.search.fond.HighlightFieldConfiguration;
import fr.gouv.lf.search.fond.code.CodeAllFondConfiguration;
import fr.gouv.lf.search.fond.loda.LodaAllFondConfiguration;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Component
public class GetLegiFullTextFactory extends GetLegiFactory {

  /**
   * Constructeur privé
   */
  public GetLegiFullTextFactory() {
    super();
  }


  @Override
  public SearchRequest.Builder buildQuery(SearchRequest.Builder searchRequest, LegiSourceIncludeOption sourceIncludeOption, String txtId, Date date, String nature, String searchedTxt, boolean isFromSuggest) {
    final SearchRequest.Builder searchSourceBuilder = initSearchSource(searchRequest, "LodaAllFondConfiguration", txtId, date, nature, searchedTxt);
    addIncludesAndExcludesInSources(sourceIncludeOption, searchSourceBuilder);
    return searchSourceBuilder;
  }

  protected SearchRequest.Builder initSearchSource(SearchRequest.Builder searchRequest, String config, String txtId, Date date, String nature, String searchedTxt) {

    if(config != null) {

      EngineValidate.notBlank(txtId);

      List<String> fieldsToHighlight = new ArrayList<>();
      List<String> nestedFieldsToHighlight = new ArrayList<>();

      if("CodeAllFondConfiguration".equals(config)) {

        ImmutableSet<HighlightFieldConfiguration> highlightFieldsConsultation = CodeAllFondConfiguration.HIGHLIGHT_FIELDS_CONSULTATION_CODE;
        fieldsToHighlight = TransformUtils.extractEsFieldNameToList(highlightFieldsConsultation);

      }else if("LodaAllFondConfiguration".equals(config)) {
        //récupération des highlight field et des nested field depuis la configuration
        ImmutableSet<HighlightFieldConfiguration> highlightFieldsConsultation = LodaAllFondConfiguration.HIGHLIGHT_FIELDS_CONSULTATION;
        fieldsToHighlight = TransformUtils.extractEsFieldNameToList(highlightFieldsConsultation);

        ImmutableSet<HighlightFieldConfiguration> highlightNestedFieldsConsultation = LodaAllFondConfiguration.HIGHLIGHT_NESTED_FIELDS_CONSULTATION;
        nestedFieldsToHighlight = TransformUtils.extractEsFieldNameToList(highlightNestedFieldsConsultation);
      }


      BoolQuery.Builder query = new BoolQuery.Builder();

      BoolQuery.Builder boolQuery = new BoolQuery.Builder()
        .should(PrefixQuery.of(pq -> pq.field("id").value(txtId))._toQuery())
        .should(TermQuery.of(tq -> tq.field("cid").value(txtId))._toQuery())
        .minimumShouldMatch("1");

      query.must(boolQuery.build()._toQuery());

      query.must(RangeQuery.of(rq -> rq.date (drq -> drq.field("dateDebutVersion")
        .lte(""+date.getTime())))._toQuery());
      query.must(RangeQuery.of(rq -> rq.date(drq -> drq.field("dateFinVersion")
        .gt(""+date.getTime())))._toQuery());

      //nested query part
      if(!nestedFieldsToHighlight.isEmpty()){


        Optional<NestedQuery.Builder> nestedQueryOptional = QueryBuilderUtils.buildNestedQueryForConsultation(searchedTxt, nestedFieldsToHighlight);
        nestedQueryOptional.ifPresent(builder -> query.should(builder.build()._toQuery()));
      }

      //global highlight query part
      Highlight.Builder globalHighlight = QueryBuilderUtils.createHighlightBuilderWithMultiMatchQuery(searchedTxt, fieldsToHighlight);

      //searchSourceBuilder initialisation with the query
      SearchRequest.Builder searchSourceBuilder = searchRequest.query(query.build()._toQuery());

      if(globalHighlight != null) {
        searchSourceBuilder.highlight(globalHighlight.build());
      }

      return searchSourceBuilder;
    }

    EngineValidate.notBlank(txtId);

    BoolQuery.Builder query = new BoolQuery.Builder();

    BoolQuery.Builder boolQuery = new BoolQuery.Builder()
      .should(PrefixQuery.of(pq -> pq.field("id").value(txtId))._toQuery())
      .should(TermQuery.of(tq -> tq.field("cid").value(txtId))._toQuery())
      .minimumShouldMatch("1");
    query.must(boolQuery.build()._toQuery());

    query.must(RangeQuery.of(rq -> rq.date(drq -> drq.field("dateDebutVersion")
      .lte(""+date.getTime())))._toQuery());
    query.must(RangeQuery.of(rq -> rq.date(drq -> drq.field("dateFinVersion")
      .gt(""+date.getTime())))._toQuery());

    if(StringUtils.isNotBlank(nature)){
      query.must(TermQuery.of(tq -> tq.field("nature").value(nature))._toQuery());
    }

    return searchRequest.query(query.build()._toQuery());
  }

  public SearchRequest.Builder buildTableOfContentsRequest(String config, String txtId, Date date, String nature, String searchedTxt) {
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(EsIndexEnum.DATA_NEXT_SOMMAIRE);

    buildTableOfContentsQuery(searchRequest, config, txtId, date, nature, searchedTxt);

    return searchRequest;
  }

  public SearchRequest.Builder buildTableOfContentsQuery(SearchRequest.Builder searchRequest, String config, String txtId, Date date, String nature, String searchedTxt) {
    final SearchRequest.Builder searchSourceBuilder = initSearchSource(searchRequest, config, txtId, date, nature, searchedTxt);
    searchSourceBuilder.source(sc -> sc.fetch(true));
    return searchSourceBuilder;
  }

}
