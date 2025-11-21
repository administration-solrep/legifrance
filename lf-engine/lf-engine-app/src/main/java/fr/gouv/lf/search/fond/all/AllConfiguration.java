package fr.gouv.lf.search.fond.all;

import co.elastic.clients.elasticsearch._types.FieldSort;
import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.FunctionScore;
import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.facet.AllFacet;
import fr.gouv.lf.commons.core.search.dto.ChampDTO;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.search.enums.TypeRecherche;
import fr.gouv.lf.commons.impl.enums.sort.AllSort;
import fr.gouv.lf.engine.factory.search.AbstractSearchFactory;
import fr.gouv.lf.engine.factory.search.SearchAllFactory;
import fr.gouv.lf.search.annotation.IsFondConfiguration;
import fr.gouv.lf.search.builder.*;
import fr.gouv.lf.search.builder.all.AllRequestAndQueryBuilder;
import fr.gouv.lf.search.builder.defaut.DefaultFilterBuilder;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.fond.*;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import fr.gouv.lf.search.util.SortUtil;
import org.apache.commons.lang3.EnumUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Stream;

@IsFondConfiguration(excludeInAllFondRequest = true, codesDuFondDansFacetteAllFacet = {})
public class AllConfiguration implements FondConfiguration {

  private static final ImmutableSet<String> STORED_FIELDS = ImmutableSet.of(EsField.TEXTE_SEARCH.getEsFieldName(),
    EsField.TITRE_SEARCH.getEsFieldName(), EsField.ATTACHMENT_CONTENT_SEARCH.getEsFieldName(), EsField.NUM_SEARCH.getEsFieldName());

  private static final ImmutableSet<String> DOC_VALUE_FIELDS = ImmutableSet.of(EsField.ID.getEsFieldName(),
    EsField.CID.getEsFieldName(), EsField.ETAT.getEsFieldName(), EsField.ORIGINE.getEsFieldName(),
    EsField.NATURE.getEsFieldName(), EsField.TITRE.getEsFieldName(), EsField.TITRE_LONG.getEsFieldName(),
    EsField.TITRE_TEXTE.getEsFieldName(), EsField.ATTACHEMENT_URL.getEsFieldName(),
    EsField.ATTACHMENT_CONTENT_LENGTH.getEsFieldName(), EsField.THEMES_LIBELLE.getEsFieldName(),
    EsField.CONFORME_VERSION_INTEGRALE.getEsFieldName(), EsField.RAISON_SOCIALE.getEsFieldName(),
    EsField.NUMERO.getEsFieldName(), EsField.DATE_DEBUT.getEsFieldName(), EsField.DATE_FIN.getEsFieldName(),
    EsField.DATE_TEXTE.getEsFieldName(), EsField.DATE_DIFFUSION.getEsFieldName(), EsField.NOR.getEsFieldName(),
    EsField.DESCRIPTION_FUSION_HTML.getEsFieldName());

  // @formatter:off
  private static final ImmutableSet<HighlightFieldConfiguration> HIGHLIGHT_FIELDS = ImmutableSet
    .<HighlightFieldConfiguration>builder()
    .add(HighlightFieldConfiguration.creerInstancePourChampTexteParDefaut(EsField.TEXTE_SEARCH))
    .add(HighlightFieldConfiguration.creerInstancePourChampTexteParDefaut(EsField.ATTACHMENT_CONTENT_SEARCH))
    .add(HighlightFieldConfiguration.creerInstancePourChampTitreParDefaut(EsField.TITRE_LONG_SEARCH))
    .add(HighlightFieldConfiguration.creerInstancePourChampTitreParDefaut(EsField.TITRE_TEXTE_SEARCH))
    .add(HighlightFieldConfiguration.creerInstancePourChampTitreParDefaut(EsField.TITRE_SEARCH))
    .addAll(HighlightFieldConfiguration.standardHighlight(
      EsField.NUM_SEARCH,
      EsField.NUM,
      EsField.SOMMAIRE_RESUME_PRINCIPAL_SEARCH,
      EsField.SOMMAIRE_ABSTRATS_SEARCH,
      EsField.SOMMAIRE_AUTRE_RESUME_SEARCH,
      EsField.ECLI_SEARCH,
      EsField.ECLI,
      EsField.PRESIDENT_SEARCH,
      EsField.AVOCATS_SEARCH,
      EsField.RAPPORTEUR_SEARCH,
      EsField.RAPPORTEUR_PUBLIC_SEARCH,
      EsField.NUMERO_AFFAIRE_SEARCH,
      EsField.PRECEDENT_JURISPRUDENTIEL_SEARCH,
      EsField.TEXTE_APPLIQUE_SEARCH,
      EsField.NOR_SEARCH,
      EsField.NOR,
      EsField.NOTICE_SEARCH,
      EsField.VISAS_SEARCH,
      EsField.NOTA_SEARCH,
      EsField.MOTS_CLES_SEARCH,
      EsField.CONTENEURS_NUMERO_SEARCH,
      EsField.CODE_NAF_OU_APE,
      EsField.NUMERO_BO_SEARCH,
      EsField.NUMERO_BO,
      EsField.RESUME_SEARCH,
      EsField.CATEGORIES_SEARCH,
      EsField.AUTEUR_SEARCH,
      EsField.DOMAINES_SEARCH,
      EsField.AUTRES_MOTS_CLES_SEARCH,
      EsField.MINISTERE_DEPOSANT_SEARCH,
      EsField.DESTINATAIRES_SEARCH,
      EsField.SIGNATAIRE_SEARCH,
      EsField.NUMERO_INTERNE_SEARCH,
      EsField.TEXTE_REF_SEARCH,
      EsField.REF_PUBLI_SEARCH,
      EsField.RAISON_SOCIALE_SEARCH,
      EsField.CODE_APE_SEARCH,
      EsField.SIRET_SEARCH,
      EsField.NUMERO_SEARCH,
      EsField.THEMES_LIBELLE_SEARCH,
      EsField.NUMERO,
      EsField.ADRESSE_VILLE_SEARCH,
      EsField.CODE_POSTAL,
      EsField.TRAVAUX_SEARCH,
      EsField.LEGI_SIGNATAIRE_SEARCH,
      EsField.APPELLATIONS_SUGGEST))
    .build();
  // @formatter:on


