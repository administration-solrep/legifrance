
package fr.gouv.lf.search.fond.constit;

import co.elastic.clients.elasticsearch._types.FieldSort;
import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.query_dsl.FunctionScore;
import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.TermQuery;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.Fond;
import fr.gouv.lf.commons.core.enums.TypeDecision;
import fr.gouv.lf.commons.core.enums.facet.ConstitFacet;
import fr.gouv.lf.commons.core.search.dto.CritereDTO;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.search.enums.TypeRecherche;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.enums.sort.JurisprudenceSort;
import fr.gouv.lf.engine.factory.search.AbstractSearchFactory;
import fr.gouv.lf.engine.factory.search.tab.ConstitSearchFactory;
import fr.gouv.lf.search.annotation.IsFondConfiguration;
import fr.gouv.lf.search.builder.*;
import fr.gouv.lf.search.builder.constit.ConstitFilterBuilder;
import fr.gouv.lf.search.builder.defaut.DefaultChampBuilder;
import fr.gouv.lf.search.builder.defaut.DefaultCritereBuilder;
import fr.gouv.lf.search.builder.defaut.DefaultRequestAndQueryBuilder;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.fond.*;
import fr.gouv.lf.search.util.SortUtil;
import org.apache.commons.lang3.EnumUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@IsFondConfiguration(
  excludeInAllFondRequest = false,
  codesDuFondDansFacetteAllFacet = { Fond.CONSTIT })
public class ConstitConfiguration implements FondConfiguration {

  private static final ImmutableSet<String> INDICES = ImmutableSet
    .of(EsIndexEnum.DATA_NEXT_JURI.name().toLowerCase());
  private static final ImmutableSet<String> ALIASES = ImmutableSet
    .of(EsIndexEnum.DATA_NEXT_JURI.getName());

  private static final ImmutableSet<String> NATURES = ImmutableSet.of();
  private static final ImmutableSet<String> ORIGINES = ImmutableSet.of("CONSTIT");

  private static final ImmutableSet<String> STORED_FIELDS = ImmutableSet.of(
    EsField.TITRE_SEARCH.getEsFieldName(), EsField.TEXTE_SEARCH.getEsFieldName(),
    EsField.NUM_SEARCH.getEsFieldName(), EsField.TYPE_DECISION_SEARCH.getEsFieldName(),
    EsField.NUM_LOI_DEF_SEARCH.getEsFieldName());

  private static final ImmutableSet<String> DOC_VALUE_FIELDS = ImmutableSet.of(
    EsField.ID.getEsFieldName(), EsField.CID.getEsFieldName(), EsField.ETAT.getEsFieldName(),
    EsField.TITRE_LONG.getEsFieldName(), EsField.ORIGINE.getEsFieldName(), EsField.NATURE.getEsFieldName(),
    EsField.ORIGINE_PUBLI.getEsFieldName(), EsField.NOR.getEsFieldName(), EsField.DATE_DEBUT.getEsFieldName(),
    EsField.DATE_FIN.getEsFieldName(), EsField.DATE_TEXTE.getEsFieldName(),
    EsField.DATE_LOI_DEF.getEsFieldName(), EsField.DATE_PUBLI.getEsFieldName());

  // @formatter:off
  private static final ImmutableSet<HighlightFieldConfiguration> HIGHLIGHT_FIELDS = ImmutableSet
    .<HighlightFieldConfiguration>builder()
    .add(HighlightFieldConfiguration
      .creerInstancePourChampTexteParDefaut(EsField.TEXTE_SEARCH))
    .add(HighlightFieldConfiguration
      .creerInstancePourChampTitreParDefaut(EsField.TITRE_LONG_SEARCH))
    .addAll(HighlightFieldConfiguration.standardHighlight(
      EsField.NUM_SEARCH,
      EsField.NUM,
      EsField.SOMMAIRE_RESUME_PRINCIPAL_SEARCH,
      EsField.SOMMAIRE_ABSTRATS_SEARCH,
      EsField.SOMMAIRE_AUTRE_RESUME_SEARCH,
      EsField.NOR_SEARCH,
      EsField.NOR))
    .build();
  // @formatter:on

  private static final ImmutableSet<NestedConfiguration> NESTED_CONFIGURATIONS = ImmutableSet.of();
  private static final String LAST_MISSING_SORT_VALUE = "_last";
  private static final String DATE_TEXTE_COMPUTED_FIELD = EsField.DATE_TEXTE_COMPUTED.getEsFieldName();
  private static final String SORT_ID = EsField.ID.getEsFieldName();
  private static final String SORT_SCORE = EsField._SCORE.getEsFieldName();

  private static final ImmutableMap<String, Aggregation> AGGREGATIONS = new ImmutableMap.Builder<String, Aggregation>()
    .put(ConstitFacet.NATURE_AUTRE.getName(),
      Aggregation.of(a -> a.terms(ta -> ta.field(ConstitFacet.NATURE_AUTRE.getField()).size(100))))

    .put(ConstitFacet.NATURE_CONSTIT.getName(),
      Aggregation.of(a -> a.terms(ta -> ta.field(ConstitFacet.NATURE_CONSTIT.getField()).size(100))))

