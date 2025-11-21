package fr.gouv.lf.search.fond.acco;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.apache.commons.lang3.EnumUtils;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;

import co.elastic.clients.elasticsearch._types.FieldSort;
import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.aggregations.AggregationBuilders;
import co.elastic.clients.elasticsearch._types.query_dsl.FunctionScore;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.Fond;
import fr.gouv.lf.commons.core.enums.facet.AccoFacet;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.enums.sort.AccoSort;
import fr.gouv.lf.engine.factory.search.AbstractSearchFactory;
import fr.gouv.lf.engine.factory.search.tab.AccoSearchFactory;
import fr.gouv.lf.search.annotation.IsFondConfiguration;
import fr.gouv.lf.search.builder.ChampBuilder;
import fr.gouv.lf.search.builder.CritereBuilder;
import fr.gouv.lf.search.builder.FilterBuilder;
import fr.gouv.lf.search.builder.FilteredAggregationBuilder;
import fr.gouv.lf.search.builder.NestedFilterBuilder;
import fr.gouv.lf.search.builder.RequestAndQueryBuilder;
import fr.gouv.lf.search.builder.acco.AccoFilterBuilder;
import fr.gouv.lf.search.builder.defaut.DefaultChampBuilder;
import fr.gouv.lf.search.builder.defaut.DefaultCritereBuilder;
import fr.gouv.lf.search.builder.defaut.DefaultRequestAndQueryBuilder;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.FondFields;
import fr.gouv.lf.search.fond.HighlightFieldConfiguration;
import fr.gouv.lf.search.fond.NestedConfiguration;
import fr.gouv.lf.search.fond.ResultConfiguration;
import fr.gouv.lf.search.util.SortUtil;

@IsFondConfiguration(
      excludeInAllFondRequest = false,
      codesDuFondDansFacetteAllFacet = { Fond.ACCO })
public class AccoConfiguration implements FondConfiguration {

  private static final ImmutableSet<String> INDICES = ImmutableSet
        .of(EsIndexEnum.DATA_NEXT_ACCORD.name().toLowerCase());
  private static final ImmutableSet<String> ALIASES = ImmutableSet
        .of(EsIndexEnum.DATA_NEXT_ACCORD.getName());

  private static final ImmutableSet<String> NATURES = ImmutableSet.of();
  private static final ImmutableSet<String> ORIGINES = ImmutableSet.of();

  private static final ImmutableSet<String> STORED_FIELDS = ImmutableSet.of(
        EsField.ATTACHMENT_CONTENT_SEARCH.getEsFieldName());
  private static final ImmutableSet<String> DOC_VALUE_FIELDS = ImmutableSet.of(
        EsField.ID.getEsFieldName(), EsField.TITRE_TEXTE.getEsFieldName(),
        EsField.ORIGINE.getEsFieldName(), EsField.NATURE.getEsFieldName(),
        EsField.DATE_TEXTE.getEsFieldName(), EsField.DATE_DEBUT.getEsFieldName(),
        EsField.DATE_FIN.getEsFieldName(), EsField.ATTACHEMENT_URL.getEsFieldName(),
        EsField.ATTACHMENT_CONTENT_LENGTH.getEsFieldName(),
        EsField.DATE_DIFFUSION.getEsFieldName(),
        EsField.THEMES_LIBELLE.getEsFieldName(),
        EsField.CONFORME_VERSION_INTEGRALE.getEsFieldName(),
        EsField.RAISON_SOCIALE.getEsFieldName(), EsField.NUMERO.getEsFieldName(),
        EsField.CODE_IDCC.getEsFieldName());


  // @formatter:off
  private static final ImmutableSet<HighlightFieldConfiguration> HIGHLIGHT_FIELDS = ImmutableSet
        .<HighlightFieldConfiguration>builder()
        .add(HighlightFieldConfiguration
              .creerInstancePourChampTitreParDefaut(EsField.TITRE_TEXTE_SEARCH))
        .add(HighlightFieldConfiguration
              .creerInstancePourChampTexteParDefaut(EsField.ATTACHMENT_CONTENT_SEARCH))
        .addAll(HighlightFieldConfiguration.standardHighlight(
              EsField.RAISON_SOCIALE_SEARCH,
              EsField.CODE_IDCC_SEARCH,
              EsField.CODE_APE_SEARCH,
              EsField.SIRET_SEARCH,
              EsField.THEMES_LIBELLE_SEARCH,
              EsField.NUMERO_SEARCH,
              EsField.ADRESSE_VILLE_SEARCH,
              EsField.CODE_POSTAL))
        .build();
  // @formatter:on

