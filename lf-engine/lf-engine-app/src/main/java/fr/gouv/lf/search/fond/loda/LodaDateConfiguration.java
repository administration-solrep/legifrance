
package fr.gouv.lf.search.fond.loda;

import co.elastic.clients.elasticsearch._types.*;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.query_dsl.FunctionScore;
import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.json.JsonData;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.Fond;
import fr.gouv.lf.commons.core.enums.facet.LawDecreeFacet;
import fr.gouv.lf.commons.core.enums.nature.LODANature;
import fr.gouv.lf.commons.core.enums.nature.TextNature;
import fr.gouv.lf.commons.core.search.dto.CritereDTO;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.search.enums.TypeRecherche;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.enums.sort.LawDecreeReleaseDateSort;
import fr.gouv.lf.engine.factory.search.AbstractSearchFactory;
import fr.gouv.lf.engine.factory.search.legi.LawDecreeReleaseDateFactory;
import fr.gouv.lf.search.annotation.IsFondConfiguration;
import fr.gouv.lf.search.builder.*;
import fr.gouv.lf.search.builder.defaut.DefaultChampBuilder;
import fr.gouv.lf.search.builder.defaut.DefaultCritereBuilder;
import fr.gouv.lf.search.builder.loda.LodaDateFilterBuilder;
import fr.gouv.lf.search.builder.loda.LodaDateFilteredAggregationBuilder;
import fr.gouv.lf.search.builder.loda.LodaDateNestedFilterBuilder;
import fr.gouv.lf.search.builder.loda.LodaDateRequestAndQueryBuilder;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.enums.NestedField;
import fr.gouv.lf.search.fond.*;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import fr.gouv.lf.search.util.SortUtil;
import org.apache.commons.lang3.EnumUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Stream;

import static fr.gouv.lf.search.util.QueryBuilderUtils.createExponentialDecayFunction;

@IsFondConfiguration(codesDuFondDansFacetteAllFacet = { Fond.LEGI }, excludeInAllFondRequest = true)
public class LodaDateConfiguration implements FondConfiguration {

  private static final ImmutableSet<String> INDICES = ImmutableSet
    .of(EsIndexEnum.DATA_NEXT_LEGI.name().toLowerCase());
  private static final ImmutableSet<String> ALIASES = ImmutableSet
    .of(EsIndexEnum.DATA_NEXT_LEGI.getName());

  private static final ImmutableSet<String> NATURES = ImmutableSet.of("LOI", "ORDONNANCE",
    "DECRET_LOI", "DECRET", "ARRETE", "CONSTITUTION", "DECISION", "CONVENTION", "DECLARATION",
    "ACCORD_FONCTION_PUBLIQUE", LODANature.DELIBERATION.name());

  private static final ImmutableSet<String> ORIGINES = ImmutableSet.of("JORF", "LEGI");

  private static final ImmutableSet<String> STORED_FIELDS = ImmutableSet.of();

  private static final ImmutableSet<String> DOC_VALUE_FIELDS = ImmutableSet.of();

  // @formatter:off
  private static final ImmutableSet<String> INCLUDE_FIELDS = ImmutableSet.of(
    EsField.DOSSIERS_LEGISLATIFS.getEsFieldName(),
    EsField.TITRE_SEARCH.getEsFieldName(),
    EsField.TEXTE_SEARCH.getEsFieldName(),
    EsField.NUM_SEARCH.getEsFieldName(),
    EsField.ID.getEsFieldName(),
    EsField.CID.getEsFieldName(),
    EsField.ETAT.getEsFieldName(),
    EsField.ORIGINE.getEsFieldName(),
    EsField.NATURE.getEsFieldName(),
    EsField.TITRE_LONG.getEsFieldName(),
    EsField.DATE_DEBUT.getEsFieldName(),
    EsField.DATE_FIN.getEsFieldName(),
    EsField.DATE_PUBLI.getEsFieldName(),
    EsField.NOR.getEsFieldName(),
    EsField.APPELLATIONS.getEsFieldName()
  );

  private static final ImmutableSet<String> EXCLUDE_FIELDS = ImmutableSet.of();

  private static final ImmutableSet<HighlightFieldConfiguration> HIGHLIGHT_FIELDS = ImmutableSet
    .<HighlightFieldConfiguration>builder()
    .add(HighlightFieldConfiguration
      .creerInstancePourChampTitreParDefaut(EsField.TITRE_LONG_SEARCH))
    .addAll(HighlightFieldConfiguration.standardHighlight(
      EsField.NOTICE_SEARCH,
      EsField.VISAS_SEARCH,
      EsField.NOTA_SEARCH,
      EsField.NOR,
      EsField.NOR_SEARCH,
      EsField.TRAVAUX_SEARCH,
      EsField.LEGI_SIGNATAIRE_SEARCH,
      EsField.NUM_SEARCH,
      EsField.NUM,
      EsField.APPELLATIONS_SUGGEST))
    .build();
  // @formatter:on

  private static final ImmutableMap<String, Aggregation> AGGREGATIONS = ImmutableMap.of(
    LawDecreeFacet.NATURE.getName(),
    new Aggregation.Builder().terms(ta -> ta.field(LawDecreeFacet.NATURE.getField()).size(100)).build(),
    LawDecreeFacet.ARTICLE_LEGAL_STATUS.getName(),
    new Aggregation.Builder().nested(na -> na.path(NestedField.ARTICLES.getValue()))
      .aggregations(
        LawDecreeFacet.ARTICLE_LEGAL_STATUS.getName(),
        a -> a.terms(ta -> ta.size(100).field(LawDecreeFacet.ARTICLE_LEGAL_STATUS.getField()))
      )
      .build()
  );