  private static final ImmutableMap<String, Aggregation> AGGREGATIONS = ImmutableMap.of(
    AllFacet.FOND.getName(),
    new Aggregation.Builder()
      .terms(ta -> ta.field("origine"))
      .aggregations("facetteNature", a -> a.terms(sta -> sta.field("nature"))).build()
  );

  private static final ImmutableSet<EnumFacet> FACETTES = ImmutableSet.of(AllFacet.FOND);
  private static final String LAST_MISSING_SORT_VALUE = "_last";
  private static final String SORT_ID = EsField.ID.getEsFieldName();
  private static final String SORT_SCORE = EsField._SCORE.getEsFieldName();

  @Override
  public ImmutableSet<String> getNatures() {
    return ImmutableSet.of();
  }

  @Override
  public ImmutableSet<String> getOrigines() {
    return ImmutableSet.of();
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
  public ImmutableSet<String> getIndices() {
    return ImmutableSet.of();
  }

  @Override
  public ImmutableSet<String> getAliases() {
    return ImmutableSet.of();
  }

  @Override
  public AllRequestAndQueryBuilder getRequestAndQueryBuilder() {
    return new AllRequestAndQueryBuilder(this);
  }

  @Override
  public FondFields getFondFields() {
    return new AllFields();
  }

  @Override
  public FilterBuilder getFilterBuilder() {
    return new DefaultFilterBuilder(this);
  }

  @Override
  public SortOptions[] buildSort(String sortName) {
    AllSort sort = null;

    if (EnumUtils.isValidEnum(AllSort.class, sortName)) {
      sort = AllSort.valueOf(sortName);
    }
    final FieldSort.Builder fieldSort;

    if (sort != null) {
      switch (sort) {
        case PERTINENCE:
          fieldSort = SortUtil.getInstance().getFieldSort(SORT_SCORE, SortOrder.Desc);
          break;
        case ID_DESC:
          fieldSort = SortUtil.getInstance().getFieldSort(SORT_ID, SortOrder.Desc)
            .missing(LAST_MISSING_SORT_VALUE);
          break;
        case ID_ASC:
          fieldSort = SortUtil.getInstance().getFieldSort(SORT_ID, SortOrder.Asc)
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
    // return ImmutableSet.of(new NestedConfiguration(NestedField.ARTICLES,
    // ImmutableSet.of()));
    return ImmutableSet.of();
  }

  @Override
  public List<FunctionScore> getBoost(RechercheSpecifiqueDTO recherche) {
    return boosterService.buildBoostAll(recherche);
  }

  @Override
  public NestedFilterBuilder getNestedFilterBuilder() {
    return null;
  }

  @Override
  public ImmutableSet<String> getSearchIndices() {
    return null;
  }

  @Override
  public CritereBuilder getCritereBuilder() {
    return null;
  }

  @Override
  public ChampBuilder getChampBuilder() {
    return null;
  }

  @Override
  public ImmutableSet<ResultConfiguration> getResultsConfigurations() {
    return ImmutableSet.of();
  }

  @Override
  public Optional<FilteredAggregationBuilder> getFilteredAggregationBuilder() {
    return Optional.empty();
  }

  @Override
  public AbstractSearchFactory getFactory() {
    return SearchAllFactory.getInstance();
  }

  @Override
  public ImmutableSet<String> getEtats() {
    return ImmutableSet.of();
  }

  @Override
  public ImmutableSet<String> getExcludeFieldsFromChampsDTO(RechercheSpecifiqueDTO recherche) {
    return ImmutableSet.of();
  }

}
