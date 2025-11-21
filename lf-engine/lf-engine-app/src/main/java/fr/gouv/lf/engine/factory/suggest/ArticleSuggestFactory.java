package fr.gouv.lf.engine.factory.suggest;

import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.aggregations.MaxAggregate;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsAggregate;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsBucket;
import co.elastic.clients.elasticsearch._types.aggregations.TopHitsAggregate;
import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.json.JsonData;
import co.elastic.clients.util.NamedValue;
import fr.gouv.lf.commons.core.enums.SuggestCategory;
import fr.gouv.lf.commons.core.util.ArticleUtil;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.enums.filter.SupplyFilter;
import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.commons.impl.model.article.TextTitle;
import fr.gouv.lf.engine.api.model.request.suggest.SuggestSupplyRequest;
import fr.gouv.lf.engine.api.model.response.suggest.SuggestResponse;
import fr.gouv.lf.engine.api.model.response.suggest.SuggestValue;
import fr.gouv.lf.engine.service.QueryUtil;
import fr.gouv.lf.search.enums.Boost;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.util.ElasticResponseUtil;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.*;

import static fr.gouv.lf.search.enums.Boost.SUGGEST_PATH_TITLE_AUTO_COMPIITION_ART;

public class ArticleSuggestFactory extends AbstractSuggestFactory {

  private static final String MAX_SCORE_AGG = "max_score";
  private static final String ID_AGG = "idAgg";
  private static final String CID_AGG = "cidAgg";

  private static final Set<String> DOC_SOURCE_FIELDS = Set.of(
    EsField.ID.getEsFieldName(),
    EsField.CID.getEsFieldName(),
    EsField.DATE_DEBUT.getEsFieldName(),
    EsField.DATE_FIN.getEsFieldName(),
    EsField.TEXT_TITLE_NATURE.getEsFieldName(),
    EsField.ORIGINE.getEsFieldName(),
    EsField.TEXT_TITLE_TITRE_LONG.getEsFieldName(),
    EsField.TEXT_TITLE_DATE_DEBUT.getEsFieldName(),
    EsField.TEXT_TITLE_DATE_FIN.getEsFieldName(),
    EsField.NUM.getEsFieldName(),
    EsField.SECTION_PARENT_CID.getEsFieldName(),
    EsField.TEXT_TITLE_ID.getEsFieldName()
  );

  private ArticleSuggestFactory() {
  }

  private static class ArticleSuggestFactoryHolder {
    private static final ArticleSuggestFactory INSTANCE = new ArticleSuggestFactory();

    private ArticleSuggestFactoryHolder() {
    }
  }

  public static ArticleSuggestFactory getInstance() {
    return ArticleSuggestFactoryHolder.INSTANCE;
  }

  @Override
  public EsIndexEnum[] getIndex(SuggestSupplyRequest request) {
    return getIndex();
  }

  @Override
  public void buildQuery(SearchRequest.Builder sourceBuilder, SuggestSupplyRequest request) {
    BoolQuery.Builder query = buildSuggestArticleQuery(request.getSearchText());

    query = buildSupplyQuery(request.getSupplies(), query);

    if (query.hasClauses()) {
      sourceBuilder.query(query.build()._toQuery());
    }

    sourceBuilder.source(sc -> sc.fetch(false));
  }

  @Override
  protected BoolQuery.Builder buildSupplyQuery(List<SupplyFilter> supplies, BoolQuery.Builder query) {
    if (supplies != null && !supplies.isEmpty()) {
      BoolQuery.Builder suppliesQuery = new BoolQuery.Builder();

      for (SupplyFilter supply : supplies) {
        BoolQuery.Builder supplyQuery = new BoolQuery.Builder();

        BoolQuery.Builder natureQuery = QueryUtil.getInstance()
          .buildShouldTermsQuery(supply.getNatures(), EsField.TEXT_TITLE_NATURE.getEsFieldName());
        BoolQuery.Builder originQuery = QueryUtil.getInstance()
          .buildShouldTermsQuery(supply.getOrigins(), EsField.ORIGINE.getEsFieldName());

        if (natureQuery != null) {
          supplyQuery.must(natureQuery.build()._toQuery());
        }
        if (originQuery != null) {
          supplyQuery.must(originQuery.build()._toQuery());
        }

        if (supplyQuery.hasClauses()) {
          suppliesQuery.should(supplyQuery.build()._toQuery());
        }

      }

      if (suppliesQuery.hasClauses()) {
        suppliesQuery.minimumShouldMatch("1");
        query.must(suppliesQuery.build()._toQuery());
      }
    }

    return query;
  }

