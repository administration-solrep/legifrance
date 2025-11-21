package fr.gouv.lf.search.util;

import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.Time;
import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.search.Highlight;
import co.elastic.clients.elasticsearch.core.search.HighlightField;
import co.elastic.clients.json.JsonpUtils;
import fr.gouv.lf.commons.core.DatePeriod;
import fr.gouv.lf.commons.core.search.dto.*;
import fr.gouv.lf.commons.core.search.enums.Operateur;
import fr.gouv.lf.commons.core.search.enums.RuleType;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.search.enums.TypeRecherche;
import fr.gouv.lf.commons.core.util.ArticleNumberExtractor;
import fr.gouv.lf.commons.core.util.EngineValidate;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.core.util.QueryParserUtil;
import fr.gouv.lf.commons.impl.enums.EsAnalyzerEnum;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.engine.api.model.response.search.SearchResult;
import fr.gouv.lf.engine.service.QueryUtil;
import fr.gouv.lf.search.enums.Boost;
import fr.gouv.lf.search.enums.DecayFunctionConfiguration;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.service.BoosterService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.lucene.analysis.standard.StandardTokenizerImpl;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.StringReader;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static co.elastic.clients.json.SimpleJsonpMapper.INSTANCE_REJECT_UNKNOWN_FIELDS;

public class QueryBuilderUtils {

  private static final String ARTICLES = "articles";

  private static final int INNER_HITS_SIZE = 100;

  private static final Logger logger = LoggerFactory.getLogger(QueryBuilderUtils.class);

  //Explication de la regex:
  // L'objectif de cette regex est de réponde au besoin du mantis 12586 qui consiste en la gestion du tiret
  // On fait face à des limitations elasticsearch lors d'un recherche avec troncature sur des mots comportant le tiret eg: mont-saint-miche?
  // cette recherche retourne 0 docs , cette solution de contourenement permet de préparer les tokens en les séparants mont saint miche?
  // grace à la regex, on enlève le tiret ceci permet d'envoyer la requête et d'obtenir des résultats.
  //Faire très attention en modifier cette regex !!! possible conflit avec les numéro d'articles.
  private static final  String CUSTOM_SEARCH_HYPHEN_CHAR_FILTER_REGEX = "([a-zA-Z]|[a-zA-Z]\\*|[a-zA-Z]\\?)-([a-zA-Z]|\\*[a-zA-Z]|\\?[a-zA-Z])";

  // Regex pour identifier la recherche avancée
  private static final  String SEARCH_ADVANCED_STRING_REGEX = "^\\{\\(@.*\\[";
  private static final Pattern PATTERN_DETECT_ADVANCED_SEARCH = Pattern.compile(SEARCH_ADVANCED_STRING_REGEX);
  //explication de la regex:
  //l'objectif de la regex est de normaliser les recherches sur les numéros d'article en enlevant le . ou l'espace après le point , ou les deux. Exemple L. 111-1 => L111-1
  //le premier bloc est une astuce qui permet de vérifier soit que le terme commence par LO ou y'a un espace avant, autrement la regex ne match pas quand on cherche plusieurs termes avant ou après le numéro d'article. Rajout de la prise en compte des troncatures sur ce bloc la ^\\?| \\?|^\\*| \\*
  //(?:[\\.]?) bloc du point qui est un non capturing group, éliminé si jamais il match
  //(?: ?) bloc de l'espace qui est un non capturing group, éliminé si jamais il match
  //([\\*\\?\\d]+) bloc qui match avec des digits et les troncatures
  //((?:-[\\*\\?\\d]+|-*$)*) ce bloc match avec les tiret - suivi de digit ou troncature. ou bien il fini par tiret (très important parce dans le cas du d'une recherche L111- il ne faut pas séparer L111 et -) mais pour le cas de  L753-7-1-A il faut séparer L753-7-1 et -A
  private static final  String CUSTOM_SEARCH_CHAR_FILTER_REGEX = "(^LO| LO| lo|^lo| Lo|^Lo| lO|^lO|^[aAlLrRdD]| [aAlLrRdD]|^\\?| \\?|^\\*| \\*)(?:[\\.]?)(?: ?)([\\*\\?\\d]+)((?:-[\\*\\?\\da-zA-Z]*)*)";
  private static final  String CUSTOM_SEARCH_CHAR_FILTER_REPLACEMENT = "$1$2$3";
  private static final  String CUSTOM_SEARCH_HYPHEN_CHAR_FILTER_REPLACEMENT = "$1 $2";
  private static final Pattern charFilterPattern = Pattern.compile(CUSTOM_SEARCH_CHAR_FILTER_REGEX);
  private static final Pattern charFilterHyphenPattern = Pattern.compile(CUSTOM_SEARCH_HYPHEN_CHAR_FILTER_REGEX);
  private static final String PRETAG_HIGHLIGHT = "<mark>";
  private static final String POSTTAG_HIGHLIGHT = "</mark>";

  private static final String ANNE_PUBLICATION_BULLETIN = "annePublicationBulletin";

  private static final String DATE_TEXTE = "dateTexte";

  private QueryBuilderUtils() {
  }

  public static Query buildShouldMatchesQuery(String[] values, String field) {
    if (ArrayUtils.isNotEmpty(values)) {
      BoolQuery.Builder query = null;
      if (values != null && values.length > 0) {
        query = new BoolQuery.Builder().minimumShouldMatch("1");
        for (String value : values) {
          if (!StringUtils.isBlank(value)) {
            query.should(MatchQuery.of(mq -> mq
              .field(field)
              .query(value)
              .operator(Operator.Or)
              .prefixLength(0)
              .maxExpansions(50)
              .lenient(false)
              .fuzzyTranspositions(true)
              .autoGenerateSynonymsPhraseQuery(true)
              .zeroTermsQuery(ZeroTermsQuery.None)
              .boost(1.0f)
            )._toQuery());
          }
        }
      }
      return query != null ? query.build()._toQuery() : new MatchAllQuery.Builder().build()._toQuery();
    }
    return new MatchAllQuery.Builder().build()._toQuery();
  }

  public static BoolQuery.Builder buildShouldMatchePhraseQuery(String[] values, String field) {
    EngineValidate.notEmpty(values);

    BoolQuery.Builder query = null;
    if (values != null && values.length > 0) {
      query = new BoolQuery.Builder().minimumShouldMatch("1");
      for (String value : values) {
        if (!StringUtils.isBlank(value)) {
          query.should(MatchPhraseQuery.of(mpq -> mpq.field(field).query(value))._toQuery());
        }
      }
    }
    return query;
  }

  public static Query buildShouldMatchesAllWordsQuery(String[] values, String field) {
    if (ArrayUtils.isNotEmpty(values)) {
      BoolQuery.Builder query = new BoolQuery.Builder().minimumShouldMatch("1").boost(1.0f);
      for (String value : values) {
        if (!StringUtils.isBlank(value)) {
          query.should(MatchQuery.of(mq -> mq
              .field(field)
              .query(value)
              .autoGenerateSynonymsPhraseQuery(true)
              .zeroTermsQuery(ZeroTermsQuery.None)
              .fuzzyTranspositions(true)
              .boost(1.0f)
              .prefixLength(0)
              .operator(Operator.And)
              .maxExpansions(50)
              .lenient(false)
            )._toQuery()
          );
        }
      }
      return query.build()._toQuery();
    }
    return new MatchAllQuery.Builder().build()._toQuery();
  }

  public static Query buildDatePeriodCriteria(DatePeriod date, String dateField) {
    if (date != null) {
      Date start = date.getStart();
      Date end = date.getEnd();
      return buildDatePeriodQuery(dateField, start, end).build()._toRangeQuery()._toQuery();
    }
    return new MatchAllQuery.Builder().build()._toQuery();
  }

