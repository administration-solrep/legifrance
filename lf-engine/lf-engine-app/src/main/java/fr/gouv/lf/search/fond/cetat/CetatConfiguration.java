package fr.gouv.lf.search.fond.cetat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.commons.lang3.EnumUtils;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;

import co.elastic.clients.elasticsearch._types.FieldSort;
import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.query_dsl.FunctionScore;
import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.Fond;
import fr.gouv.lf.commons.core.enums.facet.CetatFacet;
import fr.gouv.lf.commons.core.search.dto.CritereDTO;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.search.enums.TypeRecherche;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.enums.sort.JurisprudenceSort;
import fr.gouv.lf.engine.factory.search.AbstractSearchFactory;
import fr.gouv.lf.engine.factory.search.tab.CetatSearchFactory;
import fr.gouv.lf.search.annotation.IsFondConfiguration;
import fr.gouv.lf.search.builder.ChampBuilder;
import fr.gouv.lf.search.builder.CritereBuilder;
import fr.gouv.lf.search.builder.FilterBuilder;
import fr.gouv.lf.search.builder.FilteredAggregationBuilder;
import fr.gouv.lf.search.builder.NestedFilterBuilder;
import fr.gouv.lf.search.builder.RequestAndQueryBuilder;
import fr.gouv.lf.search.builder.cetat.CetatFilterBuilder;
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
      codesDuFondDansFacetteAllFacet = { Fond.CETAT })
public class CetatConfiguration implements FondConfiguration {

  private static final ImmutableSet<String> INDICES = ImmutableSet
        .of(EsIndexEnum.DATA_NEXT_JURI.name().toLowerCase());

  private static final ImmutableSet<String> ALIASES = ImmutableSet
        .of(EsIndexEnum.DATA_NEXT_JURI.getName());

  private static final ImmutableSet<String> ORIGINES = ImmutableSet.of("CETAT");

  private static final ImmutableSet<String> STORED_FIELDS = ImmutableSet.of(
        EsField.TEXTE_SEARCH.getEsFieldName(), EsField.NUM_SEARCH.getEsFieldName(), EsField.SOMMAIRE_ABSTRATS_SEARCH.getEsFieldName());

  private static final ImmutableSet<String> DOC_VALUE_FIELDS = ImmutableSet.of(
        EsField.ID.getEsFieldName(), EsField.ORIGINE.getEsFieldName(), EsField.NATURE.getEsFieldName(),
        EsField.ETAT.getEsFieldName(), EsField.TITRE_LONG.getEsFieldName(), EsField.DATE_DEBUT.getEsFieldName(),
        EsField.DATE_FIN.getEsFieldName(), EsField.DATE_TEXTE.getEsFieldName(), EsField.JURIDICTION.getEsFieldName());

  // @formatter:off
  private static final ImmutableSet<HighlightFieldConfiguration> HIGHLIGHT_FIELDS = ImmutableSet
        .<HighlightFieldConfiguration>builder()
        .add(HighlightFieldConfiguration
              .creerInstancePourChampTexteParDefaut(EsField.TEXTE_SEARCH))
        .add(HighlightFieldConfiguration
                    .creerInstancePourChampTitreParDefaut(EsField.TITRE_LONG_SEARCH))
        .addAll(HighlightFieldConfiguration.standardHighlight(
              EsField.NUM,
              EsField.NUM_SEARCH,
              EsField.SOMMAIRE_RESUME_PRINCIPAL_SEARCH,
              EsField.SOMMAIRE_ABSTRATS_SEARCH,
              EsField.SOMMAIRE_AUTRE_RESUME_SEARCH,
              EsField.ECLI_SEARCH,
              EsField.PRESIDENT_SEARCH,
              EsField.AVOCATS_SEARCH,
              EsField.RAPPORTEUR_SEARCH,
              EsField.RAPPORTEUR_PUBLIC_SEARCH))
        .build();
  // @formatter:on


  private static final ImmutableMap<String, Aggregation> AGGREGATIONS = ImmutableMap.of(
		  CetatFacet.JURIDICTION_NATURE.getName(),
		  new Aggregation.Builder()
		  	.terms(ta -> ta.field(EsField.NATURE_JURIDICTION.getEsFieldName()))
		  	.aggregations("facetteJuridictionVille", sa -> sa.terms(sta -> sta.field(EsField.JURIDICTION.getEsFieldName()).size(100)))
		  	.build(),
		  CetatFacet.PUBLICATION_RECUEIL.getName(),
		  new Aggregation.Builder()
		  	.terms(ta -> ta.field(EsField.PUBLICATION_RECUEIL.getEsFieldName()))
		  	.build()
		  );

  private static final String LAST_MISSING_SORT_VALUE = "_last";
  private static final String DATE_TEXTE_COMPUTED_FIELD = EsField.DATE_TEXTE_COMPUTED
        .getEsFieldName();
  private static final String SORT_ID = EsField.ID.getEsFieldName();
  private static final String SORT_SCORE = EsField._SCORE.getEsFieldName();

  private static final ImmutableSet<EnumFacet> FACETTES = ImmutableSet
        .of(CetatFacet.JURIDICTION_NATURE, CetatFacet.PUBLICATION_RECUEIL, CetatFacet.PDC_CHECKBOX_RESTREINDRE_ARRET);

  private static final ImmutableSet<ResultConfiguration> RESULTS_CONFIGURATIONS = ImmutableSet
        .of();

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
      return ImmutableSet.of();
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
  public RequestAndQueryBuilder getRequestAndQueryBuilder() {
      return new DefaultRequestAndQueryBuilder(this);
  }

  @Override
  public FondFields getFondFields() {
      return new CetatFields();
  }

  @Override
  public FilterBuilder getFilterBuilder() {
      return new CetatFilterBuilder(this);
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
      return CetatSearchFactory.getInstance();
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
