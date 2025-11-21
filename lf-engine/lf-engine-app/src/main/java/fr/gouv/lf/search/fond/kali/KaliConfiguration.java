package fr.gouv.lf.search.fond.kali;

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
import fr.gouv.lf.commons.core.enums.facet.KaliFacet;
import fr.gouv.lf.commons.core.search.dto.CritereDTO;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.search.enums.TypeRecherche;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.enums.sort.KaliSort;
import fr.gouv.lf.engine.factory.search.AbstractSearchFactory;
import fr.gouv.lf.engine.factory.search.tab.KaliSearchFactory;
import fr.gouv.lf.search.annotation.IsFondConfiguration;
import fr.gouv.lf.search.builder.ChampBuilder;
import fr.gouv.lf.search.builder.CritereBuilder;
import fr.gouv.lf.search.builder.FilterBuilder;
import fr.gouv.lf.search.builder.FilteredAggregationBuilder;
import fr.gouv.lf.search.builder.NestedFilterBuilder;
import fr.gouv.lf.search.builder.RequestAndQueryBuilder;
import fr.gouv.lf.search.builder.defaut.DefaultChampBuilder;
import fr.gouv.lf.search.builder.defaut.DefaultCritereBuilder;
import fr.gouv.lf.search.builder.kali.KaliFilterBuilder;
import fr.gouv.lf.search.builder.kali.KaliFilteredAggregationBuilder;
import fr.gouv.lf.search.builder.kali.KaliRequestAndQueryBuilder;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.enums.NestedField;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.FondFields;
import fr.gouv.lf.search.fond.HighlightFieldConfiguration;
import fr.gouv.lf.search.fond.NestedConfiguration;
import fr.gouv.lf.search.fond.ResultConfiguration;
import fr.gouv.lf.search.util.SortUtil;

@IsFondConfiguration(excludeInAllFondRequest = true, codesDuFondDansFacetteAllFacet = {})
public class KaliConfiguration implements FondConfiguration {

  private static final ImmutableSet<String> INDICES = ImmutableSet
        .of(EsIndexEnum.DATA_NEXT_KALI_TEXT.name().toLowerCase());
  private static final ImmutableSet<String> ALIASES = ImmutableSet
        .of(EsIndexEnum.DATA_NEXT_KALI_TEXT.getName());

  private static final ImmutableSet<String> NATURES = ImmutableSet.of();

  private static final ImmutableSet<String> ORIGINES = ImmutableSet.of("KALI");

  private static final ImmutableSet<String> STORED_FIELDS = ImmutableSet
        .of(EsField.NUM_SEARCH.getEsFieldName());

  private static final ImmutableSet<String> DOC_VALUE_FIELDS = ImmutableSet.of(
        EsField.ID.getEsFieldName(), EsField.ETAT.getEsFieldName(), EsField.ORIGINE.getEsFieldName(),
        EsField.NATURE.getEsFieldName(), EsField.TITRE_LONG.getEsFieldName(), EsField.DATE_PUBLI.getEsFieldName(),
        EsField.NOR.getEsFieldName(), EsField.DESCRIPTION_FUSION_HTML.getEsFieldName());

  // @formatter:off
  private static final ImmutableSet<HighlightFieldConfiguration> HIGHLIGHT_FIELDS = ImmutableSet
        .<HighlightFieldConfiguration>builder()
        .add(HighlightFieldConfiguration
              .creerInstancePourChampTitreParDefaut(EsField.TITRE_LONG_SEARCH))
        .addAll(HighlightFieldConfiguration.standardHighlight(
              EsField.MOTS_CLES_SEARCH,
              EsField.CONTENEURS_NUMERO_SEARCH,
              EsField.CONTENEURS_NUMERO,
              EsField.CODE_NAF_OU_APE,
              EsField.NUMERO_BO_SEARCH,
              EsField.NOR_SEARCH,
              EsField.NOR))
        .build();
  // @formatter:on


  private static final ImmutableSet<NestedConfiguration> NESTED_CONFIGURATIONS = ImmutableSet
        .of(new NestedConfiguration(NestedField.ARTICLES));