  private static DateRangeQuery.Builder buildDatePeriodQuery(String dateField, Date start, Date end) {
    if (start != null && !LegifranceDateUtils.getNullValue().equals(start)) {
      start = LegifranceDateUtils.truncate(start, Calendar.DAY_OF_MONTH);
      if (end != null && !LegifranceDateUtils.getNullValue().equals(end) && !start.equals(end)) {
        end = LegifranceDateUtils.truncate(end, Calendar.DAY_OF_MONTH);
      } else {
        end = LegifranceDateUtils.truncate(start, Calendar.DAY_OF_MONTH);
      }
      end = LegifranceDateUtils.addDays(end, 1);
    } else {
      start = LegifranceDateUtils.truncate(LegifranceDateUtils.getFirstValue(), Calendar.DAY_OF_MONTH);
      end = LegifranceDateUtils.truncate(LegifranceDateUtils.getNullValue(), Calendar.DAY_OF_MONTH);
    }
    return new DateRangeQuery.Builder().field(dateField).gte(""+start.getTime()).lt(""+end.getTime());
  }

  public static Query shouldMultiTerm(String field, Collection<String> values) {
    EngineValidate.notNull(values);
    EngineValidate.notEmpty(values.toArray());

    if (StringUtils.isNotEmpty(field)) {

      List<FieldValue> fieldValues = values.stream().map(FieldValue::of).toList();
      return new TermsQuery.Builder()
        .field(field)
        .terms(ts -> ts.value(fieldValues))
        .boost(1.0f)
        .build()
        ._toQuery();
    }

    return new MatchAllQuery.Builder().build()._toQuery();
  }

  public static BoolQuery.Builder buildBoolMustNot(final Query query) {
    EngineValidate.notNull(query);

    return new BoolQuery.Builder().mustNot(query);
  }

  public static Query buildTermsCriteria(Collection<String> values, String field) {
    if(CollectionUtils.isNotEmpty(values) && field.contains(ANNE_PUBLICATION_BULLETIN)) {
      return buildAnnePublicationBulletinTermsCriteria(values, field).build()._toQuery();
    }
    else if (CollectionUtils.isNotEmpty(values)) {
      return buildCommonTermsCriteria(values, field).build()._toQuery();
    }
    return MatchAllQuery.of(ma -> ma)._toQuery();
  }

  private static BoolQuery.Builder buildAnnePublicationBulletinTermsCriteria(Collection<String> values, String field) {

    String year = values.iterator().next();
    BoolQuery.Builder query;
    BoolQuery.Builder queryNotExistYear;
    BoolQuery.Builder queryExistYear;
    query = new BoolQuery.Builder();

    try {
      SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
      Date start = formatter.parse(year + "-01-01");
      Date end = formatter.parse(year + "-12-31");

      queryNotExistYear = new BoolQuery.Builder()
        .must(bq -> bq.range(r -> r.date(buildDatePeriodQuery(DATE_TEXTE, start, end).build())))
        .must(bq -> bq.bool(new BoolQuery.Builder()
          .mustNot(ExistsQuery.of(eq -> eq.field(ANNE_PUBLICATION_BULLETIN))._toQuery())
          .build())
        );

      List<FieldValue> fieldValues = values.stream().map(FieldValue::of).toList();
      queryExistYear = new BoolQuery.Builder()
        .must(TermsQuery.of(tq -> tq.field(field).terms(ts -> ts.value(fieldValues)))._toQuery());

      query
        .should(queryNotExistYear.build()._toQuery())
        .should(queryExistYear.build()._toQuery());

    } catch (Exception e) {
      logger.error("Impossible de lancer la requête  : {} ", query, e);
      query.must(TermsQuery.of(tq -> tq.field(field)
        .terms(tqf -> tqf.value(values.stream().map(FieldValue::of).toList())))._toQuery());
    }
    return query;
  }

  public static TermsQuery.Builder buildCommonTermsCriteria(Collection<String> values, String field) {
    EngineValidate.notNull(values);
    EngineValidate.notEmpty(values.toArray());

    List<FieldValue> fieldValues = values.stream().map(FieldValue::of).toList();
    return new TermsQuery.Builder().field(field).terms(tq -> tq.value(fieldValues));
  }

  public static Query nestedQuery(String field, BoolQuery.Builder query) {
    if (field.contains(".")) {
      int firstDotIndex = field.indexOf(".");
      String path = field.substring(0, firstDotIndex);
      return new NestedQuery.Builder().path(path)
        .query(nestedQuery(field.substring(firstDotIndex + 1), query))
        .scoreMode(ChildScoreMode.Avg).build().query();
    }
    return query.build()._toQuery();
  }

  public static FunctionScoreQuery.Builder buildAllWordsQuery(CritereDTO critere, Map<String, Float> fields, Operator operator,
                                                              String fieldDate) {
    BoolQuery.Builder query = new BoolQuery.Builder();

    // échapper les deux points ":" dans la valeur du critère
    critere.setValeur(StringOperationsUtils.escapeColon(critere.getValeur()));

    if (StringOperationsUtils.containsWildCard(critere.getValeur())) {
      query.must(QueryBuilderUtils.buildAllWordsQueryWithQueryString(critere, fields, operator).build()._toQuery());
    } else {
      query.must(QueryBuilderUtils.buildAllWordsQuerySimpleQueryString(critere, fields, operator).build()._toQuery());
    }

    query.should(buildAllWordsQueryCommonQuery(critere, fields).build()._toQuery());
    query.should(buildAllWordsQueryMathPhraseQuery(critere, fields).build()._toQuery());
    query.minimumShouldMatch("0");

    return new FunctionScoreQuery.Builder()
      .query(query.build()._toQuery())
      .functions(List.of(buildAllWordsQueryBoost(critere, fieldDate)))
      .boostMode(FunctionBoostMode.Multiply);
  }


  public static FunctionScoreQuery.Builder buildAllWordsQueryWithoutWildcards(CritereDTO critere, Map<String, Float> fields, Operator operator,
                                                                              String fieldDate) {
    BoolQuery.Builder query = new BoolQuery.Builder();
    query.must(QueryBuilderUtils.buildAllWordsQuerySimpleQueryString(critere, fields, operator).build()._toQuery());
    query.should(buildAllWordsQueryCommonQuery(critere, fields).build()._toQuery());
    query.should(buildAllWordsQueryMathPhraseQuery(critere, fields).build()._toQuery());
    query.minimumShouldMatch("0");

    return new FunctionScoreQuery.Builder()
      .query(query.build()._toQuery())
      .functions(List.of(buildAllWordsQueryBoost(critere, fieldDate)))
      .boostMode(FunctionBoostMode.Multiply);
  }

  /**
   * Construit un morceau de requete ES correspondant à une recherche "Tous les
   * mots" qui prend en compte les wildcards
   *
   * @param critere    de recherche (type, valeur, proximité et opérateur interne)
   * @param fields     champs sur lesquel sont appliqués la recherche
   * @param operator   ET si tous les mots doivent être présent, OU si au moins un
   *                   des mots doit être présent
   *
   * @return morceau de requête ES "Tous les mots" associé au criteres, fields et
   *         opérateur fournis
   */
  private static QueryStringQuery.Builder buildAllWordsQueryWithQueryString(CritereDTO critere, Map<String, Float> fields,
                                                                            Operator operator) {

    // Nettoyage de la chaine de caractère
    String valeur = doSanitize(critere, fields);

    // Applique le char_filter non appliqué par ES
    Pair<Boolean, String> pairIsNumArticleAndValue = applyCharFilter(valeur,critere);
    valeur = pairIsNumArticleAndValue.getRight();
    // Application de la proximité
    valeur = getValueWithProximity(valeur, critere.getProximite());

    String valueForQuery = QueryParserUtil.escapeSpecialCharacters(valeur, null);

    // Construction du morceau de requête
    // - QueryStringQuery

    QueryStringQuery.Builder query = new QueryStringQuery.Builder()
      .query(valueForQuery)
      .fields(crerateBoostedFields(fields))
      .analyzeWildcard(Boolean.TRUE)
      .allowLeadingWildcard(Boolean.TRUE)
      .defaultOperator(operator);
    //on force l'analyseur si la chaine de caractère recherchée contient un numéro d'article.
    if(pairIsNumArticleAndValue.getLeft()) {
      query.analyzer(EsAnalyzerEnum.SEARCH_NO_LF_CHAR_FILTER.getName());
    }
    return query;
  }