    .put(ConstitFacet.NATURE_NORME_AUTRE.getName(),
      Aggregation.of(a -> a.terms(ta -> ta.field(ConstitFacet.NATURE_NORME_AUTRE.getField()).size(100))))

    .put(ConstitFacet.NATURE_ELCT.getName(),
      Aggregation.of(a -> a.terms(ta -> ta.field(ConstitFacet.NATURE_ELCT.getField()).size(100))))

    .put("filterConstit",
      Aggregation.of(a -> a
        .filter(TermQuery.of(tq -> tq.field(EsField.TYPE_DECISION.getEsFieldName()).value(TypeDecision.NORME.getLabel()))._toQuery())
        .aggregations(ConstitFacet.SOLUTION_CONSTIT.getName(), sa -> sa
          .terms(sta -> sta.field(ConstitFacet.SOLUTION_CONSTIT.getField()).size(200)))
      )
    )

    .put("filterElect",
      Aggregation.of(a -> a
        .filter(TermQuery.of(tq -> tq.field(EsField.TYPE_DECISION.getEsFieldName()).value(TypeDecision.CONTENTIEUX_ELECT.getLabel()))._toQuery())
        .aggregations(ConstitFacet.SOLUTION_ELECT.getName(), sa -> sa
          .terms(sta -> sta.field(ConstitFacet.SOLUTION_ELECT.getField()).size(200)))
      )
    )

    .put("filterAutre",
      Aggregation.of(a -> a
        .filter(TermQuery.of(tq -> tq.field(EsField.TYPE_DECISION.getEsFieldName()).value(TypeDecision.AUTRE.getLabel()))._toQuery())
        .aggregations(ConstitFacet.SOLUTION_AUTRE.getName(), sa -> sa
          .terms(sta -> sta.field(ConstitFacet.SOLUTION_AUTRE.getField()).size(200)))
      )
    )
    .build();

  private static final ImmutableSet<EnumFacet> FACETTES = ImmutableSet.of(
    ConstitFacet.NATURE_AUTRE, ConstitFacet.NATURE_CONSTIT, ConstitFacet.NATURE_NORME_AUTRE,
    ConstitFacet.NATURE_ELCT, ConstitFacet.SOLUTION_CONSTIT, ConstitFacet.SOLUTION_ELECT,
    ConstitFacet.SOLUTION_AUTRE);

  private static final ImmutableSet<ResultConfiguration> RESULTS_CONFIGURATIONS = ImmutableSet
    .of();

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
  public ImmutableSet<String> getAliases() {
    return ALIASES;
  }

  @Override
  public ImmutableSet<String> getIndices() {
    return INDICES;
  }

  @Override
  public RequestAndQueryBuilder getRequestAndQueryBuilder() {
    return new DefaultRequestAndQueryBuilder(this);
  }

  @Override
  public FondFields getFondFields() {
    return new ConstitFields();
  }

  @Override
  public FilterBuilder getFilterBuilder() {
    return new ConstitFilterBuilder(this);
  }

  @Override
  public SortOptions[] buildSort(String sortName) {
    JurisprudenceSort sort = null;

    if (EnumUtils.isValidEnum(JurisprudenceSort.class, sortName)) {
      sort = JurisprudenceSort.valueOf(sortName);
    }
    final FieldSort.Builder fieldSort;

    if (sort != null) {
      switch (sort) {
        case DATE_DESC:
          fieldSort = SortUtil.getInstance()
            .getFieldSort(DATE_TEXTE_COMPUTED_FIELD, SortOrder.Desc)
            .missing(LAST_MISSING_SORT_VALUE);
          break;
        case DATE_ASC:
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
      return new SortOptions[] { SortOptions.of(so -> so.field(fieldSort.build())) };
    }

    return new SortOptions[0];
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
  public NestedFilterBuilder getNestedFilterBuilder() {
    return null;
  }

  @Override
  public ImmutableSet<String> getSearchIndices() {
    return ALIASES;
  }

  @Override
  public List<FunctionScore> getBoost(RechercheSpecifiqueDTO recherche) {
    return new ArrayList<>();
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
    return Optional.empty();
  }

  @Override
  public AbstractSearchFactory getFactory() {
    return ConstitSearchFactory.getInstance();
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
  public Query aucunDesMotsChampsTexteQueryBuilder(Map<String, Float> fields, CritereDTO critere,
                                                   Operator orOperator, TypeRecherche typeRecherche, String dateField, TargetType typeChamp) {
    return DefaultCritereBuilder.checkWildCardsAndGeneratesimpleQueryStringWithNoFlagOrAllWordsQuery(fields, critere, orOperator, typeRecherche, dateField, typeChamp);
  }

  @Override
  public Query tousLesMotsDansUnChampChampTexteQueryBuilder(Map<String, Float> fields, CritereDTO critere,
                                                            Operator allWordsQueryOperator, String dateField, TargetType typeChamp) {
    return DefaultCritereBuilder.checkWildCardsAndGenerateQueryStringOrAllWordsQuery(critere, fields, dateField, allWordsQueryOperator, typeChamp);
  }

}
