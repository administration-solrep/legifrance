package fr.gouv.lf.engine.service;

import co.elastic.clients.elasticsearch._types.FieldSort;
import co.elastic.clients.elasticsearch._types.SearchType;
import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.search.Highlight;
import co.elastic.clients.elasticsearch.core.search.HighlightField;
import fr.gouv.lf.commons.core.DatePeriod;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

public class QueryUtil {

  public static final String DEFAULT_ORIGIN_FIELD = "origine";
  public static final String DEFAULT_NATURE_FIELD = "nature";

  public static final ChildScoreMode DEFAULT_SCORE_MODE = ChildScoreMode.Max;

  private static final String[] LUCENE_RESERVED_CHARS = new String[] { "+", "=", "&&", "||", ">",
    "<", "!", "(", ")", "{", "}", "[", "]", "^", "\"", "~", "*", "?", ":", "\\", "/" };

  private QueryUtil() {
  }

  private static class QueryUtilHolder {
    private static final QueryUtil INSTANCE = new QueryUtil();

    private QueryUtilHolder() {
    }
  }

  public static QueryUtil getInstance() {
    return QueryUtilHolder.INSTANCE;
  }

  public SearchRequest.Builder init(EsIndexEnum index) {
    return new SearchRequest.Builder()
      .index(index.getName())
      .searchType(SearchType.DfsQueryThenFetch);
  }

  public SearchRequest.Builder init(EsIndexEnum[] indexes) {
    List<String> indexesList = Arrays.stream(indexes).map(EsIndexEnum::getName).toList();
    return new SearchRequest.Builder()
      .index(indexesList)
      .searchType(SearchType.DfsQueryThenFetch);
  }

  public BoolQuery.Builder buildShouldTermsQuery(String[] values, String field) {
    BoolQuery.Builder query = null;
    if (values != null && values.length > 0) {
      query = new BoolQuery.Builder().minimumShouldMatch("1");
      for (String value : values) {
        if (!StringUtils.isBlank(value)) {
          query.should(TermQuery.of(tq -> tq.field(field).value(value).boost(1.0f))._toQuery());
        }
      }

    }
    return query;
  }

  public BoolQuery.Builder buildShouldMatchesQuery(String[] values, String field) {
    BoolQuery.Builder query = null;
    if (values != null && values.length > 0) {
      query = new BoolQuery.Builder().minimumShouldMatch("1");
      for (String value : values) {
        if (!StringUtils.isBlank(value)) {
          query.should(MatchQuery.of(mq -> mq.field(field).query(value))._toQuery());
        }
      }

    }
    return query;
  }

  public BoolQuery.Builder buildShouldMatchesAllWordsQuery(String[] values, String field) {
    BoolQuery.Builder query = null;
    if (values != null && values.length > 0) {
      query = new BoolQuery.Builder().minimumShouldMatch("1");
      for (String value : values) {
        if (!StringUtils.isBlank(value)) {
          query.should(MatchQuery.of(mq -> mq.field(field).query(value).operator(Operator.And))._toQuery());
        }
      }
    }
    return query;
  }

  public BoolQuery.Builder buildShouldSimpleQueryStringQueryWithCommonsFlag(String[] values,
                                                                            String field, boolean exact) {

    Map<String, Float> fieldMap = new HashMap<>();
    fieldMap.put(field, 1.0f);
    return buildShouldSimpleQueryStringQueryWithCommonsFlag(values, fieldMap, exact);
  }

  public BoolQuery.Builder buildShouldSimpleQueryStringQueryWithCommonsFlag(String[] values,
                                                                            Map<String, Float> fieldsMap, boolean exact) {
    BoolQuery.Builder query = null;
    if (values != null && values.length > 0) {
      query = new BoolQuery.Builder().minimumShouldMatch("1");
      for (String value : values) {
        if (!StringUtils.isBlank(value)) {
          String searchedValue = exact ? String.format("\"%s\"", value) : value;

          Query simpleQueryStringQueryWithCommonsFlag = QueryBuilderUtils.buildSimpleQueryStringQueryWithCommonsFlag(fieldsMap,
            searchedValue, Operator.Or,null);
          query.should(simpleQueryStringQueryWithCommonsFlag);
        }
      }

    }
    return query;
  }

  public void buildHighlight(SearchRequest.Builder sourceBuilder, String[] highlightFields,
                             String tag, int numOfFragments, int fragmentSize) {
    if (highlightFields != null && highlightFields.length > 0) {
      String preTag = String.format("<%s>", tag);
      String postTag = String.format("</%s>", tag);

      Highlight.Builder highlightBuilder = new Highlight.Builder();
      for (String highlightedField : highlightFields) {
        highlightBuilder.fields(highlightedField, HighlightField.of(hf -> hf));
      }

      highlightBuilder.preTags(preTag);
      highlightBuilder.postTags(postTag);

      highlightBuilder.numberOfFragments(numOfFragments);
      highlightBuilder.fragmentSize(fragmentSize);

      sourceBuilder.highlight(highlightBuilder.build());
    }
  }

  public void buildSize(SearchRequest.Builder sourceBuilder, int size) {
    sourceBuilder.size(size);
  }

  public void buildFrom(SearchRequest.Builder sourceBuilder, int from) {
    sourceBuilder.from(from);
  }

  public void buildPagination(SearchRequest.Builder sourceBuilder, int pageNumber, int pageSize) {
    int pageIndex = pageNumber - 1;
    int from = pageIndex * pageSize;

    buildFrom(sourceBuilder, from);

    buildSize(sourceBuilder, pageSize);
  }

  public void buildSort(SearchRequest.Builder sourceBuilder, String field, SortOrder order) {
    sourceBuilder.sort(so -> so.field(FieldSort.of(fs -> fs.field(field).order(order))));
  }

