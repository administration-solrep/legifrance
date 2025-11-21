
package fr.gouv.lf.search.fond.juri;

import co.elastic.clients.elasticsearch._types.FieldSort;
import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.aggregations.FiltersAggregation;
import co.elastic.clients.elasticsearch._types.query_dsl.FunctionScore;
import co.elastic.clients.elasticsearch._types.query_dsl.MatchQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.DecisionAttaquee;
import fr.gouv.lf.commons.core.enums.Fond;
import fr.gouv.lf.commons.core.enums.facet.JuriFacet;
import fr.gouv.lf.commons.core.search.dto.CritereDTO;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.search.enums.TypeRecherche;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.enums.sort.JurisprudenceSort;
import fr.gouv.lf.engine.factory.search.AbstractSearchFactory;
import fr.gouv.lf.engine.factory.search.tab.JuriSearchFactory;
import fr.gouv.lf.search.annotation.IsFondConfiguration;
import fr.gouv.lf.search.builder.*;
import fr.gouv.lf.search.builder.defaut.DefaultChampBuilder;
import fr.gouv.lf.search.builder.defaut.DefaultCritereBuilder;
import fr.gouv.lf.search.builder.juri.JuriFilterBuilder;
import fr.gouv.lf.search.builder.juri.JuriRequestAndQueryBuilder;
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
  codesDuFondDansFacetteAllFacet = { Fond.JURI })
public class JuriConfiguration implements FondConfiguration {

  private static final ImmutableSet<String> INDICES = ImmutableSet
    .of(EsIndexEnum.DATA_NEXT_JURI.name().toLowerCase());
  private static final ImmutableSet<String> ALIASES = ImmutableSet
    .of(EsIndexEnum.DATA_NEXT_JURI.getName());

  private static final ImmutableSet<String> NATURES = ImmutableSet.of();
  private static final ImmutableSet<String> ORIGINES = ImmutableSet.of("JURI");

  private static final ImmutableSet<String> STORED_FIELDS = ImmutableSet.of(
    EsField.TITRE_SEARCH.getEsFieldName(), EsField.TEXTE_SEARCH.getEsFieldName(),
    EsField.NUM_SEARCH.getEsFieldName(), EsField.SOMMAIRE_RESUME_PRINCIPAL_SEARCH.getEsFieldName(), EsField.SOMMAIRE_AUTRE_RESUME_SEARCH.getEsFieldName());

  private static final ImmutableSet<String> DOC_VALUE_FIELDS = ImmutableSet.of(
    EsField.ID.getEsFieldName(), EsField.CID.getEsFieldName(), EsField.ETAT.getEsFieldName(),
    EsField.ORIGINE.getEsFieldName(), EsField.NATURE.getEsFieldName(), EsField.TITRE_LONG.getEsFieldName(),
    EsField.ORIGINE_PUBLI.getEsFieldName(), EsField.DATE_DEBUT.getEsFieldName(),
    EsField.DATE_FIN.getEsFieldName(), EsField.DATE_PUBLI.getEsFieldName());

