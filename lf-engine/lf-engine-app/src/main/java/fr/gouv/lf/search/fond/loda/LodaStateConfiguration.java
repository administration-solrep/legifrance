package fr.gouv.lf.search.fond.loda;

import co.elastic.clients.elasticsearch._types.*;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.query_dsl.FunctionScore;
import co.elastic.clients.json.JsonData;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.facet.LawDecreeFacet;
import fr.gouv.lf.commons.core.enums.nature.LODANature;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.enums.sort.LawDecreeLegalStatusSort;
import fr.gouv.lf.engine.factory.search.AbstractSearchFactory;
import fr.gouv.lf.engine.factory.search.legi.LawDecreeLegalStatusFactory;
import fr.gouv.lf.search.annotation.IsFondConfiguration;
import fr.gouv.lf.search.builder.*;
import fr.gouv.lf.search.builder.defaut.DefaultChampBuilder;
import fr.gouv.lf.search.builder.defaut.DefaultCritereBuilder;
import fr.gouv.lf.search.builder.loda.LegiStateRequestAndQueryBuilder;
import fr.gouv.lf.search.builder.loda.LodaStateFilterBuilder;
import fr.gouv.lf.search.builder.loda.LodaStateFilteredAggregationBuilder;
import fr.gouv.lf.search.builder.loda.LodaStateNestedFilterBuilder;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.enums.NestedField;
import fr.gouv.lf.search.fond.*;
import fr.gouv.lf.search.util.SortUtil;
import org.apache.commons.lang3.EnumUtils;

import java.util.*;

@IsFondConfiguration(excludeInAllFondRequest = true, codesDuFondDansFacetteAllFacet = {})
public class LodaStateConfiguration implements FondConfiguration {

  private static final ImmutableSet<String> INDICES = ImmutableSet
    .of(EsIndexEnum.DATA_NEXT_TEXT_ARTI.name().toLowerCase());
  private static final ImmutableSet<String> ALIASES = ImmutableSet
    .of(EsIndexEnum.DATA_NEXT_TEXT_ARTI.getName());

  private static final ImmutableSet<String> NATURES = ImmutableSet.of("LOI", "ORDONNANCE",
    "DECRET_LOI", "DECRET", "ARRETE", "CONSTITUTION", "DECISION", "CONVENTION", "DECLARATION",
    "ACCORD_FONCTION_PUBLIQUE", LODANature.DELIBERATION.name());
  private static final ImmutableSet<String> ORIGINES = ImmutableSet.of();

  private static final ImmutableSet<String> DOC_VALUE_FIELDS = ImmutableSet.of();

  private static final ImmutableSet<HighlightFieldConfiguration> HIGHLIGHT_FIELDS = ImmutableSet.of();

  private static final String LAST_MISSING_SORT_VALUE = "_last";
  private static final String PAINLESS_SCRIPT_LANG = "painless";
  private static final String SORT_ID = EsField.ID.getEsFieldName();
  private static final String SORT_SCORE = EsField._SCORE.getEsFieldName();
  private static final ScriptSortType NUMBER_SCRIPT_SORT_TYPE = ScriptSortType.Number;
  private static final String NATURE_ORDER_PARAMETER_NAME = "nature";
  private static final List<String> NATURE_ORDER = Arrays.asList("LOI", "ORDONNANCE", "DECRET-LOI",
    "DECRET", "ARRETE", "DECISION", "DELIBERATION", "CIRCULAIRE", "INSTRUCTION", "AVIS",
    "AUTRE");
  private static final String DATE_TEXTE_COMPUTED_FIELD = "textTitlesDateTexteComputed";
  private static final String DATE_PUBLI_COMPUTED_FIELD = "textTitlesDatePubli";

  private static final ImmutableSet<NestedConfiguration> NESTED_CONFIGURATIONS = ImmutableSet.of(
    new NestedConfiguration(NestedField.ARTICLES),
    new NestedConfiguration(NestedField.TEXTESTITLES));

  private static final ImmutableSet<EnumFacet> FACETTES = ImmutableSet.of(
    LawDecreeFacet.TEXT_NATURE, LawDecreeFacet.TEXT_LEGAL_STATUS,
    LawDecreeFacet.ARTICLE_LEGAL_STATUS);

  private static final ImmutableSet<ResultConfiguration> RESULTS_CONFIGURATIONS = ImmutableSet.of(
    ResultConfiguration.ARTICLES_LEGI, ResultConfiguration.LEGI,
    ResultConfiguration.LEGI_HIGHLIGHT);

