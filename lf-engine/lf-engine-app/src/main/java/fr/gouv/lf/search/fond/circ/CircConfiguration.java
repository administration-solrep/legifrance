
package fr.gouv.lf.search.fond.circ;

import co.elastic.clients.elasticsearch._types.FieldSort;
import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.query_dsl.FunctionScore;
import co.elastic.clients.elasticsearch.core.search.HighlighterOrder;
import co.elastic.clients.elasticsearch.core.search.HighlighterType;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.Fond;
import fr.gouv.lf.commons.core.enums.facet.CircFacet;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.enums.sort.CircSort;
import fr.gouv.lf.engine.factory.search.AbstractSearchFactory;
import fr.gouv.lf.engine.factory.search.tab.CircSearchFactory;
import fr.gouv.lf.search.annotation.IsFondConfiguration;
import fr.gouv.lf.search.builder.*;
import fr.gouv.lf.search.builder.circ.CircFilterBuilder;
import fr.gouv.lf.search.builder.defaut.DefaultChampBuilder;
import fr.gouv.lf.search.builder.defaut.DefaultCritereBuilder;
import fr.gouv.lf.search.builder.defaut.DefaultRequestAndQueryBuilder;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.fond.*;
import fr.gouv.lf.search.util.SortUtil;
import org.apache.commons.lang3.EnumUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static fr.gouv.lf.search.util.QueryBuilderUtils.createExponentialDecayFunction;

@IsFondConfiguration(
  excludeInAllFondRequest = false,
  codesDuFondDansFacetteAllFacet = { Fond.CIRC })
public class CircConfiguration implements FondConfiguration {
  private static final String DATE_SIGNATURE_FIELD = EsField.DATE_SIGNATURE
    .getEsFieldName();

  private static final ImmutableSet<String> INDICES = ImmutableSet
    .of(EsIndexEnum.DATA_NEXT_CIRCULAIRE.name().toLowerCase());
  private static final ImmutableSet<String> ALIASES = ImmutableSet
    .of(EsIndexEnum.DATA_NEXT_CIRCULAIRE.getName());

  private static final ImmutableSet<String> NATURES = ImmutableSet.of();
  private static final ImmutableSet<String> ORIGINES = ImmutableSet.of();

  private static final ImmutableSet<String> STORED_FIELDS = ImmutableSet.of(
    EsField.TITRE_SEARCH.getEsFieldName(), EsField.ATTACHMENT_CONTENT_SEARCH.getEsFieldName());

  private static final ImmutableSet<String> DOC_VALUE_FIELDS = ImmutableSet.of(
    EsField.ID.getEsFieldName(), EsField.TITRE.getEsFieldName(),
    EsField.NOR.getEsFieldName(), EsField.DOMAINES.getEsFieldName(),
    EsField.SIZE_TO_DISPLAY.getEsFieldName(), DATE_SIGNATURE_FIELD,
    EsField.DATE_EXPORT.getEsFieldName(),
    EsField.ATTACHMENT_NAME.getEsFieldName(),
    EsField.MOTS_CLES.getEsFieldName(),
    EsField.DATE_DEPOT.getEsFieldName());

  // @formatter:off
  private static final ImmutableSet<HighlightFieldConfiguration> HIGHLIGHT_FIELDS = ImmutableSet
    .<HighlightFieldConfiguration>builder()
    .addAll(HighlightFieldConfiguration
      .standardHighlightWithCustomConfigAndType(HighlightFieldConfiguration.NOMBRE_FRAGMENTS_TEXTE_DEFAUT, 0,
        HighlighterType.Unified, HighlighterOrder.Score, EsField.ATTACHMENT_CONTENT_SEARCH))
    .addAll(HighlightFieldConfiguration
      .standardHighlightWithCustomConfigAndType(HighlightFieldConfiguration.NOMBRE_FRAGMENTS_TITRE_DEFAUT, 0,
        HighlighterType.Unified, HighlighterOrder.Score, EsField.TITRE_SEARCH))
    .addAll(HighlightFieldConfiguration.standardHighlightWithCustomConfigAndType(HighlightFieldConfiguration.NOMBRE_FRAGMENTS_STANDARD, 0,
      HighlighterType.Unified,
      HighlighterOrder.Score,
      EsField.NOR_SEARCH,
      EsField.NOR,
      EsField.RESUME_SEARCH,
      EsField.CATEGORIES_SEARCH,
      EsField.AUTEUR_SEARCH,
      EsField.DOMAINES_SEARCH,
      EsField.MOTS_CLES_SEARCH,
      EsField.AUTRES_MOTS_CLES_SEARCH,
      EsField.MINISTERE_DEPOSANT_SEARCH,
      EsField.UTILISATEUR_MINISTERE_DEPOSANT_SEARCH,
      EsField.DESTINATAIRES_SEARCH,
      EsField.SIGNATAIRE_SEARCH,
      EsField.NUMERO_INTERNE_SEARCH,
      EsField.TEXTE_REF_SEARCH,
      EsField.REF_PUBLI_SEARCH))
    .build();
  // @formatter:on


  private static final ImmutableMap<String, Aggregation> AGGREGATIONS = ImmutableMap.of(
    CircFacet.DOMAINE.getName(),
    Aggregation.of(a -> a.terms(ta -> ta.field(CircFacet.DOMAINE.getField()).size(100))),
    CircFacet.MIN_CONCERNE.getName(),
    Aggregation.of(a -> a.terms(ta -> ta.field(CircFacet.MIN_CONCERNE.getField()).size(500))),
    CircFacet.MIN_DEPOSANT.getName(),
    Aggregation.of(a -> a.terms(ta -> ta.field(CircFacet.MIN_DEPOSANT.getField()).size(500))),
    CircFacet.MOTS_CLEFS.getName(),
    Aggregation.of(a -> a.terms(ta -> ta.field(CircFacet.MOTS_CLEFS.getField()).size(500))),
    CircFacet.OPPOSABILITE.getName(),
    Aggregation.of(a -> a.terms(ta -> ta.field(CircFacet.OPPOSABILITE.getField()).size(500)))
  );

