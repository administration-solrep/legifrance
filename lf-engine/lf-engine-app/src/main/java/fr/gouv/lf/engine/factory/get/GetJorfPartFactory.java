package fr.gouv.lf.engine.factory.get;

import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.search.Highlight;
import com.google.common.collect.ImmutableSet;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.engine.util.TransformUtils;
import fr.gouv.lf.search.fond.HighlightFieldConfiguration;
import fr.gouv.lf.search.fond.jorf.JorfConfiguration;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class GetJorfPartFactory extends GetJorfFullTextFactory {

  /**
   * Constructeur privé
   */
  public GetJorfPartFactory() {
    // NOP
  }

  @Override
  public SearchRequest.Builder buildQuery(SearchRequest.Builder searchBuilder, Object... args) {
    EngineValidate.notNull(args);
    EngineValidate.notEmpty(args);
    EngineValidate.isTrue(args.length <=2);

    EngineValidate.isInstanceOf(String.class, args[0]);

    String txtId = (String) args[0];

    EngineValidate.notBlank(txtId);

    BoolQuery.Builder query = new BoolQuery.Builder();

    BoolQuery.Builder boolQuery = new BoolQuery.Builder();

    boolQuery.should(PrefixQuery.of(pq -> pq.field("id").value(txtId))._toQuery());
    boolQuery.should(TermQuery.of(tq -> tq.field("cid").value(txtId))._toQuery());
    boolQuery.should(NestedQuery.of(nq -> nq.path("articles")
        .query(BoolQuery.of(bq -> bq
            .should(TermQuery.of(tq -> tq.field("articles.id").value(txtId))._toQuery())
            .should(TermQuery.of(tq -> tq.field("articles.pathCid").value(txtId))._toQuery())
            .minimumShouldMatch("1")
          )._toQuery()
        ).scoreMode(ChildScoreMode.Max)
      )._toQuery()
    );
    boolQuery.minimumShouldMatch("1");

    query.must(boolQuery.build()._toQuery());

    if (args.length==2) {
      EngineValidate.isInstanceOf(String.class, args[1]);
      String searchedString = (String) args[1];

      if (StringUtils.isNotBlank(searchedString)) {
        ImmutableSet<HighlightFieldConfiguration> highlightFieldsConsultation = JorfConfiguration.HIGHLIGHT_FIELDS_CONSULTATION;
        List<String> fieldsToHighlight = TransformUtils.extractEsFieldNameToList(highlightFieldsConsultation);

        ImmutableSet<HighlightFieldConfiguration> highlightNestedFieldsConsultation = JorfConfiguration.HIGHLIGHT_NESTED_FIELDS_CONSULTATION;
        List<String> nestedFieldsToHighlight = TransformUtils.extractEsFieldNameToList(highlightNestedFieldsConsultation);

        Optional<NestedQuery.Builder> optionalNestedQueryConsultation = QueryBuilderUtils.buildNestedQueryForConsultation(searchedString, nestedFieldsToHighlight);
        Highlight.Builder highlightBuilder = QueryBuilderUtils.createHighlightBuilderWithMultiMatchQuery(searchedString, fieldsToHighlight);

        optionalNestedQueryConsultation.ifPresent(builder -> query.should(builder.build()._toQuery()));

        if(highlightBuilder != null) {
          searchBuilder.highlight(highlightBuilder.build());
        }

      }
      searchBuilder.query(query.build()._toQuery());
    } else {
      searchBuilder.query(query.build()._toQuery());
    }

    return searchBuilder;
  }

}