  /**
   * Construit un morceau de requete ES correspondant à une recherche "Tous les
   * mots"
   *
   * @param critere  de recherche (type, valeur, proximité et opérateur interne)
   * @param fields   champs sur lesquels sont appliqués la recherche
   * @param operator ET si tous les mots doivent être présent, OU si au moins un
   *                 des mots doit être présent
   *
   * @return morceau de requête ES "Tous les mots" associé au criteres, champs et
   *         opérateur fournis
   */

  private static SimpleQueryStringQuery.Builder buildAllWordsQuerySimpleQueryString(CritereDTO critere,
                                                                                    Map<String, Float> fields, Operator operator) {
    // Nettoyage de la chaine de caractère
    String valeur = doSanitize(critere, fields);

    // Applique le char_filter non appliqué par ES
    Pair<Boolean,String> pairIsNumArticleAndValue = applyCharFilter(valeur,critere);
    valeur = pairIsNumArticleAndValue.getRight();
    // Application de la proximité
    valeur = getValueWithProximity(valeur, critere.getProximite());

    // Construction du morceau de requête
    // - SimpleQueryStringQuery
    SimpleQueryStringQuery.Builder query = new SimpleQueryStringQuery.Builder().query(valeur);
    // - Operateur
    query.defaultOperator(operator);
    // - Flags
    query.flags(SimpleQueryStringFlag.Phrase, SimpleQueryStringFlag.Whitespace, SimpleQueryStringFlag.Near);
    // - Champs
    query.fields(crerateBoostedFields(fields));
    //on force l'analyseur si la chaine de caractère recherchée contient un numéro d'article.
    if(pairIsNumArticleAndValue.getLeft()) {
      query.analyzer(EsAnalyzerEnum.SEARCH_NO_LF_CHAR_FILTER.getName());
    }
    return query;
  }

  // Pas de solution Client pour le boost des fields
  private static List<String> crerateBoostedFields(Map<String, Float> fields) {
    List<String> boostedFields = new ArrayList<>();
    for (Map.Entry<String, Float> boostedField : fields.entrySet()) {
      boostedFields.add(boostedField.getKey() + "^" + boostedField.getValue());
    }
    return boostedFields;
  }


  private static String getValueWithProximity(String valeur, Integer proximite) {
    if (proximite != null) {
      valeur = valeur.replaceAll("\"", "");
      valeur = String.format("\"%s\"~%d", valeur, proximite);
    }
    return valeur;
  }

  private static BoolQuery.Builder buildAllWordsQueryCommonQuery(CritereDTO critere, Map<String, Float> fields) {
    BoolQuery.Builder boolQuery = new BoolQuery.Builder();
    Pair<Boolean, String> pairIsNumArticleAndValue = applyCharFilter(critere.getValeur(),critere);
    // On augmente le boost du common query --> * 10
    if(pairIsNumArticleAndValue.getLeft()) {
      fields.forEach((key, value) -> boolQuery.should(
        s -> s.match(ctq -> ctq.field(key)
          .query(pairIsNumArticleAndValue.getRight())
          .analyzer(EsAnalyzerEnum.SEARCH_NO_LF_CHAR_FILTER.getName())
          .boost(Boost.SEARCH_ALL_WORDS_COMMON_TERM.getWeight() * value)
        )
      ));
    } else if (!pairIsNumArticleAndValue.getLeft() && StringUtils.isNotBlank(critere.getValeur())){
      fields.forEach((key, value) -> boolQuery.should(
        s -> s.match(ctq -> ctq.field(key)
          .query(critere.getValeur())
          .boost(Boost.SEARCH_ALL_WORDS_COMMON_TERM.getWeight() * value)
        )
      ));
    }

    return boolQuery;
  }

  private static BoolQuery.Builder buildAllWordsQueryMathPhraseQuery(CritereDTO critere, Map<String, Float> fields) {
    BoolQuery.Builder boolQuery = new BoolQuery.Builder();

    Pair<Boolean, String> pairIsNumArticleAndValue = applyCharFilter(critere.getValeur(),critere);
    // On maximise le boost du match phrase => * 100
    if(pairIsNumArticleAndValue.getLeft()) {
      fields.forEach((key, value) -> boolQuery.should(
          MatchPhraseQuery.of(mpq -> mpq.field(key)
            .query(pairIsNumArticleAndValue.getRight())
            .boost(Boost.SEARCH_ALL_WORDS_MATCH_PHRASE.getWeight() * value)
          )._toQuery()
        )
      );

    } else {
      fields.forEach((key, value) -> boolQuery.should(
          MatchPhraseQuery.of(mpq -> mpq.field(key)
            .query(critere.getValeur())
            .boost(Boost.SEARCH_ALL_WORDS_MATCH_PHRASE.getWeight() * value)
          )._toQuery()
        )
      );
    }
    return boolQuery;
  }

  private static FunctionScore[] buildAllWordsQueryBoost(CritereDTO critere, String fieldDate) {

    List<FunctionScore> list = new ArrayList<>();

    // Déboost rectificatifs
    // --> les NOR se terminant par Z, F ou H
    FunctionScore rectificatifDeboost = new FunctionScore.Builder()
      .filter(q -> q.regexp(rq -> rq.field(EsField.NOR.getEsFieldName()).value(".*[ZFH]")))
      .weight(0.9d)
      .build();
    list.add(rectificatifDeboost);

    if (StringUtils.isNoneBlank(fieldDate)) {
      // Critères par défault pour pertinence
      // Boost sur les dates les plus récentes
      FunctionScore dateScore = new FunctionScore.Builder()
        .filter(q -> q.matchAll(ma -> ma))
        .exp(createExponentialDecayFunction(fieldDate, LocalDateTime.now()).exp())
        .build()
        ;
      list.add(dateScore);
    }

    String searchValue = critere.getValeur();
    if (StringUtils.isNoneEmpty(searchValue)) {
      // Boost sur les natures
      final String cleanSearchValue = forceSanitize(searchValue, false);
      FunctionScore natureScore = new FunctionScore.Builder()
        .filter(q -> q.bool(bq -> bq
          .must(buildSimpleQueryStringQueryWithNoFlag(EsField.NATURE_SEARCH.getEsFieldName(), cleanSearchValue, Operator.Or)))
        )
        .weight(50d)
        .build();

      list.add(natureScore);

      // Boost sur les appellations (qui doivent être priorisés et remontés avant les natures de textes)
      natureScore = new FunctionScore.Builder()
        .filter(q -> q.bool(bq -> bq
          .must(buildSimpleQueryStringQueryWithNoFlag(EsField.APPELLATIONS_SUGGEST.getEsFieldName(), cleanSearchValue, Operator.Or)))
        )
        .weight(100d)
        .build()
      ;
      list.add(natureScore);
    }

    return list.toArray(new FunctionScore[0]);
  }