  private BoolQuery.Builder buildSuggestArticleQuery(String searchText) {
    String computedArticleNum = ArticleUtil.computedArticleNum(searchText);
    String computedArticleLetterNum = ArticleUtil.computedArticleLetterNum(searchText);
    String computedLastPart = computedLastPart(searchText);

    BoolQuery.Builder query = new BoolQuery.Builder();

    query.mustNot(TermQuery.of(tq -> tq.field(EsField.TYPE.getEsFieldName()).value("ENTIEREMENT_MODIF"))._toQuery());
    query.must(TermQuery.of(tq -> tq.field(EsField.ETAT.getEsFieldName()).value("VIGUEUR"))._toQuery());
    TermQuery qNumExact = TermQuery.of(tq -> tq.field(EsField.NUM.getEsFieldName()).value(searchText));
    query.should(qNumExact._toQuery());

    if (StringUtils.isNotBlank(computedArticleNum)) {
      TermQuery qNumComputed = TermQuery.of(tq -> tq.field(EsField.COMPUTED_NUMS.getEsFieldName()).value(computedArticleNum));
      query.should(qNumComputed._toQuery()).boost(Boost.SUGGEST_NUMS_WITH_NUM.getWeight());
    }

    if (StringUtils.isNotBlank(computedArticleLetterNum)) {
      TermQuery qNumComputed = TermQuery.of(tq -> tq.field(EsField.COMPUTED_NUMS.getEsFieldName()).value(computedArticleLetterNum)
        .boost(Boost.SUGGEST_NUMS_WITH_LETTER_NUM.getWeight()));
      query.should(qNumComputed._toQuery());
    }

    if (StringUtils.isNotBlank(computedLastPart)) {
      // Nécessaire tant qu'on utilisera QueryString dans la suggestion
      String qTitreSearchValue = QueryUtil.getInstance().computeSearchValue(computedLastPart);
      Query qTitre = QueryBuilderUtils.buildSimpleQueryStringQueryWithCommonsFlag(
        EsField.TEXT_TITLE_TITRE_AUTOCOMPLETION.getEsFieldName(), qTitreSearchValue, Operator.Or,
        SUGGEST_PATH_TITLE_AUTO_COMPIITION_ART.getWeight());
      query.should(qTitre);
    }

    if (!StringUtils.equals(searchText, computedArticleNum) && !StringUtils.equals(searchText, computedArticleLetterNum)
    && !StringUtils.equals(searchText, computedLastPart)) {
      String qTitreFullSearchValue = QueryUtil.getInstance().computeSearchValue(searchText);
      Query qTitreFull = QueryBuilderUtils.buildSimpleQueryStringQueryWithCommonsFlag(
        EsField.TEXT_TITLE_TITRE_AUTOCOMPLETION.getEsFieldName(), qTitreFullSearchValue, Operator.Or,
        SUGGEST_PATH_TITLE_AUTO_COMPIITION_ART.getWeight());
      query.should(qTitreFull);
    }

    if (StringUtils.isNotBlank(searchText)) {
      Query qTitreFull = QueryBuilderUtils.buildSimpleQueryStringQueryWithCommonsFlag(
        EsField.TEXT_TITLE_TITRE_AUTOCOMPLETION.getEsFieldName(), searchText, Operator.Or,
        SUGGEST_PATH_TITLE_AUTO_COMPIITION_ART.getWeight());
      query.should(qTitreFull);
    }

    if (query.hasClauses()) {
      query.minimumShouldMatch("1");
    }

    return query;
  }

  private String computedLastPart(String searchText) {
    String computedSearchNum = ArticleUtil.computedArticleNum(searchText);
    String after = StringUtils.substringAfter(searchText, computedSearchNum);

    after = StringUtils.trim(after);

    return after;
  }

  @Override
  public void buildAggregation(SearchRequest.Builder sourceBuilder) {
    sourceBuilder.aggregations(CID_AGG, agg -> agg.terms(ta -> ta
          .field(EsField.CID.getEsFieldName())
          .order(List.of(NamedValue.of(MAX_SCORE_AGG, SortOrder.Desc)))
          .size(SUGGEST_SIZE)
        )
        .aggregations(ID_AGG, sa1 -> sa1.topHits(tha -> tha
          .source(sc -> sc.filter(sf -> sf.includes(Arrays.asList(getDocSourceFields()))))
					  .sort(so -> so.field(fs -> fs.field(EsField.DATE_DEBUT.getEsFieldName()).order(SortOrder.Desc)))
          .size(1)
        ))
        .aggregations(MAX_SCORE_AGG, sa2 -> sa2.max(ma -> ma.script(s -> s.source("_score"))))
    );
  }