  @Override
  public ImmutableSet<String> getAliases() {
    return ALIASES;
  }

  @Override
  public ImmutableSet<String> getIndices() {
    return INDICES;
  }

  @Override
  public ImmutableSet<String> getNatures() {
    return NATURES;
  }

  @Override
  public ImmutableSet<String> getOrigines() {
    return ORIGINES;
  }

  @Override
  public ImmutableSet<String> getIncludeFields() {
    return ImmutableSet.of();
  }

  @Override
  public ImmutableSet<String> getExcludeFields() {
    return ImmutableSet.of();
  }

  @Override
  public ImmutableSet<String> getStoredFields() {
    List<String> storedFields = new ArrayList<>();

    for (String texteStoredField : NestedField.TEXTESTITLES.getStoredFields()) {
      storedFields.add(NestedField.TEXTESTITLES.getValue() + "." + texteStoredField);
    }

    return ImmutableSet.copyOf(storedFields);
  }

  @Override
  public ImmutableSet<String> getDocValueFields() {
    return DOC_VALUE_FIELDS;
  }

  @Override
  public ImmutableSet<HighlightFieldConfiguration> getHighlightFields() {
    return HIGHLIGHT_FIELDS;
  }

  @Override
  public ImmutableMap<String, Aggregation> getAggregations() {
    return ImmutableMap.of(
      LawDecreeFacet.TEXT_NATURE.getName(),
      buildNatureAggreg(),
      LawDecreeFacet.TEXT_LEGAL_STATUS.getName(),
      buildTextStateAggreg(),
      LawDecreeFacet.ARTICLE_LEGAL_STATUS.getName(),
      buildArticleStateAggreg()
    );
  }

  private Aggregation buildNatureAggreg() {
    return new Aggregation.Builder()
      .nested(na -> na.path(NestedField.TEXTESTITLES.getValue()))
      .aggregations(
        LawDecreeFacet.TEXT_NATURE.getName(),
        sa -> sa.terms(ta -> ta.field(LawDecreeFacet.TEXT_NATURE.getField()).size(20).minDocCount(0)))
      .build();
  }

  private Aggregation buildTextStateAggreg() {
    return new Aggregation.Builder()
      .nested(na -> na.path(NestedField.TEXTESTITLES.getValue()))
      .aggregations(
        LawDecreeFacet.TEXT_LEGAL_STATUS.getName(),
        sa -> sa.terms(ta -> ta.field(LawDecreeFacet.TEXT_LEGAL_STATUS.getField())))
      .build();
  }

  private Aggregation buildArticleStateAggreg() {
    return new Aggregation.Builder()
      .nested(na -> na.path(NestedField.ARTICLES.getValue()))
      .aggregations(
        LawDecreeFacet.ARTICLE_LEGAL_STATUS.getName(),
        sa -> sa.terms(ta -> ta.field(LawDecreeFacet.ARTICLE_LEGAL_STATUS.getField()))
      )
      .build();
  }

  @Override
  public List<FunctionScore> getBoost(RechercheSpecifiqueDTO recherche) {
    return boosterService.buildBoostLoda(recherche, DATE_TEXTE_COMPUTED_FIELD);
  }

  @Override
  public RequestAndQueryBuilder getRequestAndQueryBuilder() {
    return new LegiStateRequestAndQueryBuilder(this);
  }

  @Override
  public FondFields getFondFields() {
    return new LodaStateFields();
  }

  @Override
  public FilterBuilder getFilterBuilder() {
    return new LodaStateFilterBuilder(this);
  }