  public static Query buildSimpleQueryStringQueryWithNoFlag(String field, String searchValue, Operator operator) {

    if (StringUtils.isNotEmpty(searchValue)) {
      return new SimpleQueryStringQuery.Builder()
        .fields(field)
        .query(searchValue)
        .defaultOperator(operator)
        .flags(SimpleQueryStringFlag.None)
        .fuzzyPrefixLength(0)
        .analyzeWildcard(false)
        .fuzzyTranspositions(true)
        .autoGenerateSynonymsPhraseQuery(true)
        .boost(5.0f)
        .build()
        ._toQuery();
    }
    return new MatchAllQuery.Builder().build()._toQuery();
  }

  public static Query buildSimpleQueryStringQueryWithNoFlag(String field, List<String> values, Operator operator) {
    if (CollectionUtils.isNotEmpty(values)) {
      if (values.size() == 1) {
        return buildSimpleQueryStringQueryWithNoFlag(field, values.getFirst(), operator);
      }
      BoolQuery.Builder query = new BoolQuery.Builder();
      values.forEach(stringValue -> query
        .should(buildSimpleQueryStringQueryWithNoFlag(field, stringValue, operator))
      );
      return query.build()._toQuery();
    }
    return new MatchAllQuery.Builder().build()._toQuery();
  }

  public static Query buildSimpleQueryStringQueryWithNoFlag(Map<String, Float> fields, String value, Operator operator) {
    if (StringUtils.isNotEmpty(value)) {
      return new SimpleQueryStringQuery.Builder()
        .fields(fields.keySet().stream().toList())
        .query(value)
        .flags(SimpleQueryStringFlag.None)
        .analyzeWildcard(false)
        .fuzzyTranspositions(true)
        .autoGenerateSynonymsPhraseQuery(true)
        .boost(1.0f)
        .fuzzyPrefixLength(0)
        .fuzzyMaxExpansions(50)
        .defaultOperator(operator)
        .build()
        ._toQuery();
    }
    return new MatchAllQuery.Builder().build()._toQuery();
  }

  public static BoolQuery.Builder buildExactDateCriteria(Date singleDate, String field) {
    Date truncateDate = LegifranceDateUtils.truncate(singleDate, Calendar.DAY_OF_MONTH);

    BoolQuery.Builder dateQueryBuilder = new BoolQuery.Builder();

    dateQueryBuilder.must(TermQuery.of(tq -> tq.field(field).value(truncateDate.toString()).boost(1.0f))._toQuery());

    return dateQueryBuilder;
  }

  public static Query buildSimpleQueryStringCriteria(List<String> values, String field, Operator operator) {
    if (CollectionUtils.isNotEmpty(values)) {
      if (values.size() == 1) {
        return buildSimpleQueryStringCriteria(values.getFirst(), field, operator);
      }
      BoolQuery.Builder query = new BoolQuery.Builder();
      values.forEach(stringValue -> query
        .should(buildSimpleQueryStringCriteria(stringValue, field, operator))
      );
      return query.build()._toQuery();
    }

    return new MatchAllQuery.Builder().build()._toQuery();
  }

  private static Query buildSimpleQueryStringCriteria(String value, String field, Operator operator) {
    if (StringUtils.isNotEmpty(value)) {
      return new SimpleQueryStringQuery.Builder()
        .fields(field)
        .query(value)
        .defaultOperator(operator)
        .flags(SimpleQueryStringFlag.Phrase, SimpleQueryStringFlag.Whitespace)
        .boost(1.0f)
        .fuzzyPrefixLength(0)
        .fuzzyMaxExpansions(50)
        .fuzzyTranspositions(true)
        .analyzeWildcard(false)
        .autoGenerateSynonymsPhraseQuery(true)
        .build()
        ._toQuery();
    }
    return new MatchAllQuery.Builder().build()._toQuery();
  }

  public static Query buildWildcardCriteria(List<String> values, String field) {
    if (CollectionUtils.isNotEmpty(values)) {
      if (values.size() == 1) {
        return buildWildcardCriteria(values.getFirst(), field);
      }

      BoolQuery.Builder builder = new BoolQuery.Builder();
      values.forEach(stringValue -> builder.should(buildWildcardCriteria(stringValue, field)));
      return builder.build()._toQuery();
    }
    return new MatchAllQuery.Builder().build()._toQuery();
  }

  public static Query buildWildcardCriteria(String value, String field) {
    if (StringUtils.isNotEmpty(value)) {
      if (value.startsWith("*")) {
        logger.warn("la query wildcard utilisée avec la valeur '{}' peut poser des problèmes de performances", value);
      }
      return new WildcardQuery.Builder()
        .field(field)
        .value(value)
        .wildcard(value)
        .boost(1.0f)
        .build()
        ._toQuery();
    }
    return new MatchAllQuery.Builder().build()._toQuery();
  }

  public static String doSanitize(CritereDTO critere, Map<String, Float> fields) {
    String valeur = critere.getValeur();

    // /!\ IMPORTANT : la valeur de la recherche du simpleQueryString doit être
    // nettoyée à cause
    // de la combinaison
    // - requete multi champ
    // - utilisation du flag whitespace
    // - introduction de caractère spéciaux
    // --> dans notre cas, on peut tester : le multi champs
    // --> on ne teste pas : le white space (il est forcément présent dans notre
    // configuration) et
    // les méta caractère (on considère qu'ils sont potentiellement présent)
    if (fields.size() > 1) {
      valeur = forceSanitize(valeur, true);
    }
    return valeur;
  }

  public static String forceSanitize(String valeur, boolean phraseActivated) {
    try {
      return sanitize(valeur, phraseActivated);
    } catch (IOException e) {
      logger.error(
        "Impossible de nettoyer la requête dans le cadre de la construction de la \"simpleQueryString\" : {} - ",
        valeur, e);
    }
    return valeur;
  }

  /**
   * Permet de créer un boost spécifique dans le cas ou on retrouve un numéro d'article et un titre
   *
   * @param splitRecherche map contenant le texte de la recherche découpé
   * @return
   */
  public static FunctionScore createBoosterQueryNumArticle(Map<String, String> splitRecherche) {
    if(!splitRecherche.isEmpty() && ArticleNumberExtractor.isValidNumeroArticle(splitRecherche)) {
      String numArticle = StringUtils.join(splitRecherche.get(ArticleNumberExtractor.KEY_LETTRE), splitRecherche.get(ArticleNumberExtractor.KEY_NUMERO));
      String titre = splitRecherche.get(ArticleNumberExtractor.KEY_TITRE);
      if (StringUtils.isNotBlank(numArticle) && StringUtils.isNotBlank(titre)) {
        Query query = Query.of(q -> q
          .bool(b -> b
            // Première condition MUST sur le champ 'num'
            .must(must -> must
              .match(m -> m
                .field(EsField.ARTICLES_NUM.getEsFieldName())
                .query(numArticle)
              )
            )
            // Deuxième condition MUST, qui contient la requête booléenne imbriquée
            .must(must -> must
              .bool(nestedBool -> nestedBool
                .should(s -> s
                  .match(m -> m
                    .field(EsField.ARTICLES_TITRE_TM_SEARCH.getEsFieldName())
                    .query(titre)
                  )
                )
                .should(s -> s
                  .match(m -> m
                    .field(EsField.TITRE_LONG_SEARCH.getEsFieldName())
                    .query(titre)
                  )
                )
                // On s'assure qu'au moins une des conditions SHOULD est remplie
                .minimumShouldMatch("1")
              )
            )
          )
        );
        return FunctionScore.of(fs -> fs
          .filter(query)
          .weight((double)BoostConfiguration.getWeight(BoosterService.NUM_ARTICLE_AND_TITLE_BOOST))
        );
      }
    }
    return null;

  }
  /**
   * Nettoie la chaine query pour une SimpleStringQuery et éviter le
   * MatchNoDocsQuery(...)
   *
   * @param queryIn
   * @param phraseActivated
   * @return
   * @throws IOException
   */
  public static String sanitize(final String queryIn, boolean phraseActivated) throws IOException {

    String querySantized = "";

    if (StringUtils.isNotEmpty(queryIn)) {
      String[] parts = queryIn.split(" ");
      ArrayList<String> out = new ArrayList<>();
      for (String part : parts) {
        StringReader sr = new StringReader(part);
        StandardTokenizerImpl sti = new StandardTokenizerImpl(sr);
        int ret = sti.getNextToken();
        if (ret == -1) {
          if (phraseActivated && part.endsWith("\"")) {
            out.add(part);
          }
        } else {
          out.add(part);
        }
        querySantized = String.join(" ", out);
      }
    }
    return querySantized;
  }