  private static final String LAST_MISSING_SORT_VALUE = "_last";
  private static final String PAINLESS_SCRIPT_LANG = "painless";
  private static final String SORT_ID = EsField.ID.getEsFieldName();
  private static final String SORT_SCORE = EsField._SCORE.getEsFieldName();
  private static final ScriptSortType NUMBER_SCRIPT_SORT_TYPE = ScriptSortType.Number;
  private static final String NATURE_ORDER_PARAMETER_NAME = "nature";
  private static final List<String> NATURE_ORDER = Arrays.asList("LOI", "ORDONNANCE", "DECRET-LOI",
    "DECRET", "ARRETE", "DECISION", "DELIBERATION", "CIRCULAIRE", "INSTRUCTION", "AVIS",
    "AUTRE");
  private static final String DATE_TEXTE_COMPUTED_FIELD = EsField.DATE_TEXTE_COMPUTED.getEsFieldName();
  private static final String DATE_PUBLI_COMPUTED_FIELD = EsField.DATE_PUBLI_COMPUTED.getEsFieldName();

  private static final ImmutableSet<NestedConfiguration> NESTED_CONFIGURATIONS = ImmutableSet
    .of(new NestedConfiguration(NestedField.ARTICLES));

  private static final ImmutableSet<EnumFacet> FACETTES = ImmutableSet.of(LawDecreeFacet.NATURE,
    LawDecreeFacet.TEXT_LEGAL_STATUS, LawDecreeFacet.ARTICLE_LEGAL_STATUS);

  private static final ImmutableSet<ResultConfiguration> RESULTS_CONFIGURATIONS = ImmutableSet
    .of(ResultConfiguration.ARTICLES_LEGI);

  @Override
  public ImmutableSet<String> getAliases() {
    return getSearchIndices();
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
    return INCLUDE_FIELDS;
  }

  @Override
  public ImmutableSet<String> getExcludeFields() {
    return EXCLUDE_FIELDS;
  }

  @Override
  public ImmutableSet<String> getStoredFields() {
    return STORED_FIELDS;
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
    return AGGREGATIONS;
  }

  @Override
  public RequestAndQueryBuilder getRequestAndQueryBuilder() {
    return new LodaDateRequestAndQueryBuilder(this);
  }

  @Override
  public FondFields getFondFields() {
    return new LodaDateFields();
  }

  @Override
  public FilterBuilder getFilterBuilder() {
    return new LodaDateFilterBuilder(this);
  }

  @Override
  public SortOptions[] buildSort(String sortName) {
    LawDecreeReleaseDateSort sort = null;
    if (EnumUtils.isValidEnum(LawDecreeReleaseDateSort.class, sortName)) {
      sort = LawDecreeReleaseDateSort.valueOf(sortName);
    }
    final FieldSort.Builder fieldSort;
    ScriptSort.Builder natureSort = getNatureOrderSort(EsField.NATURE.getEsFieldName(), SortOrder.Asc);
    if (sort != null) {
      switch (sort) {
        case PUBLICATION_DATE_ASC:
          fieldSort = SortUtil.getInstance()
            .getFieldSort(DATE_PUBLI_COMPUTED_FIELD, SortOrder.Asc)
            .missing(LAST_MISSING_SORT_VALUE);
          break;
        case PUBLICATION_DATE_DESC:
          fieldSort = SortUtil.getInstance()
            .getFieldSort(DATE_PUBLI_COMPUTED_FIELD, SortOrder.Desc)
            .missing(LAST_MISSING_SORT_VALUE);
          break;
        case SIGNATURE_DATE_DESC:
          fieldSort = SortUtil.getInstance()
            .getFieldSort(DATE_TEXTE_COMPUTED_FIELD, SortOrder.Desc)
            .missing(LAST_MISSING_SORT_VALUE);
          break;
        case SIGNATURE_DATE_ASC:
          fieldSort = SortUtil.getInstance()
            .getFieldSort(DATE_TEXTE_COMPUTED_FIELD, SortOrder.Asc)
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
  public List<FunctionScore> getBoost(RechercheSpecifiqueDTO recherche) {
    return boosterService.buildBoostLoda(recherche, DATE_TEXTE_COMPUTED_FIELD);
  }

  @Override
  public NestedFilterBuilder getNestedFilterBuilder() {
    return new LodaDateNestedFilterBuilder();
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
    // Pas d'aggrégation sur champ nested
    return Optional.of(new LodaDateFilteredAggregationBuilder(this));
  }

  @Override
  public AbstractSearchFactory getFactory() {
    return LawDecreeReleaseDateFactory.getInstance();
  }

  @Override
  public ImmutableSet<String> getEtats() {
    return ImmutableSet.of();
  }

  @Override
  public ImmutableSet<String> getExcludeFieldsFromChampsDTO(RechercheSpecifiqueDTO recherche){
    return ImmutableSet.of();
  }

  @Override
  public Query aucunDesMotsChampsArticleQueryBuilder(Map<String, Float> fields, CritereDTO critere,
                                                     Operator orOperator, TypeRecherche typeRecherche, String dateField, TargetType typeChamp) {
    return DefaultCritereBuilder.checkWildCardsAndGeneratesimpleQueryStringWithNoFlagOrAllWordsQuery(fields, critere, orOperator, typeRecherche, dateField, typeChamp);
  }

  @Override
  public Query tousLesMotsDansUnChampChampArticleQueryBuilder(Map<String, Float> fields, CritereDTO critere,
                                                              Operator allWordsQueryOperator, String dateField, TargetType typeChamp) {
    return DefaultCritereBuilder.checkWildCardsAndGenerateQueryStringOrAllWordsQuery(critere, fields, dateField, allWordsQueryOperator, typeChamp);
  }

}