  // @formatter:off
  private static final ImmutableSet<HighlightFieldConfiguration> HIGHLIGHT_FIELDS = ImmutableSet
    .<HighlightFieldConfiguration>builder()
    .add(HighlightFieldConfiguration
      .creerInstancePourChampTexteParDefaut(EsField.TEXTE_SEARCH))
    .add(HighlightFieldConfiguration
      .creerInstancePourChampTitreParDefaut(EsField.TITRE_LONG_SEARCH))
    .addAll(HighlightFieldConfiguration.standardHighlight(
      EsField.NUMERO_AFFAIRE_SEARCH,
      EsField.NUMERO_AFFAIRE,
      EsField.SOMMAIRE_RESUME_PRINCIPAL_SEARCH,
      EsField.SOMMAIRE_ABSTRATS_SEARCH,
      EsField.SOMMAIRE_AUTRE_RESUME_SEARCH,
      EsField.PRECEDENT_JURISPRUDENTIEL_SEARCH,
      EsField.PRESIDENT_SEARCH,
      EsField.AVOCATS_SEARCH,
      EsField.AVOCAT_GL_SEARCH,
      EsField.RAPPORTEUR_SEARCH,
      EsField.TEXTE_APPLIQUE_SEARCH,
      EsField.ECLI_SEARCH))
    .build();
  // @formatter:on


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
      EsField.NUM_SEARCH,
      EsField.NUMERO_AFFAIRE_SEARCH,
      EsField.RAPPORTEUR_SEARCH_WITH_STOP_WORDS,
      EsField.RAPPORTEUR_PUBLIC_SEARCH_WITH_STOP_WORDS,
      EsField.SOMMAIRE_ABSTRATS_SEARCH_WITH_STOP_WORDS,
      EsField.SOMMAIRE_RESUME_PRINCIPAL_SEARCH_WITH_STOP_WORDS,
      EsField.SOMMAIRE_AUTRE_RESUME_SEARCH_WITH_STOP_WORDS,
      EsField.ECLI_SEARCH,
      EsField.CITATIONJP_HTML_SEARCH_HTML_WITH_STOP_WORDS,
      EsField.TITREJO_SEARCH_WITH_STOP_WORDS,
      EsField.PRESIDENT_SEARCH_WITH_STOP_WORDS,
      EsField.AVOCAT_GL_SEARCH_WITH_STOP_WORDS,
      EsField.AVOCATS_SEARCH_WITH_STOP_WORDS,
      EsField.DECISIONATTAQUEE_FORMATION_SEARCH_WITH_STOP_WORDS,
      EsField.SOLUTION,
      EsField.NOR_SEARCH,
      EsField.DEMANDEUR,
      EsField.NATURE,
      EsField.TEXTE_APPLIQUE_SEARCH_WITH_STOP_WORDS))
    .build();


  static ImmutableMap<String, Query> filters = new ImmutableMap.Builder<String, Query>()
    .put(DecisionAttaquee.COMMISSION_INDEMNISATION_VICTIMES_INFRACTIONS.name(), buildFilterQuery(EsField.DECISIONATTAQUEE_FORMATION_SEARCH.getEsFieldName(), DecisionAttaquee.COMMISSION_INDEMNISATION_VICTIMES_INFRACTIONS.getValue()))
    .put(DecisionAttaquee.CONSEIL_PRUDHOMME.name(), buildFilterQuery(EsField.DECISIONATTAQUEE_FORMATION_SEARCH.getEsFieldName(), DecisionAttaquee.CONSEIL_PRUDHOMME.getValue()))
    .put(DecisionAttaquee.COUR_APPEL.name(), buildFilterQuery(EsField.DECISIONATTAQUEE_FORMATION_SEARCH.getEsFieldName(), DecisionAttaquee.COUR_APPEL.getValue()))
    .put(DecisionAttaquee.COUR_ASSISES.name(), buildFilterQuery(EsField.DECISIONATTAQUEE_FORMATION_SEARCH.getEsFieldName(), DecisionAttaquee.COUR_ASSISES.getValue()))
    .put(DecisionAttaquee.COUR_CASSATION.name(), buildFilterQuery(EsField.DECISIONATTAQUEE_FORMATION_SEARCH.getEsFieldName(), DecisionAttaquee.COUR_CASSATION.getValue()))
    .put(DecisionAttaquee.COUR_JUSTICE_REPUBLIQUE.name(), buildFilterQuery(EsField.DECISIONATTAQUEE_FORMATION_SEARCH.getEsFieldName(), DecisionAttaquee.COUR_JUSTICE_REPUBLIQUE.getValue()))
    .put(DecisionAttaquee.COUR_NATIONAL_INCAPACITE_TARIFICATION.name(), buildFilterQuery(EsField.DECISIONATTAQUEE_FORMATION_SEARCH.getEsFieldName(), DecisionAttaquee.COUR_NATIONAL_INCAPACITE_TARIFICATION.getValue()))
    .put(DecisionAttaquee.TRIBUNAL_AFFAIRES_SECURITE_SOCIALE.name(), buildFilterQuery(EsField.DECISIONATTAQUEE_FORMATION_SEARCH.getEsFieldName(), DecisionAttaquee.TRIBUNAL_AFFAIRES_SECURITE_SOCIALE.getValue()))
    .put(DecisionAttaquee.TRIBUNAL_COMMERCE.name(), buildFilterQuery(EsField.DECISIONATTAQUEE_FORMATION_SEARCH.getEsFieldName(), DecisionAttaquee.TRIBUNAL_COMMERCE.getValue()))
    .put(DecisionAttaquee.TRIBUNAL_CONTENTIEUX_INCAPACITE.name(), buildFilterQuery(EsField.DECISIONATTAQUEE_FORMATION_SEARCH.getEsFieldName(), DecisionAttaquee.TRIBUNAL_CONTENTIEUX_INCAPACITE.getValue()))
    .put(DecisionAttaquee.TRIBUNAL_CORRECTIONNEL.name(), buildFilterQuery(EsField.DECISIONATTAQUEE_FORMATION_SEARCH.getEsFieldName(), DecisionAttaquee.TRIBUNAL_CORRECTIONNEL.getValue()))
    .put(DecisionAttaquee.TRIBUNAL_FORCES_ARMEES.name(), buildFilterQuery(EsField.DECISIONATTAQUEE_FORMATION_SEARCH.getEsFieldName(), DecisionAttaquee.TRIBUNAL_FORCES_ARMEES.getValue()))
    .put(DecisionAttaquee.TRIBUNAL_GRANDE_INSTANCE.name(), buildFilterQuery(EsField.DECISIONATTAQUEE_FORMATION_SEARCH.getEsFieldName(), DecisionAttaquee.TRIBUNAL_GRANDE_INSTANCE.getValue()))
    .put(DecisionAttaquee.TRIBUNAL_INSTANCE.name(), buildFilterQuery(EsField.DECISIONATTAQUEE_FORMATION_SEARCH.getEsFieldName(), DecisionAttaquee.TRIBUNAL_INSTANCE.getValue()))
    .put(DecisionAttaquee.TRIBUNAL_MARITIME_COMMERCIAL.name(), buildFilterQuery(EsField.DECISIONATTAQUEE_FORMATION_SEARCH.getEsFieldName(), DecisionAttaquee.TRIBUNAL_MARITIME_COMMERCIAL.getValue()))
    .put(DecisionAttaquee.TRIBUNAL_PARITAIRE_BAUX_RURAUX.name(), buildFilterQuery(EsField.DECISIONATTAQUEE_FORMATION_SEARCH.getEsFieldName(), DecisionAttaquee.TRIBUNAL_PARITAIRE_BAUX_RURAUX.getValue()))
    .put(DecisionAttaquee.TRIBUNAL_POLICE.name(), buildFilterQuery(EsField.DECISIONATTAQUEE_FORMATION_SEARCH.getEsFieldName(), DecisionAttaquee.TRIBUNAL_POLICE.getValue()))
    .put(DecisionAttaquee.TRIBUNAL_PREMIERE_INSTANCE.name(), buildFilterQuery(EsField.DECISIONATTAQUEE_FORMATION_SEARCH.getEsFieldName(), DecisionAttaquee.TRIBUNAL_PREMIERE_INSTANCE.getValue()))
    .put(DecisionAttaquee.TRIBUNAL_SUPERIEURS_APPEL.name(), buildFilterQuery(EsField.DECISIONATTAQUEE_FORMATION_SEARCH.getEsFieldName(), DecisionAttaquee.TRIBUNAL_SUPERIEURS_APPEL.getValue()))
    .build();

  private static final ImmutableMap<String, Aggregation> AGGREGATIONS = ImmutableMap.of(
    "provenance",
    Aggregation.of(a -> a.terms(ta -> ta.field(EsField.PROVENANCE.getEsFieldName()).size(4))
      .aggregations("natureJuridiction", nj -> nj.terms(sta -> sta.field(EsField.NATURE_JURIDICTION.getEsFieldName()).size(500))
        .aggregations("typePublicationBulletin", tp -> tp.terms(sta -> sta.field(EsField.TYPE_PUBLICATION_BULLETIN.getEsFieldName()).size(2)))
        .aggregations("natureDecision", nd -> nd.terms(sta -> sta.field(EsField.NATURE.getEsFieldName()).size(4)))
        .aggregations("formation", f -> f.terms(sta -> sta.field(EsField.FORMATION.getEsFieldName()).size(50)))
        .aggregations("siegeAppel", sa -> sa.terms(sta -> sta.field(EsField.SIEGE_APPEL.getEsFieldName()).size(50)))
      )
    ),
    JuriFacet.JURIDICTION_JUDICIAIRE.getName(),
    Aggregation.of(a -> a.terms(ta -> ta.field(EsField.JURIDICTION_JUDICIAIRE.getEsFieldName()).size(4))),
    JuriFacet.CASSATION_DECISION_ATTAQUEE.getName(),
    FiltersAggregation.of(fa -> fa.filters(a -> a.keyed(filters)))._toAggregation()
  );

  private static Query buildFilterQuery(String field, String value) {
    return MatchQuery.of(mq -> mq.field(field).query(value).operator(Operator.And))._toQuery();
  }

  private static final ImmutableSet<NestedConfiguration> NESTED_CONFIGURATIONS = ImmutableSet.of();

  private static final ImmutableSet<EnumFacet> FACETTES = ImmutableSet.of(
    JuriFacet.APPEL_SIEGE_APPEL, JuriFacet.CASSATION_NATURE_DECISION,
    JuriFacet.CASSATION_FORMATION, JuriFacet.CASSATION_TYPE_PUBLICATION_BULLETIN,
    JuriFacet.CASSATION_DECISION_ATTAQUEE, JuriFacet.PREMIER_DEGRE_TYPE_JURIDICTION,
    JuriFacet.PDC_CHECKBOX_RESTREINDRE_ARRET, JuriFacet.JURIDICTION_JUDICIAIRE);

  private static final String LAST_MISSING_SORT_VALUE = "_last";
  private static final String DATE_TEXTE_COMPUTED_FIELD = EsField.DATE_TEXTE_COMPUTED.getEsFieldName();
  private static final String SORT_ID = EsField.ID.getEsFieldName();
  private static final String SORT_SCORE = EsField._SCORE.getEsFieldName();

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
    return new JuriRequestAndQueryBuilder(this);
  }

  @Override
  public FondFields getFondFields() {
    return new JuriFields();
  }

  @Override
  public FilterBuilder getFilterBuilder() {
    return new JuriFilterBuilder(this);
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
    // No Boost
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
    // Pas de nested donc pas de requêtes secondaires
    return null;
  }

  @Override
  public Optional<FilteredAggregationBuilder> getFilteredAggregationBuilder() {
    // Pas de nested donc pas de filtre particulier sur les aggrégations
    return Optional.empty();
  }

  @Override
  public AbstractSearchFactory getFactory() {
    return JuriSearchFactory.getInstance();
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