  private static final ImmutableSet<ResultConfiguration> RESULTS_CONFIGURATIONS = ImmutableSet
        .of(ResultConfiguration.ARTICLES_KALI);

  private static final ImmutableSet<EnumFacet> FACETTES = ImmutableSet.of(KaliFacet.LEGAL_STATUS,
        KaliFacet.ARTICLE_LEGAL_STATUS, KaliFacet.ACTIVITE,KaliFacet.TEXTE_BASE);

  private static final String LAST_MISSING_SORT_VALUE = "_last";
  private static final String SORT_ID = EsField.ID.getEsFieldName();
  private static final String SORT_SCORE = EsField._SCORE.getEsFieldName();

  private static final String DATE_DERNIERE_MODIFICATION = EsField.DATE_DERNIERE_MODIF.getEsFieldName();

  private static final String DATE_TEXT = EsField.DATE_TEXTE_COMPUTED.getEsFieldName();

  /**
   * 	HIGHLIGHT_FIELDS_CONSULTATION used when we want to do highlight on consultation
   *
   *
   * */
  public static final ImmutableSet<HighlightFieldConfiguration> HIGHLIGHT_FIELDS_CONSULTATION = ImmutableSet
          .<HighlightFieldConfiguration>builder()
          .addAll(HighlightFieldConfiguration.standardHighlightWithCustomConfig(0, 0,
              EsField.TITRE_LONG_SEARCH_WITH_STOP_WORDS,
              EsField.NOR_SEARCH,
              EsField.SIGNATAIRES_KALI_FAITA_SEARCH_WITH_STOP_WORDS,
              EsField.SIGNATAIRES_KALI_PATRON_SEARCH_WITH_STOP_WORDS,
              EsField.SIGNATAIRES_KALI_SYNDIC_SEARCH_WITH_STOP_WORDS,
              EsField.SIGNATAIRES_KALI_ADHESION_SEARCH_WITH_STOP_WORDS,
              EsField.SIGNATAIRES_KALI_DENONCIATION_SEARCH_WITH_STOP_WORDS,
              EsField.SIGNATAIRES_KALI_SIGNEXT_SEARCH_WITH_STOP_WORDS,
              EsField.SIGNATAIRES_KALI_EXECUTION_SEARCH_WITH_STOP_WORDS,
              EsField.NOTAHTML_SEARCH,
              EsField.NUMERO_BO_SEARCH,
              EsField.MOTS_CLES_SEARCH_WITH_STOP_WORDS,
              EsField.CONDITIONDIFFERE_SEARCH_WITH_STOP_WORDS,
              EsField.CODE_NAF_OU_APE,
                  EsField.INFOS_RESTRUCTURATION_BRANCHE_HTML,
                  EsField.INFOS_COMPLEMENTAIRES_HTML,
                  EsField.ARTICLE_INFOS_RESTRUCTURATION_BRANCHE_HTML,
                  EsField.ARTICLE_SECTION_NOTA_HTML,
                  EsField.INFOS_RESTRUCTURATION_BRANCHE_HTML_SEARCH,
                  EsField.INFOS_COMPLEMENTAIRES_HTML_SEARCH))
          .build();


  /**
   * 	HIGHLIGHT_FIELDS_CONSULTATION used when we want to do highlight on consultation
   *
   *
   * */
  public static final ImmutableSet<HighlightFieldConfiguration> HIGHLIGHT_FIELDS_CONSULTATION_CONT = ImmutableSet
          .<HighlightFieldConfiguration>builder()
          .addAll(HighlightFieldConfiguration.standardHighlightWithCustomConfig(0, 0,
              EsField.TITRE_SEARCH_WITH_STOP_WORDS))
          .build();