  @Override
  public SortOptions[] buildSort(String sortName) {
    LawDecreeLegalStatusSort sort = null;
    if (EnumUtils.isValidEnum(LawDecreeLegalStatusSort.class, sortName)) {
      sort = LawDecreeLegalStatusSort.valueOf(sortName);
    }
    final FieldSort.Builder fieldSort;
    ScriptSort.Builder natureSort = getNatureOrderSort(EsField.TEXT_TITLES_NATURE.getEsFieldName(),
      SortOrder.Asc);
    if (sort != null) {
      switch (sort) {
        case PUBLICATION_DATE_ASC:
          fieldSort = SortUtil.getInstance()
            .getFieldSort(DATE_PUBLI_COMPUTED_FIELD, SortOrder.Asc, true)
            .missing(LAST_MISSING_SORT_VALUE);
          break;
        case PUBLICATION_DATE_DESC:
          fieldSort = SortUtil.getInstance()
            .getFieldSort(DATE_PUBLI_COMPUTED_FIELD, SortOrder.Desc, true)
            .missing(LAST_MISSING_SORT_VALUE);
          break;
        case SIGNATURE_DATE_DESC:
          fieldSort = SortUtil.getInstance()
            .getFieldSort(DATE_TEXTE_COMPUTED_FIELD, SortOrder.Desc, true)
            .missing(LAST_MISSING_SORT_VALUE);
          break;
        case SIGNATURE_DATE_ASC:
          fieldSort = SortUtil.getInstance()
            .getFieldSort(DATE_TEXTE_COMPUTED_FIELD, SortOrder.Asc, true)
            .missing(LAST_MISSING_SORT_VALUE);

          break;
        case PERTINENCE:
          fieldSort = SortUtil.getInstance()
            .getFieldSort(SORT_SCORE, SortOrder.Desc);
          break;
        case ID_DESC:
          fieldSort = SortUtil.getInstance()
            .getFieldSort(SORT_ID, SortOrder.Desc)
            .missing(LAST_MISSING_SORT_VALUE);
          break;
        case ID_ASC:
          fieldSort = SortUtil.getInstance()
            .getFieldSort(SORT_ID, SortOrder.Asc)
            .missing(LAST_MISSING_SORT_VALUE);
          break;
        default:
          fieldSort = null;
          break;
      }
    } else {
      fieldSort = null;
    }

    if (fieldSort != null) {
      return new SortOptions[] {
        SortOptions.of(so -> so.field(fieldSort.build())),
        SortOptions.of(so -> so.script(natureSort.build()))
      };
    }
    return new SortOptions[0];
  }

  private ScriptSort.Builder getNatureOrderSort(String field, SortOrder order) {
    Map<String, JsonData> params = new HashMap<>();
    params.put(NATURE_ORDER_PARAMETER_NAME, JsonData.of(NATURE_ORDER));

    String scriptCode = "if (doc['" + field + "'].size() == 0) {return -1 } else {" + "params." + NATURE_ORDER_PARAMETER_NAME + ".indexOf(doc['" + field + "'].value)"+"}";

    Script script = Script.of(s -> s
      .source(scriptCode)
      .params(params)
      .lang(PAINLESS_SCRIPT_LANG)
    );
    ScriptSort.Builder sortBuilder = new ScriptSort.Builder().script(script).type(NUMBER_SCRIPT_SORT_TYPE);
    if (order != null) {
      sortBuilder.order(order);
    }
    return sortBuilder;
  }

  @Override
  public ImmutableSet<EnumFacet> getFacettes() {
    return FACETTES;
  }

  @Override
  public ImmutableSet<NestedConfiguration> getNestedConfigurations() {
    return NESTED_CONFIGURATIONS;
  }

  @Override
  public String getNaturesField() {
    return EsField.TEXT_TITLES_NATURE.getEsFieldName();
  }

  @Override
  public String getOriginesField() {
    return EsField.ARTICLES_ORIGINE.getEsFieldName();
  }

  @Override
  public NestedFilterBuilder getNestedFilterBuilder() {
    return new LodaStateNestedFilterBuilder();
  }

  @Override
  public ImmutableSet<String> getSearchIndices() {
    return ALIASES;
  }

  @Override
  public CritereBuilder getCritereBuilder() {
    return new DefaultCritereBuilder(this);
  }

  @Override
  public ChampBuilder getChampBuilder() {
    return new DefaultChampBuilder(this);
  }

  @Override
  public ImmutableSet<ResultConfiguration> getResultsConfigurations() {
    return RESULTS_CONFIGURATIONS;
  }

  @Override
  public Optional<FilteredAggregationBuilder> getFilteredAggregationBuilder() {
    return Optional.of(new LodaStateFilteredAggregationBuilder(this));
  }

  @Override
  public AbstractSearchFactory getFactory() {
    return LawDecreeLegalStatusFactory.getInstance();
  }

  @Override
  public ImmutableSet<String> getEtats() {
    return ImmutableSet.of();
  }

  @Override
  public ImmutableSet<String> getExcludeFieldsFromChampsDTO(RechercheSpecifiqueDTO recherche){
    return ImmutableSet.of();
  }

}
