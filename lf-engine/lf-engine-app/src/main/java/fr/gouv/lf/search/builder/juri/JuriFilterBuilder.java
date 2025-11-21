package fr.gouv.lf.search.builder.juri;

import co.elastic.clients.elasticsearch._types.query_dsl.*;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.DecisionAttaquee;
import fr.gouv.lf.commons.core.enums.Formation;
import fr.gouv.lf.commons.core.enums.facet.JuriFacet;
import fr.gouv.lf.commons.core.enums.juri.NiveauJuridiction;
import fr.gouv.lf.commons.core.enums.juri.Provenance;
import fr.gouv.lf.search.builder.defaut.DefaultFilterBuilder;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.exception.EngineSearchException;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.NestedConfiguration;
import fr.gouv.lf.search.fond.ResultConfiguration;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import org.apache.commons.lang3.EnumUtils;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class JuriFilterBuilder extends DefaultFilterBuilder {

  public JuriFilterBuilder(FondConfiguration fondConfiguration) {
    super(fondConfiguration);
  }

  @Override
  public Query buildESFilterRequest() {

    JuriFacet facette = (JuriFacet) convertFiltreToFacet();
    if (!"DATE_VERSION".equals(filtreDTO.getFacette()) && !"FOND".equals(filtreDTO.getFacette())
      && facette != null) {
      switch (facette) {
        case NIVEAU_JURIDICTION:
          return computeNiveauJuridiction(filtreDTO.getValeurs());
        case DATE_DECISION:
        case DATE_DECISION_ATTAQUEE:
          return QueryBuilderUtils.buildDatePeriodCriteria(filtreDTO.getDates(), facette.getField());
        case CASSATION_TYPE_PUBLICATION_BULLETIN:
        case CASSATION_ANNEE_PUBLICATION_BULLETIN:
        case CASSATION_NUMERO_PUBLICATION_BULLETIN:
        case CASSATION_NATURE_DECISION:
        case CASSATION_FORMATION:
          if (filtreDTO.getValeurs().contains(Formation.CHAMBRE_CIVILE_TOUS.name())) {
            filtreDTO.getValeurs().add(Formation.CHAMBRE_CIVILE.name());
            filtreDTO.getValeurs().add(Formation.CHAMBRE_CIVILE_1.name());
            filtreDTO.getValeurs().add(Formation.CHAMBRE_CIVILE_2.name());
            filtreDTO.getValeurs().add(Formation.CHAMBRE_CIVILE_3.name());
            filtreDTO.getValeurs().add(Formation.CHAMBRE_COMMERCIALE.name());
            filtreDTO.getValeurs().add(Formation.CHAMBRE_SOCIALE.name());
          }
        case APPEL_SIEGE_APPEL:
        case PREMIER_DEGRE_TYPE_JURIDICTION:
        case ANNEE_BULLETIN:
        case NUM_BULLETIN:
        case JURIDICTION_JUDICIAIRE:

          return QueryBuilderUtils.buildTermsCriteria(filtreDTO.getValeurs(), facette.getField());
        case CASSATION_DECISION_ATTAQUEE:
          String[] values = new String[filtreDTO.getValeurs().size()];
          for (int i = 0; i < filtreDTO.getValeurs().size(); i++) {
            values[i] = DecisionAttaquee.valueOf(filtreDTO.getValeurs().get(i)).getValue();
          }
          return QueryBuilderUtils.buildShouldMatchesAllWordsQuery(values, facette.getField());
        case LIEU_DECISION:
        case PREMIER_DEGRE_SIEGE:
          return QueryBuilderUtils.buildSimpleQueryStringQueryWithNoFlag(
            facette.getField(), filtreDTO.getValeurs(), Operator.And);
        case NUM_AFFAIRE:
          return QueryBuilderUtils.queryForNumAffaire(this.filtreDTO).build()._toQuery();
        case ECLI:
          List<String> convertedList = filtreDTO.getValeurs().stream()
            .map(s -> s.replace(':', '?')).collect(Collectors.toList());
          return QueryBuilderUtils.buildWildcardCriteria(convertedList, facette.getField());
        case PDC_SEARCH_IN_ARBRO:
          return computeSommaireResume(filtreDTO.getValeurs());
        case PDC_SEARCH_IN_ARBRO_BY_ID:
          return computeSommaireResumeId(filtreDTO.getValeurs());
        case PDC_CHECKBOX_RESTREINDRE_ARRET:
          return computeSommaireResumeExists();
        default:
          break;
      }
    }
    return MatchAllQuery.of(ma -> ma)._toQuery();
  }

  private Query computeNiveauJuridiction(List<String> values) {
    Set<String> provenances = new HashSet<>();
    BoolQuery.Builder filterQueryBuilder = new BoolQuery.Builder();
    for (String value : values) {
      if (!EnumUtils.isValidEnum(NiveauJuridiction.class, value)) {
        throw EngineSearchException.createExceptionForFacetNotExists(value, "juri");
      }
      NiveauJuridiction niveauJuridiction = NiveauJuridiction.valueOf(value);
      switch (niveauJuridiction) {
        case COUR_CASSATION:
          provenances.add(Provenance.CASS.toString());
          provenances.add(Provenance.CASC.toString());
          provenances.add(Provenance.CASR.toString());
          break;
        case COUR_APPEL:
          provenances.add(Provenance.CAPP.toString());
          if (filterQueryBuilder.hasClauses()) {
            filterQueryBuilder = new BoolQuery.Builder();
          } else {
            filterQueryBuilder.must(QueryBuilderUtils
              .buildTermsCriteria(List.of("Cour d'appel"), "natureJuridiction"));
          }
          break;
        case JURIDICTION_PREMIER_DEGRE:
          provenances.add(Provenance.CAPP.toString());
          if (filterQueryBuilder.hasClauses()) {
            filterQueryBuilder = new BoolQuery.Builder();
          } else {
            filterQueryBuilder.mustNot(QueryBuilderUtils
              .buildTermsCriteria(List.of("Cour d'appel"), "natureJuridiction"));
          }
          break;
      }
    }
    filterQueryBuilder.must(QueryBuilderUtils.buildTermsCriteria(provenances, "provenance"));
    return filterQueryBuilder.build()._toQuery();
  }

  private Query computeSommaireResume(List<String> values) {
    String value = values.getFirst();
    BoolQuery.Builder filterQueryBuilder = new BoolQuery.Builder();
    BoolQuery.Builder query;
    query = new BoolQuery.Builder().minimumShouldMatch("1");
    query.should(MatchPhraseQuery.of(mpq -> mpq
      .field(EsField.SOMMAIRE_RESUME_PRINCIPAL_SEARCH.getEsFieldName()).query(value))._toQuery());
    query.should(MatchPhraseQuery.of(mpq -> mpq
      .field(EsField.SOMMAIRE_RESUME_PRINCIPAL_SEARCH.getEsFieldName()).query(value+"<br/>"))._toQuery());
    query.should(MatchPhraseQuery.of(mpq -> mpq
      .field(EsField.SOMMAIRE_AUTRE_RESUME_SEARCH.getEsFieldName()).query(value))._toQuery());
    query.should(MatchPhraseQuery.of(mpq -> mpq
      .field(EsField.SOMMAIRE_AUTRE_RESUME_SEARCH.getEsFieldName()).query(value+"<br/>"))._toQuery());
    filterQueryBuilder.must(query.build()._toQuery());
    return filterQueryBuilder.build()._toQuery();
  }

  private Query computeSommaireResumeId(List<String> values) {
    String value = values.getFirst();
    BoolQuery.Builder filterQueryBuilder = new BoolQuery.Builder();
    BoolQuery.Builder query = null;
    query = new BoolQuery.Builder().minimumShouldMatch("1");
    query.should(PrefixQuery.of(pq -> pq.field(EsField.TITRAGES_KEY_ID.getEsFieldName()).value(value))._toQuery());
    filterQueryBuilder.must(query.build()._toQuery());
    return filterQueryBuilder.build()._toQuery();
  }

  private Query computeSommaireResumeExists() {
    BoolQuery.Builder filterQueryBuilder = new BoolQuery.Builder();
    BoolQuery.Builder query;
    query = new BoolQuery.Builder().minimumShouldMatch("1");
    query.should(ExistsQuery.of(eq -> eq.field(EsField.SOMMAIRE_RESUME_PRINCIPAL_SEARCH.getEsFieldName()))._toQuery());
    query.should(ExistsQuery.of(eq -> eq.field(EsField.SOMMAIRE_AUTRE_RESUME_SEARCH.getEsFieldName()))._toQuery());
    filterQueryBuilder.must(query.build()._toQuery());
    return filterQueryBuilder.build()._toQuery();
  }

  private void assertBuilderComplete() {
    if (filtreDTO == null) {
      throw EngineSearchException.createExceptionForInvalidBuilder(this.getClass().getName(), "filtreDTO");
    }
  }

  @Override
  public EnumFacet convertFiltreToFacet() {

    assertBuilderComplete();
    if ("DATE_VERSION".equals(filtreDTO.getFacette()) || "FOND".equals(filtreDTO.getFacette())) {
      return null;
    } else if (!EnumUtils.isValidEnum(JuriFacet.class, filtreDTO.getFacette())) {
      throw EngineSearchException.createExceptionForFacetNotExists(filtreDTO.getFacette(), "juri");
    }
    return JuriFacet.valueOf(filtreDTO.getFacette());
  }

  @Override
  public Query buildESFilterRequest(ResultConfiguration config) {
    // Pas de nested donc pas de requête secondaire
    return null;
  }

  @Override
  public Query buildESNestedFilterRequest(NestedConfiguration config) {
    // Pas de nested
    return null;
  }

}