  /**
   * 	HIGHLIGHT_NESTED_FIELDS_CONSULTATION used when we want to do highlight on nested fields for consultation
   *
   *
   * */
  public static final ImmutableSet<HighlightFieldConfiguration> HIGHLIGHT_NESTED_FIELDS_CONSULTATION = ImmutableSet
          .<HighlightFieldConfiguration>builder()
          .addAll(HighlightFieldConfiguration.standardHighlightWithCustomConfig(0, 0,
              EsField.ARTICLE_CONTENUHTML, EsField.ARTICLE_INFOS_RESTRUCTURATION_BRANCHE_HTML, EsField.ARTICLE_SECTION_NOTA_HTML, EsField.ARTICLE_SECTION_NOTA_HTML_A_AFFICHER))
          .build();

  /**
   * 	HIGHLIGHT_NESTED_FIELDS_CONSULTATION used when we want to do highlight on nested fields of type ArrayList for consultation
   * */
  public static final List<String> HIGHLIGHT_NESTED_FIELDS_LIST_CONSULTATION = List.of(EsField.ARTICLE_SECTION_NOTA_HTML_A_AFFICHER.getEsFieldName());

  @Override
  public ImmutableSet<String> getNatures() {
      return NATURES;
  }

  @Override
  public ImmutableSet<String> getOrigines() {
      return ORIGINES;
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
      return ImmutableMap.of(
    		  KaliFacet.ARTICLE_LEGAL_STATUS.getName(),
    		  new Aggregation.Builder()
    		  	.nested(na -> na.path(NestedField.ARTICLES.getValue()))
    		  	.aggregations(
    		  			KaliFacet.ARTICLE_LEGAL_STATUS.getName(),
    		  			a -> a.terms(ta -> ta.field(KaliFacet.ARTICLE_LEGAL_STATUS.getField())))
    		  	.build()
    		  );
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
      return new KaliRequestAndQueryBuilder(this);
  }

  @Override
  public FondFields getFondFields() {
      return new KaliFields();
  }

  @Override
  public FilterBuilder getFilterBuilder() {
      return new KaliFilterBuilder(this);
  }

  @Override
  public SortOptions[] buildSort(String sortName) {
      KaliSort sort = null;
      if (EnumUtils.isValidEnum(KaliSort.class, sortName)) {
        sort = KaliSort.valueOf(sortName);
      }
      final FieldSort.Builder fieldSort;

      if (sort != null) {
        switch (sort) {
        case MODIFICATION_DATE_DESC:
            fieldSort = SortUtil.getInstance()
                  .getFieldSort(DATE_DERNIERE_MODIFICATION, SortOrder.Desc, true)
                  .missing(LAST_MISSING_SORT_VALUE);
            break;
        case SIGNATURE_DATE_DESC:
            fieldSort = SortUtil.getInstance().getFieldSort(DATE_TEXT, SortOrder.Desc, true)
                  .missing(LAST_MISSING_SORT_VALUE);
            break;
        case SIGNATURE_DATE_ASC:
            fieldSort = SortUtil.getInstance().getFieldSort(DATE_TEXT, SortOrder.Asc, true)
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
  public List<FunctionScore> getBoost(RechercheSpecifiqueDTO recherche) {
      return new ArrayList<>();
  }

  @Override
  public NestedFilterBuilder getNestedFilterBuilder() {
      // NOP
      return null;
  }

  @Override
  public ImmutableSet<String> getSearchIndices() {
      return getAliases();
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
      return Optional.of(new KaliFilteredAggregationBuilder(this));
  }

  @Override
  public ImmutableSet<String> getIncludeFields() {
      return ImmutableSet.of(
              EsField.DESCRIPTION_FUSION.getEsFieldName()
      );
  }

  @Override
  public ImmutableSet<String> getExcludeFields() {
      return ImmutableSet.of();
  }

  @Override
  public AbstractSearchFactory getFactory() {
      return KaliSearchFactory.getInstance();
  }

  @Override
  public ImmutableSet<String> getEtats() {
    return ImmutableSet.of();
  }

  @Override
  public ImmutableSet<String> getExcludeFieldsFromChampsDTO(RechercheSpecifiqueDTO recherche){
  return ImmutableSet.of();
  }

  //méthode qui, malgré son intutilé, va réaliser la requête dans les champs article avec critère 'un de ces mots'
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
