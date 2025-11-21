package fr.gouv.lf.search.fond.cnil;

import co.elastic.clients.elasticsearch._types.FieldSort;
import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.query_dsl.FunctionScore;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.Fond;
import fr.gouv.lf.commons.core.enums.facet.CnilFacet;
import fr.gouv.lf.commons.core.search.dto.ChampDTO;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.enums.sort.CnilSort;
import fr.gouv.lf.engine.factory.search.AbstractSearchFactory;
import fr.gouv.lf.engine.factory.search.tab.CnilSearchFactory;
import fr.gouv.lf.search.annotation.IsFondConfiguration;
import fr.gouv.lf.search.builder.*;
import fr.gouv.lf.search.builder.cnil.CnilFilterBuilder;
import fr.gouv.lf.search.builder.defaut.DefaultChampBuilder;
import fr.gouv.lf.search.builder.defaut.DefaultCritereBuilder;
import fr.gouv.lf.search.builder.defaut.DefaultRequestAndQueryBuilder;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.fond.*;
import fr.gouv.lf.search.util.SortUtil;
import org.apache.commons.lang3.EnumUtils;

import java.util.*;

@IsFondConfiguration(
  excludeInAllFondRequest = false,
  codesDuFondDansFacetteAllFacet = { Fond.CNIL })
public class CnilConfiguration implements FondConfiguration {

  private static final ImmutableSet<String> INDICES = ImmutableSet
    .of(EsIndexEnum.DATA_NEXT_CNIL.name().toLowerCase());

  private static final ImmutableSet<String> ALIASES = ImmutableSet
    .of(EsIndexEnum.DATA_NEXT_CNIL.getName());

  private static final ImmutableSet<String> NATURES = ImmutableSet.of("DELIBERATION", "DECISION");

  private static final ImmutableSet<String> ORIGINES = ImmutableSet.of("CNIL");

  private static final ImmutableSet<String> STORED_FIELDS = ImmutableSet.of(
    EsField.TITRE_SEARCH.getEsFieldName(),
    EsField.TEXTE_SEARCH.getEsFieldName(),
    EsField.NUM_SEARCH.getEsFieldName());

  private static final ImmutableSet<String> DOC_VALUE_FIELDS = ImmutableSet.of(
    EsField.ID.getEsFieldName(),
    EsField.CID.getEsFieldName(),
    EsField.ETAT.getEsFieldName(),
    EsField.ORIGINE.getEsFieldName(),
    EsField.NATURE.getEsFieldName(),
    EsField.NUM_PARUTION.getEsFieldName(),
    EsField.TITRE_LONG.getEsFieldName(),
    EsField.DATE_DEBUT.getEsFieldName(),
    EsField.DATE_FIN.getEsFieldName(),
    EsField.DATE_PUBLI.getEsFieldName(),
    EsField.NUM.getEsFieldName(),
    EsField.NOR.getEsFieldName());

  private static final ImmutableSet<HighlightFieldConfiguration> HIGHLIGHT_FIELDS = ImmutableSet
    .of(HighlightFieldConfiguration.creerInstancePourChampTexteParDefaut(EsField.TEXTE_SEARCH),
      HighlightFieldConfiguration
        .creerInstancePourChampTitreParDefaut(EsField.TITRE_LONG_SEARCH),HighlightFieldConfiguration
        .creerInstancePourChampTitreParDefaut(EsField.NOR),HighlightFieldConfiguration
        .creerInstancePourChampTitreParDefaut(EsField.NUM));


  private static final ImmutableMap<String, Aggregation> AGGREGATIONS = ImmutableMap.of(
    CnilFacet.TYPE.getName(),
    Aggregation.of(a -> a.terms(ta -> ta.field(CnilFacet.TYPE.getField()).size(100))),
    CnilFacet.NATURE_DELIB.getName(),
    Aggregation.of(a -> a.terms(ta -> ta.field(CnilFacet.NATURE_DELIB.getField()).size(100)))
  );

