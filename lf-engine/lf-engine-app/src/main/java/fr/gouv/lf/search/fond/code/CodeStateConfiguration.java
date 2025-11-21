package fr.gouv.lf.search.fond.code;

import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.FunctionScore;
import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.facet.CodeFacet;
import fr.gouv.lf.commons.core.search.dto.CritereDTO;
import fr.gouv.lf.commons.core.search.dto.FiltreDTO;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.search.enums.TypeRecherche;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.engine.factory.search.AbstractSearchFactory;
import fr.gouv.lf.engine.factory.search.legi.CodeLegalStatusFactory;
import fr.gouv.lf.search.annotation.IsFondConfiguration;
import fr.gouv.lf.search.builder.*;
import fr.gouv.lf.search.builder.code.CodeStateCritereBuilder;
import fr.gouv.lf.search.builder.code.CodeStateFilterBuilder;
import fr.gouv.lf.search.builder.code.CodeStateFilteredAggregationBuilder;
import fr.gouv.lf.search.builder.code.CodeStateNestedFilterBuilder;
import fr.gouv.lf.search.builder.defaut.DefaultChampBuilder;
import fr.gouv.lf.search.builder.defaut.DefaultCritereBuilder;
import fr.gouv.lf.search.builder.loda.LegiStateRequestAndQueryBuilder;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.enums.NestedField;
import fr.gouv.lf.search.fond.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@IsFondConfiguration(excludeInAllFondRequest = true, codesDuFondDansFacetteAllFacet = {})
public class CodeStateConfiguration implements FondConfiguration {

  private static final ImmutableSet<String> INDICES = ImmutableSet
        .of(EsIndexEnum.DATA_NEXT_TEXT_ARTI.name().toLowerCase());
  private static final ImmutableSet<String> ALIASES = ImmutableSet
        .of(EsIndexEnum.DATA_NEXT_TEXT_ARTI.getName());

  private static final ImmutableSet<String> NATURES = ImmutableSet.of("CODE");
  private static final ImmutableSet<String> ORIGINES = ImmutableSet.of("LEGI");

  private static final ImmutableSet<String> DOC_VALUE_FIELDS = ImmutableSet.of();

  private static final ImmutableSet<HighlightFieldConfiguration> HIGHLIGHT_FIELDS = ImmutableSet
        .of();

  private static final ImmutableSet<NestedConfiguration> NESTED_CONFIGURATIONS = ImmutableSet.of(
        new NestedConfiguration(NestedField.ARTICLES),
        new NestedConfiguration(NestedField.TEXTESTITLES));

  private static final ImmutableSet<EnumFacet> FACETTES = ImmutableSet.of(CodeFacet.TEXT_NOM_CODE,
        CodeFacet.TEXT_LEGAL_STATUS, CodeFacet.ARTICLE_LEGAL_STATUS);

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
    		  CodeFacet.TEXT_NOM_CODE.getName(),
    		  Aggregation.of(a -> a
    				  .nested(na -> na.path(NestedField.TEXTESTITLES.getValue()))
    				  .aggregations(CodeFacet.TEXT_NOM_CODE.getName(), sa -> sa
    						  .terms(ta -> ta.size(200).field(CodeFacet.TEXT_NOM_CODE.getField()))
    						  )),
    		  CodeFacet.TEXT_LEGAL_STATUS.getName(),
    		  Aggregation.of(a -> a
    				  .nested(na -> na.path(NestedField.TEXTESTITLES.getValue()))
    				  .aggregations(CodeFacet.TEXT_LEGAL_STATUS.getName(), sa -> sa
    						  .terms(ta -> ta.size(100).field(CodeFacet.TEXT_LEGAL_STATUS.getField()))
    						  )),
    		  CodeFacet.ARTICLE_LEGAL_STATUS.getName(),
    		  Aggregation.of(a -> a
    				  .nested(na -> na.path(NestedField.ARTICLES.getValue()))
    				  .aggregations(CodeFacet.ARTICLE_LEGAL_STATUS.getName(), sa -> sa
    						  .terms(ta -> ta.size(100).field(CodeFacet.ARTICLE_LEGAL_STATUS.getField()))
    						  ))
    		 );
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
    return boosterService.buildBoostCodeState(recherche);
  }

  @Override
  public RequestAndQueryBuilder getRequestAndQueryBuilder() {
      return new LegiStateRequestAndQueryBuilder(this);
  }

  @Override
  public FondFields getFondFields() {
      return new CodeStateFields();
  }

  @Override
  public FilterBuilder getFilterBuilder() {
      return new CodeStateFilterBuilder(this);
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
      return new CodeStateNestedFilterBuilder();
  }

  @Override
  public ImmutableSet<String> getSearchIndices() {
      return ALIASES;
  }

  @Override
  public CritereBuilder getCritereBuilder() {
      return new CodeStateCritereBuilder(this);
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
      return Optional.of(new CodeStateFilteredAggregationBuilder(this));
  }

  @Override
  public AbstractSearchFactory getFactory() {
      return  CodeLegalStatusFactory.getInstance();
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
  public boolean needMoreFilters() {
    return true;
  }

  @Override
  public Query addFiltersToQuery(BoolQuery.Builder originQuery, List<FiltreDTO> filters) {
    return CodeLegalStatusFactory.completeQueryWithFilters(originQuery, filters);
  }

  @Override
  public Query aucunDesMotsChampsArticleQueryBuilder(Map<String, Float> fields, CritereDTO critere,
      Operator orOperator, TypeRecherche typeRecherche, String dateField, TargetType typeChamp) {
    return DefaultCritereBuilder.checkWildCardsAndGeneratesimpleQueryStringWithNoFlagOrAllWordsQuery(fields,
        critere, orOperator, typeRecherche, dateField, typeChamp);
  }

  @Override
  public Query tousLesMotsDansUnChampChampArticleQueryBuilder(Map<String, Float> fields, CritereDTO critere,
      Operator allWordsQueryOperator, String dateField, TargetType typeChamp) {
    return DefaultCritereBuilder.checkWildCardsAndGenerateQueryStringOrAllWordsQuery(critere, fields, dateField,
        allWordsQueryOperator, typeChamp);
  }
}
