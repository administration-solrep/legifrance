package fr.gouv.lf.engine.factory.get;

import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.TermQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.google.common.collect.Lists;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.article.Section;
import fr.gouv.lf.engine.api.model.response.consult.GetSectionResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.stream.Collectors;

@Component
public class GetSectionFactory extends AbstractGetFactory<Section> {

  private static final EsIndexEnum[] INDEXES = new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_SECTION };
  private static final Logger logger = LoggerFactory.getLogger(GetSectionFactory.class);

  /**
   * Constructeur privé
   */
  public GetSectionFactory() {
    // NOP
  }

  @Override
  public SearchRequest.Builder buildQuery(SearchRequest.Builder searchBuilder, Object... args) {
    final Date date;
    EngineValidate.notNull(args);
    EngineValidate.notEmpty(args);
    EngineValidate.isTrue(args.length >= 1);

    EngineValidate.isInstanceOf(String.class, args[0]);
    if (args.length > 1) {
      EngineValidate.isInstanceOf(Date.class, args[1]);

      date = (Date) args[1];
    } else {
      date = null;
    }

    String sectionCid = (String) args[0];

    EngineValidate.notBlank(sectionCid);
    BoolQuery.Builder boolQuery = new BoolQuery.Builder();

    if (date != null) {
      boolQuery.filter(q -> q.range(rq -> rq.date(drq -> drq
        .field("dateDebut").lte(""+date.getTime()))));
      boolQuery.filter(q -> q.range(rq -> rq.date(drq -> drq
        .field("dateFin").gt(""+date.getTime()))));
    }
    boolQuery.must(TermQuery.of(tq -> tq.field("cid").value(sectionCid))._toQuery());

    searchBuilder.query(boolQuery.build()._toQuery());

    // On trie par date de début au cas où on ait plus de 1 résultat
    searchBuilder.sort(so -> so.field(fs -> fs.field("dateDebut").order(SortOrder.Asc)));
    return searchBuilder;
  }

  @Override
  public GetSectionResponse transform(SearchResponse<Section> esResponse, Object... args) {

    GetSectionResponse response = new GetSectionResponse();

    if (esResponse.hits().total().value() > 0) {
      Hit<Section> firstHit = esResponse.hits().hits().getFirst();
      if (logger.isWarnEnabled() && esResponse.hits().total().value() > 1) {
        String param = "";
        if (args != null) {
          param = Lists.newArrayList(args).stream().map(Object::toString).collect(Collectors.joining(", "));
        }
        logger.warn("Les paramètres de consultations (' {} ') retournent plus d'un résultat, on choisit d'afficher : {}", param, firstHit.id());
      }

      try {
        response.setSection(firstHit.source());
      } catch (Exception e) {
        throw new RuntimeException(e);
      }

    }
    return response;
  }

  @Override
  public EsIndexEnum[] getIndex() {
    return INDEXES;
  }

}
