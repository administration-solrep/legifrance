package fr.gouv.lf.engine.factory.get;

import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.search.Highlight;
import com.google.common.collect.ImmutableSet;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.engine.util.LegiSourceIncludeOption;
import fr.gouv.lf.engine.util.TransformUtils;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.fond.HighlightFieldConfiguration;
import fr.gouv.lf.search.fond.loda.LodaAllFondConfiguration;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Component
public class GetLegiPartFactory extends GetLegiFactory {

  /**
   * Constructeur privé
   */
  public GetLegiPartFactory() {
    super();
  }


  @Override
  public SearchRequest.Builder buildQuery(SearchRequest.Builder searchBuilder, LegiSourceIncludeOption sourceIncludeOption, String txtId, Date date, String nature, String searchedString, boolean isFromSuggest) {

    EngineValidate.notBlank(txtId);

    BoolQuery.Builder query = new BoolQuery.Builder();

    BoolQuery.Builder boolQuery = new BoolQuery.Builder()
      .should(PrefixQuery.of(pq -> pq.field("id").value(txtId))._toQuery())
      .should(TermQuery.of(tq -> tq.field("cid").value(txtId))._toQuery())
      .should(NestedQuery.of(nq -> nq.path("articles").query(q -> q
            .bool(nbq -> nbq
              .should(TermQuery.of(ntq -> ntq.field("articles.id").value(txtId))._toQuery())
              .should(TermQuery.of(ntq -> ntq.field("articles.cid").value(txtId))._toQuery())
              .should(TermQuery.of(ntq -> ntq.field("articles.pathCid").value(txtId))._toQuery())
              .minimumShouldMatch("1")
            )
          ).scoreMode(ChildScoreMode.Max
          )
        )._toQuery()
      )
      .minimumShouldMatch("1");
    query.must(boolQuery.build()._toQuery());
    query.must(RangeQuery.of(rq -> rq.date(drq -> drq
      .field(isFromSuggest ? EsField.DATE_DEBUT.getEsFieldName() : EsField.DATE_DEBUT_VERSION.getEsFieldName())
      .lte(""+date.getTime())))._toQuery());
    query.must(RangeQuery.of(rq -> rq.date(drq -> drq
      .field(isFromSuggest ? EsField.DATE_FIN.getEsFieldName() : EsField.DATE_FIN_VERSION.getEsFieldName())
      .gt(""+date.getTime())))._toQuery());

    if (StringUtils.isNotBlank(searchedString)) {
      ImmutableSet<HighlightFieldConfiguration> highlightFieldsConsultation = LodaAllFondConfiguration.HIGHLIGHT_FIELDS_CONSULTATION;
      List<String> fieldsToHighlight = TransformUtils.extractEsFieldNameToList(highlightFieldsConsultation);

      ImmutableSet<HighlightFieldConfiguration> highlightNestedFieldsConsultation = LodaAllFondConfiguration.HIGHLIGHT_NESTED_FIELDS_CONSULTATION;
      List<String> nestedFieldsToHighlight = TransformUtils.extractEsFieldNameToList(highlightNestedFieldsConsultation);

      Optional<NestedQuery.Builder> optionalNestedQueryConsultation = QueryBuilderUtils.buildNestedQueryForConsultation(searchedString, nestedFieldsToHighlight);
      Highlight.Builder highlightBuilder = QueryBuilderUtils.createHighlightBuilderWithMultiMatchQuery(searchedString, fieldsToHighlight);

      optionalNestedQueryConsultation.ifPresent(builder -> query.should(builder.build()._toQuery()));

      if(highlightBuilder != null) {
        searchBuilder.highlight(highlightBuilder.build());
      }

    }
    searchBuilder.query(query.build()._toQuery());


    addIncludesAndExcludesInSources(sourceIncludeOption, searchBuilder);

    return searchBuilder;
  }


}