  /**
   * 	HIGHLIGHT_FIELDS_CONSULTATION used when we want to do highlight on consultation
   *
   *
   * */
  public static final ImmutableSet<HighlightFieldConfiguration> HIGHLIGHT_FIELDS_CONSULTATION = ImmutableSet
    .<HighlightFieldConfiguration>builder()
    .addAll(HighlightFieldConfiguration.standardHighlightWithCustomConfig(0, 0,
      EsField.TITRE_LONG_SEARCH_WITH_STOP_WORDS,
      EsField.TEXTE_HTML,
      EsField.NOR_SEARCH,
      EsField.TITLE_SEARCH_WITH_STOP_WORDS))
    .build();

  private static final ImmutableSet<ResultConfiguration> RESULTS_CONFIGURATIONS = ImmutableSet
    .of();

  private static final ImmutableSet<EnumFacet> FACETTES = ImmutableSet.of(
    CnilFacet.TYPE,
    CnilFacet.NATURE_DELIB);

  private static final String LAST_MISSING_SORT_VALUE = "_last";
  private static final String SORT_ID = EsField.ID.getEsFieldName();
  private static final String SORT_SCORE = EsField._SCORE.getEsFieldName();

  @Override
  public ImmutableSet<String> getExcludeFieldsFromChampsDTO(RechercheSpecifiqueDTO recherche){
    Set<String> excludeFields = new HashSet<>();
    if(!recherche.getChamps().isEmpty()) {
      for(ChampDTO champDTO : recherche.getChamps()) {
        if(TargetType.NUM_DELIB.equals(champDTO.getTypeChamp())){
          excludeFields.add(EsField.NOR.getEsFieldName());
        } else if (TargetType.NOR.equals(champDTO.getTypeChamp())) {
          excludeFields.add(EsField.NUM.getEsFieldName());
        } else if (TargetType.ALL.equals(champDTO.getTypeChamp())
          || TargetType.TITLE.equals(champDTO.getTypeChamp())){
          excludeFields.add(EsField.NOR.getEsFieldName());
          excludeFields.add(EsField.NUM.getEsFieldName());
          excludeFields.add(EsField.NUM_PARUTION.getEsFieldName());
        }
      }
    }
    return ImmutableSet.copyOf(excludeFields);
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
  public RequestAndQueryBuilder getRequestAndQueryBuilder() {
    return new DefaultRequestAndQueryBuilder(this);
  }

  @Override
  public FondFields getFondFields() {
    return new CnilFields();
  }

  @Override
  public FilterBuilder getFilterBuilder() {
    return new CnilFilterBuilder(this);
  }

  @Override
  public SortOptions[] buildSort(String sortName) {
    CnilSort sort = null;
    if (EnumUtils.isValidEnum(CnilSort.class, sortName)) {
      sort = CnilSort.valueOf(sortName);
    }
    final FieldSort.Builder fieldSort;
    if (sort != null) {
      switch (sort) {
        case DATE_DECISION_ASC:
          fieldSort = SortUtil.getInstance()
            .getFieldSort("dateTexte", SortOrder.Asc).missing(LAST_MISSING_SORT_VALUE);
          break;
        case DATE_DECISION_DESC:
          fieldSort = SortUtil.getInstance()
            .getFieldSort("dateTexte", SortOrder.Desc).missing(LAST_MISSING_SORT_VALUE);
          break;
        case DATE_DELIBERATION_ASC:
          fieldSort = SortUtil.getInstance()
            .getFieldSort("datePubli", SortOrder.Asc).missing(LAST_MISSING_SORT_VALUE);
          break;
        case DATE_DELIBERATION_DESC:
          fieldSort = SortUtil.getInstance()
            .getFieldSort("datePubli", SortOrder.Desc).missing(LAST_MISSING_SORT_VALUE);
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

      if (fieldSort != null) {
        return new SortOptions[] { SortOptions.of(so -> so.field(fieldSort.build())) };
      }
    }
    return new SortOptions[0];
  }

  @Override
  public ImmutableSet<EnumFacet> getFacettes() {
    return FACETTES;
  }

  @Override
  public ImmutableSet<NestedConfiguration> getNestedConfigurations() {
    return ImmutableSet.of();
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
    return CnilSearchFactory.getInstance();
  }

  @Override
  public ImmutableSet<String> getEtats() {
    return ImmutableSet.of();
  }

}