  public static Query buildSimpleQueryStringQueryWithCommonsFlag(String field, String searchValue, Operator operator, float boost) {
    if (StringUtils.isNotEmpty(searchValue)) {

      return new SimpleQueryStringQuery.Builder()
        .fields(field)
        .query(searchValue)
        .defaultOperator(operator)
        .flags(SimpleQueryStringFlag.Near, SimpleQueryStringFlag.Phrase, SimpleQueryStringFlag.Whitespace)
        .boost(boost)
        .analyzeWildcard(false)
        .fuzzyTranspositions(true)
        .autoGenerateSynonymsPhraseQuery(true)
        .build()
        ._toQuery();
    }
    return new MatchAllQuery.Builder().build()._toQuery();
  }

  public static Query buildSimpleQueryStringQueryWithCommonsFlag(String field, String searchValue, Operator operator) {
    if (StringUtils.isNotEmpty(searchValue)) {

      return new SimpleQueryStringQuery.Builder()
        .fields(field)
        .query(searchValue)
        .defaultOperator(operator)
        .flags(SimpleQueryStringFlag.Near, SimpleQueryStringFlag.Phrase, SimpleQueryStringFlag.Whitespace)
        .boost(1.0f)
        .analyzeWildcard(false)
        .fuzzyTranspositions(true)
        .autoGenerateSynonymsPhraseQuery(true)
        .build()
        ._toQuery();
    }
    return new MatchAllQuery.Builder().build()._toQuery();
  }

  public static Query buildSimpleQueryStringQueryWithCommonsFlag(List<String> fields, String searchValue, Operator operator) {
    if (StringUtils.isNotEmpty(searchValue)) {
      return new SimpleQueryStringQuery.Builder()
        .fields(fields)
        .query(searchValue)
        .defaultOperator(operator)
        .flags(SimpleQueryStringFlag.Near, SimpleQueryStringFlag.Phrase, SimpleQueryStringFlag.Whitespace)
        .boost(1.0f)
        .analyzeWildcard(false)
        .fuzzyTranspositions(true)
        .autoGenerateSynonymsPhraseQuery(true)
        .build()
        ._toQuery();
    }
    return new MatchAllQuery.Builder().build()._toQuery();
  }

  public static Query buildSimpleQueryStringQueryWithCommonsFlag(Map<String, Float> fieldsMap,
                                                                 String searchValue, Operator operator,String analyzer) {
    if (StringUtils.isNotEmpty(searchValue)) {
      String sanitizedValue = forceSanitize(searchValue, true);
      SimpleQueryStringQuery.Builder query = new SimpleQueryStringQuery.Builder()
        .query(sanitizedValue)
        .defaultOperator(operator)
        .analyzeWildcard(false)
        .fuzzyTranspositions(true)
        .autoGenerateSynonymsPhraseQuery(true);
      fieldsMap.forEach((key, value) -> query.fields(key).boost(value));
      query.flags(SimpleQueryStringFlag.Near, SimpleQueryStringFlag.Phrase, SimpleQueryStringFlag.Whitespace);
      if (StringUtils.isNotEmpty(analyzer)) {
        query.analyzer(analyzer);
      }
      return query.build()._toQuery();
    }
    return new MatchAllQuery.Builder().build()._toQuery();
  }

  /**
   * <b>Construit une fonction de scoring basée sur le résultat d'une
   * SimpleQueryStringQuery</b>
   * <p>
   * Si tous les mots de {@code value} sont trouvés dans les champs {@code fields}
   * alors le score du résultat sera multiplié par 1.5
   * </p>
   *
   * @param fields
   * @param value
   * @return
   */
  public static FunctionScore createSimpleQueryStringFilterFunctionBuilder(Map<String, Float> fields, String value) {
    return new FunctionScore.Builder()
      .filter(buildSimpleQueryStringQueryWithCommonsFlag(fields, value, Operator.And,null))
      .weight(1.5d)
      .build();
  }

  /**
   * <b>Construit une fonction de scoring basée sur le résultat d'une
   * SimpleQueryStringQuery</b>
   * <p>
   * Si tous les mots de {@code value} sont trouvés dans les champs {@code fields}
   * alors le score du résultat sera multiplié par 1.5
   * </p>
   *
   * @param fields
   * @param critere
   * @return
   */
  public static FunctionScore createSimpleQueryStringOrQueryStringFilterFunctionBuilder(Map<String, Float> fields,
                                                                                        CritereDTO critere,TargetType targetType,double weight,Operator operator ) {
    boolean isValueNumArticle = false;
    Pair<Boolean, String> pairIsNumArticleAndValue = applyCharFilter(critere.getValeur(),critere);
    //récupération de la valeur après suite à l'application du char_filter.
    String value = pairIsNumArticleAndValue.getRight();
    //parser les valeurs et boucler sur chaque valeur pour voir si on match avec l'expression régulière.
    String[] tokens = value.split(" ");
    //Voir si le tokens à une taille de 1 et s'il match avec l'expression régulière c'est qu'on a exactement 1 mot
    if(tokens.length == 1) {
      Matcher matcher = charFilterPattern.matcher(value);
      if (StringOperationsUtils.containsWildCard(value) && matcher.matches()) {
        isValueNumArticle = true;
      }
    }

    if(isValueNumArticle) {
      return new FunctionScore.Builder()
        .filter(buildQueryStringMultiField(critere, fields,operator, targetType, EsAnalyzerEnum.SEARCH_NO_LF_CHAR_FILTER)
          .build()._toQuery())
        .weight(weight)
        .build()
        ;
    }
    return null;
  }

  /**
   * Construit une fonction de scoring permettant de favoriser les éléments dont
   * la date de référence est proche de la date donnée pour origine
   *
   * @param fieldName  champ date qui sert de référence
   * @param originDate date de référence
   * @return
   */
  public static FunctionScore createExponentialDecayFunction(String fieldName, LocalDateTime originDate) {
    return new FunctionScore.Builder().exp(df -> df
        .date(ddf -> ddf
          .field(fieldName)
          .placement(a -> a
            .origin(originDate.toString())
            .decay(DecayFunctionConfiguration.EXPONENTIAL.getDecay())
            .offset(Time.of(t -> t.time(DecayFunctionConfiguration.EXPONENTIAL.getOffset().toString())))
            .scale(Time.of(t -> t.time(DecayFunctionConfiguration.EXPONENTIAL.getScale().toString())))
          )
        )
      )
      .build();
  }