  @Override
  public EsIndexEnum[] getIndex() {
    return new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_ARTICLE };
  }

  @Override
  public String[] getStoredFields() {
    return ArrayUtils.EMPTY_STRING_ARRAY;
  }

  @Override
  public String[] getDocValueFields() {
    return ArrayUtils.EMPTY_STRING_ARRAY;
  }

  @Override
  public String[] getDocSourceFields() {
    return DOC_SOURCE_FIELDS.toArray(new String[0]);
  }

  @Override
  public String[] getOrigins() {
    return new String[] {};
  }

  @Override
  public String[] getNatures() {
    return new String[] {};
  }

  @Override
  public String[] getHighlightFields() {
    return new String[] {};
  }

  public SuggestResponse transform(SearchResponse<?> response) {
    SuggestResponse suggestResponse = new SuggestResponse();

    StringTermsAggregate terms = response.aggregations().get(CID_AGG).sterms();

    long executionTime = response.took();
    long totalResultNumber = response.hits().total().value();
    List<SuggestValue> values = new ArrayList<>();

    for (StringTermsBucket bucket : terms.buckets().array()) {
      TopHitsAggregate topHits = bucket.aggregations().get(ID_AGG).topHits();
      // On récupère directement la sous-agrégation qui a calculé le score max pour ce bucket
      MaxAggregate maxScoreAgg = bucket.aggregations().get(MAX_SCORE_AGG).max();
      float score = (float) maxScoreAgg.value();
      for (Hit<JsonData> hit : topHits.hits().hits()) {

        if (hit.source() != null) {
          Article article = ElasticResponseUtil.getArtileFromSource(hit);
          String id = hit.id();
          String label = getLabel(article);
          String nature = "";
          String idTexte = null;
          if (CollectionUtils.isNotEmpty(article.getTextTitles())) {
            nature = article.getTextTitles().getFirst().getNature();
            idTexte = article.getTextTitles().getFirst().getId();
          }
          String origin = article.getOrigine();

          String section = article.getSectionParentCid();

          Date dateJour = new Date();
          SuggestValue suggestValue = new SuggestValue();
          if (!Float.isNaN(score)) {
            suggestValue.setScore(score);
          }
          suggestValue.setId(id);
          suggestValue.setLabel(label);
          suggestValue.setNature(nature);
          suggestValue.setOrigin(origin);
          suggestValue.setSection(section);
          suggestValue.setIdTexte(idTexte);
          suggestValue.setCategorie(SuggestCategory.ARTICLE);

          computeDate(article, dateJour, suggestValue);
          values.add(suggestValue);
        }
      }
    }

    suggestResponse.getResults().addAll(values);

    suggestResponse.setExecutionTime(executionTime);
    suggestResponse.setTotalResultNumber(totalResultNumber);

    return suggestResponse;
  }

  private String getLabel(Article article) {
    String numLabel;

    // Ajout du numéro de l'article
    if (article.getNum() != null) {
      String num = article.getNum();
      if (StringUtils.isBlank(num)) {
        numLabel = "Article sans numéro";
      } else if (StringUtils.containsIgnoreCase(num, "article") || StringUtils.containsIgnoreCase(
        num, "art")) {
        numLabel = num;
      } else {
        numLabel = String.format("Article %s", num);
      }
    } else {
      numLabel = "Article sans numéro";
    }

    // Calcul du titre de texte le plus pertinent
    Date debutArticle = article.getDateDebut();
    Date finArticle = article.getDateFin();
    String titreArticle = "PAS DE TITRE";

    Date lastDate = null;
    for (TextTitle textTitle : article.getTextTitles()) {
      Date dateDebut = textTitle.getDateDebut();
      Date dateFin = textTitle.getDateFin();
      String titre = textTitle.getTitreLong();
      // Si la date de validité de l'article chevauche la date de validité du texte
      // ET
      // on n'a pas encore sélectionné de titre ou que le titre est plus récent
      if ((LegifranceDateUtils.isDateBeetween(debutArticle, dateDebut,
        dateFin) || LegifranceDateUtils.isDateBeetween(finArticle, dateDebut,
        dateFin)) && (lastDate == null || lastDate.before(dateDebut))) {
        lastDate = dateDebut;
        titreArticle = titre;
      }
    }

    // Ajout du titre du texte au label
    return StringUtils.join(new String[] { numLabel, titreArticle }, " - ");
  }

}
