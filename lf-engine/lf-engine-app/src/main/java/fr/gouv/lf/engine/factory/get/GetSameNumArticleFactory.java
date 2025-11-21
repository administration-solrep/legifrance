package fr.gouv.lf.engine.factory.get;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.TermQuery;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import fr.gouv.lf.commons.core.enums.nature.TextNature;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.commons.impl.model.article.TextTitle;
import fr.gouv.lf.commons.impl.model.chrono.dto.ArticleDTO;
import fr.gouv.lf.engine.api.model.response.consult.SectionsRevisionArticleResponse;
import fr.gouv.lf.search.enums.EsField;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

@Component
public class GetSameNumArticleFactory extends AbstractGetFactory<Article> {

  private static final EsIndexEnum[] INDEXES = new EsIndexEnum[] {
    EsIndexEnum.DATA_NEXT_ARTICLE };

  /**
   * Constructeur privé
   */
  public GetSameNumArticleFactory() {
    // NOP
  }

  public SearchRequest.Builder buildQuery(SearchRequest.Builder searchBuilder, Object... args) {
    // TODO - BRT - 20180219 - voir pour mutualiser avec les liens de citations
    EngineValidate.notNull(args);
    EngineValidate.notEmpty(args);
    EngineValidate.isTrue(args.length == 3);

    EngineValidate.isInstanceOf(String.class, args[0]);
    EngineValidate.isInstanceOf(String.class, args[1]);
    EngineValidate.isInstanceOf(String.class, args[2]);

    String articleCid = (String) args[0];
    String articleNum = (String) args[1];
    String textCid = (String) args[2];

    EngineValidate.notBlank(articleCid);
    EngineValidate.notBlank(articleNum);
    EngineValidate.notBlank(textCid);

    BoolQuery.Builder query = new BoolQuery.Builder();
    query.must(TermQuery.of(tq -> tq.field("textTitles.cid").value(textCid))._toQuery());
    query.must(BoolQuery.of(bq -> bq
        .mustNot(q -> q.term(tq -> tq.field("cid").value(articleCid)))
        .must(q -> q.term(tq -> tq.field(EsField.NUM_SEARCH.getEsFieldName()).value(articleNum)))
      )._toQuery()
    );

    searchBuilder.query(query.build()._toQuery());

    return searchBuilder;
  }

  /**
   * Transformation d'un résultat de recherche ES en texte consultable. <br/>
   * Attention ! Pré-requis : le résultat de recherche passé en paramètre ne doit contenir qu'un
   * résultat au plus.
   *
   * @param esResponse
   * @param args
   * @return
   * @throws NullPointerException
   *            Si <code>esResponse</code> est null
   * @throws IllegalArgumentException
   *            Si <code>esResponse</code> contient plus d'un résultat
   */
  public SectionsRevisionArticleResponse transform(SearchResponse<Article> esResponse, Object... args) {
    EngineValidate.notNull(args);
    EngineValidate.notEmpty(args);
    EngineValidate.isTrue(args.length == 1);
    EngineValidate.isInstanceOf(Date.class, args[0]);
    Date date = (Date) args[0];

    EngineValidate.notNull(esResponse);
    SectionsRevisionArticleResponse response = new SectionsRevisionArticleResponse();
    Map<String, ArticleDTO> mapOldCid = new HashMap<>();
    Map<String, ArticleDTO> mapNewCid = new HashMap<>();

    for (Hit<Article> hit : esResponse.hits().hits()) {
      Article source = hit.source();
      if (source != null) {
        ArticleDTO article = new ArticleDTO();

        String cid = source.getCid();
        String id = source.getId();

        /* [ALM-1120] Les articles portant le même numéro dans d'anciennes versions du code étaient
         * parfois affichés en tant qu'{Article null} dans l'onglet d'affichage des versions.
         */

        List<TextTitle> textTitles = source.getTextTitles();
        if (!textTitles.isEmpty()) {
          TextTitle textTitle = textTitles.getFirst();
          String cidText = textTitle.getCid();
          String nature = textTitle.getNature();
          article.setIdText(cidText);
          if (TextNature.CODE.name().equals(nature)) {
            article.setNature(TextNature.CODE);
          } else {
            article.setNature(TextNature.LODA);
          }
        }
        article.setId(id);
        article.setName("Article " + source.getNum());
        article.setDateDebut(source.getDateDebut());
        article.setDateFin(source.getDateFin() != null ? source.getDateFin() : LegifranceDateUtils.getNullValue());

        if (article.getDateDebut().after(date)) {
          mapNewCid.put(cid, article);
        } else if (article.getDateFin().before(date)) {
          mapOldCid.put(cid, article);
        }
      }
    }
    for (Entry<String, ArticleDTO> entry : mapOldCid.entrySet()) {
      if (!entry.getValue().getNature().equals(TextNature.LODA)) {
        response.getOldTexts().add(entry.getValue());
      }
    }

    for (Entry<String, ArticleDTO> entry : mapNewCid.entrySet()) {
      if (!entry.getValue().getNature().equals(TextNature.LODA)) {
        response.getNewTexts().add(entry.getValue());
      }
    }
    return response;

  }

  @Override
  public EsIndexEnum[] getIndex() {
    return INDEXES;
  }

}