  /**
   * <p>Methode permettant de construire une requete effectuant des recherches selon plusieurs champs.
   * La structure de la requete est la suivante : un {@code should} contient autant de possibilites de
   * {@code match_phrase} qu'il n'y a de champs presents dans la liste d'entree {@code fields}.
   * Le nombre minimum de correspondances est fixé à 1 ({@code minimum_should_match=1}).
   * </p>
   * @param fields Liste des champs cibles.
   * @param value Valeur a rechercher dans le(s) champ(s) cible(s).
   * @return La requete generee.
   */
  public static Query buildValueFromFields(List<String> fields, String value) {
    if (CollectionUtils.isNotEmpty(fields) && StringUtils.isNotEmpty(value)) {

      BoolQuery.Builder builder = new BoolQuery.Builder().minimumShouldMatch("1");
      fields.forEach(field -> builder.should(
          MatchPhraseQuery.of(mpq -> mpq
            .field(field)
            .query(value)
          )._toQuery()
        )
      );
      return builder.build()._toQuery();
    }

    return new MatchAllQuery.Builder().build()._toQuery();
  }

  /**
   *
   * @param fields
   * @param minimumShouldMatch
   * @param value
   * @return
   */
  public static Query buildNestedAndShouldQuery(List<String> fields, int minimumShouldMatch, String value) {
    if(!fields.isEmpty() && StringUtils.isNotEmpty(value)) {
      BoolQuery.Builder boolQuery = new BoolQuery.Builder().minimumShouldMatch(String.valueOf(minimumShouldMatch));
      fields.forEach(field -> boolQuery
        .should(MatchPhraseQuery.of(mpq -> mpq.field(field).query(value))._toQuery())
      );
      return nestedQuery(fields.getFirst(), boolQuery);
    }
    return QueryBuilders.matchAll().build()._toQuery();
  }

  /**
   * Applique un traitement similaire à celui appliqué par le char_filter de la
   * custom search du mapping ES. Cela permet de compenser le fait que la chaine
   * de recherche ne se vois pas appliquée les prétraitements (char_filters) mais
   * seulement le tokenizers et les filters
   *
   * @param searchValue chaine de recherche
   * @param critere
   * @return chaine de recherche traité avec la regex de char_filter
   */
  private static Pair<Boolean,String> applyCharFilter(final String searchValue, CritereDTO critere) {
    String result = searchValue;
    boolean isValueNumArticle = false;
    // condition rajoutée suite aux difficultés rencontrées pour la recherche sur
    // les numéros d'articles, si on fait une recherche avec un numéro d'articles
    // avec troncature et que la regex match on renvoie la valeur sans appliquer le replaceAll de la regex sinon les troncatures
    // sont mal interprétées

    Matcher matcher = charFilterPattern.matcher(result);
    if (matcher.find()) {
      isValueNumArticle = true;
    }
    // on check la proximite du critère si elle est != null alors il ne faut pas appliquer les analyseurs
    if(critere != null && critere.getProximite()!=null) {
      isValueNumArticle = false;
    }

    // Applique lf_char_filter
    result = result.replaceAll(CUSTOM_SEARCH_CHAR_FILTER_REGEX, CUSTOM_SEARCH_CHAR_FILTER_REPLACEMENT);
    result = result.trim();

    // Ce bout de code a été rajouté pour réponde au besoin du mantis 12586 qui consiste en la gestion du tiret
    // On fait face à des limitations elasticsearch lors d'un recherche avec troncature sur des mots comportant le tiret eg: mont-saint-miche?
    // cette recherche retourne 0 docs , cette solution de contourenement permet de préparer les tokens en les séparants mont saint miche?
    // grace à la regex, on enlève le tiret ceci permet d'envoyer la requête et d'obtenir des résultats.
    //Faire très attention en modifier cette regex !!! possible conflit avec les numéro d'articles.
    Matcher matcherHyphen = charFilterHyphenPattern.matcher(result);
    while(matcherHyphen.find()){
      result = result.replaceAll(CUSTOM_SEARCH_HYPHEN_CHAR_FILTER_REGEX, CUSTOM_SEARCH_HYPHEN_CHAR_FILTER_REPLACEMENT);
      matcherHyphen = charFilterHyphenPattern.matcher(result);
    }


    // Applique UNE PARTIE de lf_punctuation_char_filter
    result = result.replaceAll("N°", "N° ");
    result = result.replaceAll("n°", "n° ");

    return Pair.of(isValueNumArticle, result);
  }

  /**
   * buildHighlightConsultationQuery
   *
   * @param searchedString the searched text we want to highlight
   * @param termQuery
   * @param fieldsToHighlight fields to highlight for the global query
   * @param nestedFieldsToHighlight fields to highlight for the nested query
   * */
  public static Pair<Query, Highlight.Builder> buildHighlightConsultationQuery(String searchedString, TermQuery termQuery, List<String> fieldsToHighlight, List<String> nestedFieldsToHighlight) {

    // the nested query
    BoolQuery.Builder query = new BoolQuery.Builder();
    if(Objects.nonNull(termQuery)) {
      query.filter(termQuery._toQuery());
    }
    //if nested fields is not empty then create boolquery with nested query
    if(!nestedFieldsToHighlight.isEmpty()) {
      Optional<NestedQuery.Builder> nestedQueryOptional = buildNestedQueryForConsultation(searchedString, nestedFieldsToHighlight);
      if(nestedQueryOptional.isPresent()) {
        query.should(nestedQueryOptional.get().build()._toQuery());
      } else {
        return null;
      }
    }

    Highlight.Builder highlightBuilder = createHighlightBuilderWithMultiMatchQuery(searchedString, fieldsToHighlight);

    return Pair.of(query.build()._toQuery(), highlightBuilder);
  }

  /**
   * buildHighlightConsultationQueryPdc
   *
   * @param searchedString the searched text we want to highlight
   * @param query
   * @param fieldsToHighlight fields to highlight for the global query
   * */
  public static Pair<Query, Highlight.Builder>  buildHighlightConsultationQueryPdc(String searchedString, BoolQuery.Builder query, List<String> fieldsToHighlight) {

    Highlight.Builder highlightBuilder = createHighlightBuilderWithMultiMatchQuery(searchedString,
      fieldsToHighlight);

    return Pair.of(query.build()._toQuery(), highlightBuilder);
  }

  public static Highlight.Builder createHighlightBuilderWithMultiMatchQuery(String searchedString,
                                                                            List<String> fieldsToHighlight) {

    if(StringUtils.isEmpty(searchedString))
      return null;

    BoolQuery.Builder boolQuery = getHighlightBoolQueryBuilder(searchedString, fieldsToHighlight);
    return createHighlightBuilder(fieldsToHighlight,boolQuery.build()._toQuery(),0,false);
  }

  public static Optional<NestedQuery.Builder> buildNestedQueryForConsultation(String searchedString,
                                                                              List<String> nestedFieldsToHighlight) {

    if(StringUtils.isNotEmpty(searchedString)) {
      BoolQuery boolQuery = getHighlightBoolQueryBuilder(searchedString, nestedFieldsToHighlight).build();
      Highlight.Builder nestedHighlightBuilder = createHighlightBuilder(nestedFieldsToHighlight, boolQuery._toQuery(), 0, false);
      return Optional.of(buildNestedQuery(ARTICLES, boolQuery._toQuery(), nestedHighlightBuilder));
    }
    return Optional.empty();
  }

  private static BoolQuery.Builder getHighlightBoolQueryBuilder(String searchedString, List<String> fieldsToHighlight) {
    //build the multiMatch or string_query query for the global query
    BoolQuery.Builder boolQuery  = new BoolQuery.Builder();

    searchedString = StringOperationsUtils.escapeColon(searchedString);
    Matcher advancedSearchMatch = PATTERN_DETECT_ADVANCED_SEARCH.matcher(searchedString);
    if(advancedSearchMatch.find()) {
      //Si recherche avancée alors on récupère un DTO qui contient ttes les infos
      AdvancedSearchDTO advancedDTO = QueryParserUtil.getInstance().generateSearchDtoFromString(searchedString);
      advancedSearchHighlight(advancedDTO.getGroup(),boolQuery, fieldsToHighlight);

    }else {
      doubleQuotedExactSearchTreatment(boolQuery, fieldsToHighlight, searchedString);
    }
    boolQuery.minimumShouldMatch("1");
    return boolQuery;
  }

