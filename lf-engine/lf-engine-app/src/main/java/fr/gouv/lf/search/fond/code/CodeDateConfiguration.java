package fr.gouv.lf.search.fond.code;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import fr.gouv.lf.search.builder.code.*;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;

import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.query_dsl.FunctionScore;
import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.Fond;
import fr.gouv.lf.commons.core.enums.facet.CodeFacet;
import fr.gouv.lf.commons.core.search.dto.CritereDTO;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.search.enums.TypeRecherche;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.engine.factory.search.AbstractSearchFactory;
import fr.gouv.lf.engine.factory.search.legi.CodeReleaseDateFactory;
import fr.gouv.lf.search.annotation.IsFondConfiguration;
import fr.gouv.lf.search.builder.ChampBuilder;
import fr.gouv.lf.search.builder.CritereBuilder;
import fr.gouv.lf.search.builder.FilterBuilder;
import fr.gouv.lf.search.builder.FilteredAggregationBuilder;
import fr.gouv.lf.search.builder.NestedFilterBuilder;
import fr.gouv.lf.search.builder.RequestAndQueryBuilder;
import fr.gouv.lf.search.builder.defaut.DefaultChampBuilder;
import fr.gouv.lf.search.builder.defaut.DefaultCritereBuilder;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.enums.NestedField;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.FondFields;
import fr.gouv.lf.search.fond.HighlightFieldConfiguration;
import fr.gouv.lf.search.fond.NestedConfiguration;
import fr.gouv.lf.search.fond.ResultConfiguration;

@IsFondConfiguration(excludeInAllFondRequest = true, codesDuFondDansFacetteAllFacet = { Fond.CODE })
public class CodeDateConfiguration implements FondConfiguration {

  private static final ImmutableSet<String> INDICES = ImmutableSet
        .of(EsIndexEnum.DATA_NEXT_LEGI.name().toLowerCase());
  private static final ImmutableSet<String> ALIASES = ImmutableSet
        .of(EsIndexEnum.DATA_NEXT_LEGI.getName());

  private static final ImmutableSet<String> NATURES = ImmutableSet.of("CODE");
  private static final ImmutableSet<String> ORIGINES = ImmutableSet.of("LEGI");

  private static final ImmutableSet<String> STORED_FIELDS = ImmutableSet.of(
        EsField.TITRE_SEARCH.getEsFieldName(), EsField.TEXTE_SEARCH.getEsFieldName(),
        EsField.NUM_SEARCH.getEsFieldName());

  private static final ImmutableSet<String> DOC_VALUE_FIELDS = ImmutableSet.of(
        EsField.ID.getEsFieldName(), EsField.CID.getEsFieldName(),
        EsField.ETAT.getEsFieldName(), EsField.ORIGINE.getEsFieldName(),
        EsField.NATURE.getEsFieldName(), EsField.TITRE_LONG.getEsFieldName(),
        EsField.DATE_DEBUT.getEsFieldName(), EsField.DATE_FIN.getEsFieldName(),
        EsField.DATE_PUBLI.getEsFieldName());

  private static final ImmutableSet<HighlightFieldConfiguration> HIGHLIGHT_FIELDS = ImmutableSet
        .of(HighlightFieldConfiguration
              .creerInstancePourChampTitreParDefaut(EsField.TITRE_LONG_SEARCH));

  private static final ImmutableMap<String, Aggregation> AGGREGATIONS = ImmutableMap.of(
		  CodeFacet.NOM_CODE.getName(),
		  Aggregation.of(a -> a.terms(ta -> ta.field(CodeFacet.NOM_CODE.getField()).size(200))),
		  CodeFacet.ARTICLE_LEGAL_STATUS.getName(),
		  Aggregation.of(a -> a
				  .nested(na -> na.path(NestedField.ARTICLES.getValue()))
				  .aggregations(CodeFacet.ARTICLE_LEGAL_STATUS.getName(), sa -> sa
						  .terms(ta -> ta.size(100).field(CodeFacet.ARTICLE_LEGAL_STATUS.getField()))
						  ))
		  );

  private static final ImmutableSet<NestedConfiguration> NESTED_CONFIGURATIONS = ImmutableSet
        .of(new NestedConfiguration(NestedField.ARTICLES),
                new NestedConfiguration(NestedField.TEXTESTITLES));

  private static final ImmutableSet<EnumFacet> FACETTES = ImmutableSet.of(CodeFacet.NOM_CODE, CodeFacet.ARTICLE_LEGAL_STATUS);

  private static final ImmutableSet<ResultConfiguration> RESULTS_CONFIGURATIONS = ImmutableSet
        .of(ResultConfiguration.ARTICLES_LEGI);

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
      return new CodeDateRequestAndQueryBuilder(this);
  }

  @Override
  public FondFields getFondFields() {
      return new CodeDateFields();
  }

  @Override
  public FilterBuilder getFilterBuilder() {
      return new CodeDateFilterBuilder(this);
  }

  @Override
  public SortOptions[] buildSort(String sortName) {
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

  /**
   * Le but de ce boost est de reproduire la pertinence souhaitée avec le commit 548eea48 (revert
   * avec le commit 48c75918) mais en évitant d'impacter les résultats des critères de recherche.
   * En effet, il est important que les critères de recherche soient appliquées sur le même article
   * et pas sur l'ensemble des articles
   *
   * @see <a href=
   *      "http://lyovgitlabidl.swordgroup.lan/IDL_DILA_LEGIFRANCE/lf-engine/merge_requests/159/diffs">Correction
   *      de pertinence incorrecte car altère les résultats</a>
   */
  @Override
  public List<FunctionScore> getBoost(RechercheSpecifiqueDTO recherche) {
    return boosterService.buildBoostCodeDate(recherche);
  }

  @Override
  public NestedFilterBuilder getNestedFilterBuilder() {
      return new CodeDateNestedFilterBuilder();
  }

  @Override
  public ImmutableSet<String> getSearchIndices() {
      return ALIASES;
  }

  @Override
  public CritereBuilder getCritereBuilder() {
      return new CodeDateCritereBuilder(this);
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
      return Optional.of(new CodeDateFilteredAggregationBuilder(this));
  }

  @Override
  public AbstractSearchFactory getFactory() {
      return CodeReleaseDateFactory.getInstance();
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