  private static final ImmutableSet<NestedConfiguration> NESTED_CONFIGURATIONS = ImmutableSet.of();


  /**
   * 	HIGHLIGHT_FIELDS_CONSULTATION used when we want to do highlight on consultation
   *
   *
   * */
  public static final ImmutableSet<HighlightFieldConfiguration> HIGHLIGHT_FIELDS_CONSULTATION = ImmutableSet
    .<HighlightFieldConfiguration>builder()
    .addAll(HighlightFieldConfiguration.standardHighlightWithCustomConfig(0, 0,
      EsField.TITRE_SEARCH_WITH_STOP_WORDS,
      EsField.NOR_SEARCH,
      EsField.RESUME_SEARCH_WITH_STOP_WORDS,
      EsField.NOTAHTML,
      EsField.UTILISATEUR_MINISTERE_DEPOSANT_SEARCH_WITH_STOP_WORDS,
      EsField.NUMERO_INTERNE_SEARCH,
      EsField.REF_PUBLI_SEARCH_WITH_STOP_WORDS,
      EsField.AUTEUR_SEARCH_WITH_STOP_WORDS,
      EsField.DESTINATAIRES_SEARCH_WITH_STOP_WORDS,
      EsField.SIGNATAIRE_SEARCH_WITH_STOP_WORDS,
      EsField.AUTRES_MOTS_CLES_SEARCH_WITH_STOP_WORDS,
      EsField.DOMAINES_SEARCH_WITH_STOP_WORDS,
      EsField.MINISTERE_DEPOSANT_SEARCH_WITH_STOP_WORDS,
      EsField.CATEGORIES_SEARCH_WITH_STOP_WORDS,
      EsField.MOTS_CLES_SEARCH_WITH_STOP_WORDS,
      EsField.TEXTE_REF_SEARCH_WITH_STOP_WORDS,
      EsField.REMPLACE_SEARCH_WITH_STOP_WORDS,
      EsField.TYPEGOUV,
      EsField.TYPESERVICE,
      EsField.NUMERO_CERFA))
    .build();


  private static final ImmutableSet<EnumFacet> FACETTES = ImmutableSet.of(CircFacet.DOMAINE,
    CircFacet.MIN_CONCERNE, CircFacet.MIN_DEPOSANT, CircFacet.MOTS_CLEFS,
    CircFacet.OPPOSABILITE);
  private static final String LAST_MISSING_SORT_VALUE = "_last";
  private static final String SORT_ID = EsField.ID.getEsFieldName();
  private static final String SORT_SCORE = EsField._SCORE.getEsFieldName();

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
  public RequestAndQueryBuilder getRequestAndQueryBuilder() {
    return new DefaultRequestAndQueryBuilder(this);
  }

  @Override
  public FondFields getFondFields() {
    return new CircFields();
  }

  @Override
  public FilterBuilder getFilterBuilder() {
    return new CircFilterBuilder(this);
  }

  @Override
  public SortOptions[] buildSort(String sortName) {

    CircSort sort = null;
    if (EnumUtils.isValidEnum(CircSort.class, sortName)) {
      sort = CircSort.valueOf(sortName);
    }
    final FieldSort.Builder fieldSort;
    if (sort != null) {
      switch (sort) {
        case SIGNATURE_DATE_DESC:
          fieldSort = SortUtil.getInstance().getFieldSort(DATE_SIGNATURE_FIELD, SortOrder.Desc)
            .missing(LAST_MISSING_SORT_VALUE);
          break;
        case SIGNATURE_DATE_ASC:
          fieldSort = SortUtil.getInstance().getFieldSort(DATE_SIGNATURE_FIELD, SortOrder.Asc)
            .missing(LAST_MISSING_SORT_VALUE);
          break;
        case PUBLI_DATE_DESC:
          fieldSort = SortUtil.getInstance().getFieldSort(EsField.DATE_EXPORT.getEsFieldName(), SortOrder.Desc)
            .missing(LAST_MISSING_SORT_VALUE);
          break;
        case PUBLI_DATE_ASC:
          fieldSort = SortUtil.getInstance().getFieldSort(EsField.DATE_EXPORT.getEsFieldName(), SortOrder.Asc)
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
  public List<FunctionScore> getBoost(RechercheSpecifiqueDTO recherche) {
    List<FunctionScore> booster = new ArrayList<>();
    // Critères par défault pour pertinence
    // Boost sur les dates les plus récentes
    FunctionScore dateScore = FunctionScore.of(fs -> fs
      .exp(createExponentialDecayFunction(EsField.DATE_SIGNATURE.getEsFieldName(), LocalDateTime.now()).exp())
    );
    booster.add(dateScore);

    // Boost sur les nor
    FunctionScore norScore = FunctionScore.of(fs -> fs
      .filter(q -> q.bool(bq -> bq.must(mq -> mq.regexp(rq -> rq.field(EsField.NOR.getEsFieldName()).value("[A-Z]{4}[0-9]{7}[A-Z]")))))
      .weight(1.2d)
    );
    booster.add(norScore);

    return booster;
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
    return Optional.empty();
  }

  @Override
  public AbstractSearchFactory getFactory() {
    return CircSearchFactory.getInstance();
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