  private static final ImmutableMap<String, Aggregation> AGGREGATIONS = ImmutableMap.of(
		  AccoFacet.THEME.getName(),
		  AggregationBuilders.terms(ta -> ta.field(AccoFacet.THEME.getField()).size(100)),
		  AccoFacet.SIGNATAIRE.getName(),
		  AggregationBuilders.terms(ta -> ta.field(AccoFacet.SIGNATAIRE.getField()).size(100)));
  private static final ImmutableSet<EnumFacet> FACETTES = ImmutableSet.of(AccoFacet.THEME,
        AccoFacet.SIGNATAIRE);
  private static final ImmutableSet<NestedConfiguration> NESTED_CONFIGURATIONS = ImmutableSet.of();
  private static final ImmutableSet<ResultConfiguration> RESULTS_CONFIGURATIONS = ImmutableSet
        .of();

  private static final String DATE_TEXTE_FIELD = EsField.DATE_TEXTE.getEsFieldName();
  // TODO extraire dans la classe mère
  private static final String LAST_MISSING_SORT_VALUE = "_last";
  private static final String SORT_ID = EsField.ID.getEsFieldName();
  private static final String SORT_SCORE = EsField._SCORE.getEsFieldName();

  /**
   * 	HIGHLIGHT_FIELDS_CONSULTATION used when we want to do highlight on consultation
   *
   *
   * */
  public static final ImmutableSet<HighlightFieldConfiguration> HIGHLIGHT_FIELDS_CONSULTATION = ImmutableSet
          .<HighlightFieldConfiguration>builder()
          .addAll(HighlightFieldConfiguration.standardHighlightWithCustomConfig(0, 0,
              EsField.TITRE_TEXTE_SEARCH_WITH_STOP_WORDS,
              EsField.RAISON_SOCIALE_SEARCH_WITH_STOP_WORDS,
              EsField.SIRET_SEARCH,
              EsField.CODE_IDCC_SEARCH,
              EsField.CODE_APE_SEARCH,
              EsField.NUMERO_SEARCH,
              EsField.THEMES_LIBELLE_SEARCH_WITH_STOP_WORDS,
              EsField.SYNDICATS_LIBELLE))
          .build();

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
      return ImmutableSet.of(EsField.DATA.getEsFieldName());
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
      return new AccoFields();
  }

  @Override
  public FilterBuilder getFilterBuilder() {
      return new AccoFilterBuilder(this);
  }

  @Override
  public SortOptions[] buildSort(String sortName) {

      AccoSort sort = null;
      if (EnumUtils.isValidEnum(AccoSort.class, sortName)) {
        sort = AccoSort.valueOf(sortName);
      }
      final FieldSort.Builder fieldSort;

      if (sort != null) {
        switch (sort) {
        case DATE_DESC:
            fieldSort = SortUtil.getInstance().getFieldSort(DATE_TEXTE_FIELD, SortOrder.Desc)
                  .missing(LAST_MISSING_SORT_VALUE);
            break;
        case DATE_ASC:
            fieldSort = SortUtil.getInstance().getFieldSort(DATE_TEXTE_FIELD, SortOrder.Asc)
                  .missing(LAST_MISSING_SORT_VALUE);
            break;
        case DATE_PUBLI_DESC:
            fieldSort = SortUtil.getInstance()
                  .getFieldSort(EsField.DATE_DIFFUSION.getEsFieldName(), SortOrder.Desc)
                  .missing(LAST_MISSING_SORT_VALUE);
            break;
        case DATE_PUBLI_ASC:
            fieldSort = SortUtil.getInstance()
                  .getFieldSort(EsField.DATE_DIFFUSION.getEsFieldName(), SortOrder.Asc)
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
      return AccoSearchFactory.getInstance();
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