  public void buildSort(SearchRequest.Builder sourceBuilder, SortOptions[] sorts) {
    if (sorts != null && sorts.length > 0)
      for (SortOptions sort : sorts) {
        if (sort != null) {
          sourceBuilder.sort(sort);
        }
      }
  }

  public String computeSearchValue(String searchValue) {
    String computedSearchValue = "" + searchValue;
    if (!hasReservedCharacter(searchValue)) {
      computedSearchValue = String.format("\"%s\"~%d", computedSearchValue,
        (computedSearchValue.split(" ").length + 1));
    }
    return computedSearchValue;
  }

  public boolean hasReservedCharacter(String searchValue) {
    return StringUtils.containsAny(searchValue, LUCENE_RESERVED_CHARS);
  }

  public BoolQuery.Builder buildNaturesCriteria(String[] natures) {
    return buildTextCriteria(natures, DEFAULT_NATURE_FIELD);
  }

  public BoolQuery.Builder buildOriginsCriteria(String[] origins) {
    return buildTextCriteria(origins, DEFAULT_ORIGIN_FIELD);
  }

  public BoolQuery.Builder buildTextCriteria(String[] searchTexts, String textField) {
    BoolQuery.Builder query = null;
    if (searchTexts != null && searchTexts.length > 0) {
      query = QueryUtil.getInstance().buildShouldTermsQuery(searchTexts, textField);
    }
    return query;
  }

  public NestedQuery.Builder buildNestedTermCriteria(String[] searchTexts, String nestedPath,
                                                     String textField) {
    return buildNestedTextCriteria(searchTexts, nestedPath, textField, DEFAULT_SCORE_MODE);
  }

  public NestedQuery.Builder buildNestedTextCriteria(String[] searchTexts, String nestedPath,
                                                     String textField, ChildScoreMode scoreMode) {
    NestedQuery.Builder query = null;
    BoolQuery.Builder textCriteria = buildTextCriteria(searchTexts, textField);
    if (textCriteria != null) {
      query = new NestedQuery.Builder().path(nestedPath).query(textCriteria.build()._toQuery()).scoreMode(scoreMode);
    }
    return query;
  }

  public DateRangeQuery.Builder buildDatePeriodCriteria(DatePeriod date, String dateField) {
    DateRangeQuery.Builder query = null;
    if (date != null) {
      Date start = date.getStart();
      Date end = date.getEnd();

      query = buildDatePeriodQuery(dateField, start, end);
    }
    return query;
  }

  public DateRangeQuery.Builder buildDatePeriodCriteria(Date date, String dateField) {
    DateRangeQuery.Builder query = null;
    if (date != null) {
      query = buildDatePeriodQuery(dateField, date);
    }
    return query;
  }

  private DateRangeQuery.Builder buildDatePeriodQuery(String dateField, Date start) {
    return buildDatePeriodQuery(dateField, start, null);
  }

  private DateRangeQuery.Builder buildDatePeriodQuery(String dateField, Date start, Date end) {
    if (start == null || LegifranceDateUtils.getNullValue().equals(start)) {
      return null;
    }

    Date cleanStart = truncate(start, Calendar.DAY_OF_MONTH);
    Date cleanEnd;

    if (end != null && !LegifranceDateUtils.getNullValue().equals(end) && !start.equals(end)) {
      cleanEnd = truncate(end, Calendar.DAY_OF_MONTH);
    } else {
      cleanEnd = cleanStart;
    }
    cleanEnd = LegifranceDateUtils.addDays(cleanEnd, 1);

    return new DateRangeQuery.Builder().field(dateField).gte(""+cleanStart.getTime()).lt(""+cleanEnd.getTime());
  }

  public NestedQuery.Builder buildNestedDatePeriodCriteria(DatePeriod date, String nestedPath,
                                                           String dateField) {
    return buildNestedDateCriteria(date, nestedPath, dateField, DEFAULT_SCORE_MODE);
  }

  public BoolQuery.Builder buildDateCriteria(Date date, String startDateField, String endDateField) {
    return new BoolQuery.Builder()
      .must(mq -> mq.range(rq -> rq.date(drq -> drq.field(startDateField).lte(""+date.getTime()))))
      .must(mq -> mq.range(rq -> rq.date(drq -> drq.field(endDateField).gt(""+date.getTime()))));
  }

  public NestedQuery.Builder buildNestedDateCriteria(DatePeriod date, String nestedPath, String dateField,
                                                     ChildScoreMode scoreMode) {
    NestedQuery.Builder query = null;
    DateRangeQuery.Builder dateQuery = buildDatePeriodCriteria(date, dateField);
    if (dateQuery != null) {
      query = new NestedQuery.Builder().path(nestedPath).query(dateQuery.build()._toRangeQuery()._toQuery()).scoreMode(scoreMode);
    }
    return query;
  }

  /**
   * Truncate the given date applying {@link LegifranceDateUtils#truncate(Date, int)}
   *
   * Used to avoid the full import of {@link LegifranceDateUtils} for each method call as we also
   * use {@link LegifranceDateUtils}
   *
   * @param start
   * @return
   */
  private Date truncate(Date start, int field) {
    return LegifranceDateUtils.truncate(start, field);
  }

  public String computeForceSearchAllValues(String searchValue) {
    if (StringUtils.isNotBlank(searchValue)) {
      String computedSearchValue = searchValue;
      for (String remove : LUCENE_RESERVED_CHARS) {
        computedSearchValue = StringUtils.replace(computedSearchValue, remove, " ");
      }

      String[] words = computedSearchValue.split("\\s+");
      return Arrays.stream(words).collect(Collectors.joining("\" AND \"", "\"", "\""));
    }

    return searchValue;
  }

}