  /**
   * 	Method that permit to highlight advancedSearch
   * 	recurcive calls of this method allows to highlight all the terms contained in the rules and groups
   *
   * */
  private static void advancedSearchHighlight(SearchRulesGroupDTO group,BoolQuery.Builder boolQuery, List<String> fieldsToHighlight){

    List<SearchRulesDTO> rules = group.getRules();
    for(SearchRulesDTO rule : rules){
      if(RuleType.EXACTEXCEPT.equals(rule.getType()) || RuleType.EXCEPT.equals(rule.getType())){
        continue;
      }
      // Si TYPE == EXACT on traite normal
      if(RuleType.EXACT.equals(rule.getType())){
        boolQuery.should(buildMultiMatchOrStringQuery("\""+rule.getTerm()+"\"", fieldsToHighlight));
      }
      // si TYPE != EXACT  => check si contient des doubles quotes (e.g :   L.215 "cours de cassation" paris "tribunal première instance") , on extrait la recherche exact et on traite le reste.
      else{
        doubleQuotedExactSearchTreatment(boolQuery, fieldsToHighlight, rule.getTerm());
      }
    }

    List<SearchRulesGroupDTO> groups = group.getGroups();
    // on boucle sur les groupes, en faisant un appel récursif sur les rules
    for(SearchRulesGroupDTO groupDTO : groups){
      advancedSearchHighlight(groupDTO,boolQuery,fieldsToHighlight);
    }
  }

  /**
   * Method that treats strings that contains double quoted exact search
   *  Example : => L.215 "cours de cassation" paris "tribunal première instance"
   *  this method will extract all the double quoted strings and put them in a list
   *  then generate queries
   *  after that it will remove those double quote strings
   *  and generate queries
   *
   * */
  private static void doubleQuotedExactSearchTreatment(BoolQuery.Builder boolQuery, List<String> fieldsToHighlight, String searchedString) {
    // on extrait les expressions exactes
    List<String> extractExactSearchValue = StringOperationsUtils.extractExactSearchValue(searchedString);
    extractExactSearchValue.stream()
      .filter(StringUtils::isNotBlank)
      .map(stringValue ->{return buildMultiMatchOrStringQuery("\""+stringValue+"\"", fieldsToHighlight);})
      .forEach(boolQuery::should);

    // on supprime de la chaine les expressions exacte et on traite le reste
    String valueWithoutExactSearch = StringOperationsUtils.deleteExactSearchValueFromString(searchedString);
    if(StringUtils.isNotBlank(valueWithoutExactSearch)) {
      Query queryWithoutExactSearch = buildMultiMatchOrStringQuery(valueWithoutExactSearch, fieldsToHighlight);
      boolQuery.should(queryWithoutExactSearch);
    }
  }

  private static Query buildMultiMatchOrStringQuery(String searchedString, List<String> nestedFieldsToHighlight) {

    //the query that will be constructed depending on the conditions
    if (StringOperationsUtils.isRechercheExacte(searchedString)) {
      //create the multiMatchQuery for the nested HighlightQuery with type = phrase to have exacte match
      String sanitizedSearchedString = StringOperationsUtils.sanitizeDoubleQuotesSearchedString(searchedString);
      MultiMatchQuery.Builder builder = buildMutliMatchQuery(sanitizedSearchedString, nestedFieldsToHighlight, TextQueryType.Phrase);
      return builder != null ? builder.build()._toQuery() : null;
    } else if(StringOperationsUtils.containsWildCard(searchedString)
      && StringOperationsUtils.isCorrectSearchedString(searchedString)) {
      //apply char filter, sanitize and escape special characters before building the query
      Pair<Boolean, String> pairIsNumArticleAndValue = applyCharFilter(searchedString,null);
      String escapedString = StringOperationsUtils.escapeSpecialCharacters(pairIsNumArticleAndValue.getRight());
      return buildQueryStringQuery(escapedString,nestedFieldsToHighlight,pairIsNumArticleAndValue.getLeft()).build()._toQuery();
    } else if(StringOperationsUtils.isCorrectSearchedString(searchedString)) {
      //create the multiMatchQuery for the nested HighlightQuery
      MultiMatchQuery.Builder builder = buildMutliMatchQuery(searchedString, nestedFieldsToHighlight, TextQueryType.BestFields);
      return builder != null ? builder.build()._toQuery() : null;

    }
    return null;
  }

  private static QueryStringQuery.Builder buildQueryStringQuery(String searchedString, List<String> fields, Boolean isNumArticle) {
    QueryStringQuery.Builder queryStringQuery = new QueryStringQuery.Builder().query(searchedString);

    //add fields
    queryStringQuery.fields(fields);

    //change the analyse_wildcard option to true
    queryStringQuery.analyzeWildcard(true);
    if(isNumArticle) {
      queryStringQuery.analyzer(EsAnalyzerEnum.SEARCH_STOP_NO_LF_CHAR_FILTER.getName());
    }
    return queryStringQuery;
  }

  private static NestedQuery.Builder buildNestedQuery(String path ,Query query, Highlight.Builder nestedHighlightBuilder) {
    return new NestedQuery.Builder()
      .path(path)
      .query(query)
      .scoreMode(ChildScoreMode.None)
      .innerHits(ih -> ih
        .size(INNER_HITS_SIZE)
        .highlight(nestedHighlightBuilder.build()));
  }

  /**
   * createHighlightBuilder
   *
   * @param fields the fields that will be add to fields highlight
   * */
  private static Highlight.Builder createHighlightBuilder( final List<String> fields, final Query query,
                                                           final int numOfFragments,final boolean requiredFieldMatch) {
    Highlight.Builder nestedHighlightBuilder = new Highlight.Builder();

    // stream over the highlighted field and create HighlightBuilder.Field the pass the value to the HighlightBuilder
    fields.forEach(field -> nestedHighlightBuilder.fields(field,HighlightField.of(hf -> hf)));

    nestedHighlightBuilder.highlightQuery(query);

    //add pretag and posttag
    nestedHighlightBuilder.preTags(PRETAG_HIGHLIGHT);
    nestedHighlightBuilder.postTags(POSTTAG_HIGHLIGHT);

    //set num fragments to 0 so we don't have only snippets of documents but all of it in one fragment
    nestedHighlightBuilder.numberOfFragments(numOfFragments);
    nestedHighlightBuilder.requireFieldMatch(requiredFieldMatch);
    return nestedHighlightBuilder;
  }

  private static MultiMatchQuery.Builder buildMutliMatchQuery(String searchedString, List<String> fields , TextQueryType type) {
    if(Objects.nonNull(fields) && !fields.isEmpty()  ) {
      return new MultiMatchQuery.Builder().fields(fields).query(searchedString).type(type);
    }
    return null ;
  }

  /**
   * Methode permettant de generer une query_string.
   *
   * @param value Critere de recherche contenant l'expression recherchee.
   * @param fieldName Nom du champ cible.
   * @param fieldBoost Boost du champ cible.
   * @return La requete query_string.
   */
  public static QueryStringQuery.Builder buildQueryString(String value, String fieldName, float fieldBoost,Operator operator,String analyzer) {
    if(StringUtils.isNotBlank(analyzer)) {
      return new QueryStringQuery.Builder()
        .query(value)
        .defaultField(fieldName)
        .boost(fieldBoost)
        .analyzeWildcard(Boolean.TRUE)
        .analyzer(analyzer)
        .allowLeadingWildcard(Boolean.TRUE)
        .type(TextQueryType.BestFields)
        .fuzzyTranspositions(true)
        .defaultOperator(operator);
    }
    return new QueryStringQuery.Builder()
      .query(value)
      .defaultField(fieldName)
      .boost(fieldBoost)
      .analyzeWildcard(Boolean.TRUE)
      .allowLeadingWildcard(Boolean.TRUE)
      .fuzzyTranspositions(true)
      .type(TextQueryType.BestFields)
      .defaultOperator(operator);
  }

  public static QueryStringQuery.Builder buildQueryStringMultiField(CritereDTO critere, Map<String, Float> fields,
                                                                    Operator op, TargetType targetType, EsAnalyzerEnum analyzer) {

    Pair<Boolean,String> pairIsNumArticleAndValue = applyCharFilter(critere.getValeur(),critere);
    String valueForQuery = QueryParserUtil.escapeSpecialCharacters(pairIsNumArticleAndValue.getRight(), targetType);

    if(analyzer != null) {
      return new QueryStringQuery.Builder()
        .query(valueForQuery)
        .fields(fields.keySet().stream().toList())
        .analyzer(analyzer.getName())
        .analyzeWildcard(Boolean.TRUE)
        .allowLeadingWildcard(Boolean.TRUE)
        .defaultOperator(op);
    }
    return new QueryStringQuery.Builder()
      .query(valueForQuery)
      .fields(fields.keySet().stream().toList())
      .analyzeWildcard(Boolean.TRUE)
      .allowLeadingWildcard(Boolean.TRUE)
      .defaultOperator(op);
  }

  /**
   *
   * @param critere
   * @param fieldName
   * @param fieldBoost
   * @param targetType
   * @return
   */
  public static QueryStringQuery.Builder buildQueryString(CritereDTO critere, String fieldName,
                                                          float fieldBoost, TargetType targetType,
                                                          Operator operator,String analyzer) {
    Pair<Boolean,String> pairIsNumArticleAndValue = applyCharFilter(critere.getValeur(),critere);
    String valueForQuery = QueryParserUtil.escapeSpecialCharacters(pairIsNumArticleAndValue.getRight(), targetType);
    return buildQueryString(valueForQuery, fieldName, fieldBoost, operator, analyzer);
  }


  public static MultiMatchQuery.Builder buildMultiMatchQuery(String sanitizedValue, CritereDTO critereDTO, String[] fields, float boost,String analyzer ) {

    //on applique le charfilter à la chaine de caractère recherchée et si c'est une recherche sur un numéro d'article alors on applique le charfilter qui va bien
    Pair<Boolean,String> pairIsNumArticleAndValue = applyCharFilter(sanitizedValue,critereDTO);

    if(pairIsNumArticleAndValue.getLeft()) {
      String valueForQuery = QueryParserUtil.escapeSpecialCharacters(pairIsNumArticleAndValue.getRight(), null);
      return new MultiMatchQuery.Builder()
        .fields(Arrays.asList(fields))
        .query(valueForQuery)
        .boost(boost)
        .analyzer(EsAnalyzerEnum.SEARCH_STOP_NO_LF_CHAR_FILTER.getName());
    }

    return new MultiMatchQuery.Builder()
      .fields(Arrays.asList(fields))
      .query(sanitizedValue)
      .boost(boost)
      .analyzer(analyzer);
  }

  /**
   * Méthode permettant de convertir une string en objet JSON.
   *
   * @param qb QueryBuilder généré.
   * @return Objet JSON.
   */
  public static JSONObject convertToJson(Query.Builder qb) {
    if (qb != null) {
      return new JSONObject(JsonpUtils.toJsonString(qb.build(), INSTANCE_REJECT_UNKNOWN_FIELDS));
    }
    return null;
  }

  public static JSONObject convertToJson(BoolQuery.Builder qb) {
    if (qb != null) {
      return new JSONObject(JsonpUtils.toJsonString(qb.build()._toQuery(), INSTANCE_REJECT_UNKNOWN_FIELDS));
    }
    return null;
  }

  public static JSONObject convertToJson(Query q) {
    if (q != null) {
      return new JSONObject(JsonpUtils.toJsonString(q, INSTANCE_REJECT_UNKNOWN_FIELDS));
    }
    return null;
  }

  /**
   * Methode permettant de construire une requete jointe pour les requetes
   * supplementaires sur l'index {@code data_legi}.
   *
   * @param searchResponse Reponse aggregee des premiere, seconde requetes + facettes.
   * @return La requete jointe executee sur {@code data_legi}.
   */
  public static Optional<SearchRequest> buildJoinedSearchRequest(SearchResponseDTO searchResponse) {
    // Recherche d'une version consolidée des documents spécifiés dans l'index
    // DATA_LEGI
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(EsIndexEnum.DATA_NEXT_LEGI);
    // Ajout de champs a inclure afin de ne pas remonter l'integralite
    // du contenu de l'index data_legi.
    // Ici, seul le CID est utile.
    BoolQuery.Builder query = new BoolQuery.Builder();
    BoolQuery.Builder boolQuery = new BoolQuery.Builder();
    List<SearchResult> results = searchResponse.getResults();
    if (results.isEmpty()) {
      return Optional.empty();
    }
    for (SearchResult result : results) {
      String txtCid = result.getTitles().getFirst().getCid();
      TermQuery cidQuery = TermQuery.of(tq -> tq.field(EsField.CID.getEsFieldName()).value(txtCid));
      boolQuery.should(cidQuery._toQuery());
    }
    query.must(boolQuery.build()._toQuery());
    Date date = new Date();
    query.must(RangeQuery.of(rq -> rq.date(dr -> dr.field(EsField.DATE_DEBUT_VERSION.getEsFieldName())
      .lte(""+date.getTime())))._toQuery());
    query.must(RangeQuery.of(rq -> rq.date(dr -> dr.field(EsField.DATE_FIN_VERSION.getEsFieldName())
      .gt(""+date.getTime())))._toQuery());

    searchRequest.source(sc -> sc.filter(sf -> sf
      .includes(List.of(EsField.CID.getEsFieldName()))
      .excludes(List.of(""))));
    searchRequest.docvalueFields(ddf -> ddf.field(EsField.CID.getEsFieldName()));
    searchRequest.query(query.build()._toQuery());

    return Optional.of(searchRequest.build());
  }

  private static CritereDTO buildCritereDTO(String filterValue) {
    CritereDTO critereDTO = new CritereDTO();
    critereDTO.setTypeRecherche(TypeRecherche.UN_DES_MOTS);
    critereDTO.setValeur(filterValue);
    critereDTO.setOperateur(Operateur.ET);
    critereDTO.setProximite(2);
    return critereDTO;
  }

  /**
   * Methode permettant de construire une requete de filtrage sur les numeros d'affaires.
   *
   * @return Une requete de filtrage sur les numeros d'affaires.
   */
  public static BoolQuery.Builder queryForNumAffaire(FiltreDTO filtreDTO) {
    BoolQuery.Builder boolQuery = new BoolQuery.Builder();
    filtreDTO.getValeurs().forEach(
      filterValue -> boolQuery.should(
          buildQueryString(
            buildCritereDTO(filterValue),
            EsField.NUMERO_AFFAIRE_SEARCH.getEsFieldName(),
            EsField.NUMERO_AFFAIRE_SEARCH.getWeight(),
            TargetType.NUM_AFFAIRE,
            null,
            null)
            .build()._toQuery()
        )
        .minimumShouldMatch("1")
    );
    return boolQuery;
  }
}
