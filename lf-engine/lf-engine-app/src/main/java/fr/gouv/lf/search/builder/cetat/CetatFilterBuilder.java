package fr.gouv.lf.search.builder.cetat;

import co.elastic.clients.elasticsearch._types.query_dsl.*;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.Juridictions;
import fr.gouv.lf.commons.core.enums.PublicationRecueil;
import fr.gouv.lf.commons.core.enums.facet.CetatFacet;
import fr.gouv.lf.commons.core.exceptions.BusinessException;
import fr.gouv.lf.search.builder.defaut.DefaultFilterBuilder;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.exception.EngineSearchException;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.NestedConfiguration;
import fr.gouv.lf.search.fond.ResultConfiguration;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.NotImplementedException;

import java.util.List;
import java.util.Map.Entry;

public class CetatFilterBuilder extends DefaultFilterBuilder {

  private static final String PUBLICATION_VALEUR_NON_PUBLIE = "C";

  public CetatFilterBuilder(FondConfiguration fondConfiguration) {
    super(fondConfiguration);
  }

  @Override
  public Query buildESFilterRequest() {
    CetatFacet facette = (CetatFacet) convertFiltreToFacet();
    if (facette != null) {
      switch (facette) {
        case DATE_DECISION:
        case DATE_VERSEMENT:
          return QueryBuilderUtils.buildDatePeriodCriteria(filtreDTO.getDates(), facette.getField());
        case JURIDICTION_NATURE:
          return buildJuriNatFacQuery(facette);
        case PUBLICATION_RECUEIL:
          return buildPublRecFacQueri(facette);
        case PDC_SEARCH_IN_ARBRO:
          return computeSommaireResume(filtreDTO.getValeurs());
        case PDC_SEARCH_IN_ARBRO_BY_ID:
          return computeSommaireResumeId(filtreDTO.getValeurs());
        case PDC_CHECKBOX_RESTREINDRE_ARRET:
          if(CollectionUtils.isNotEmpty(filtreDTO.getValeurs()))
            return computeSommaireResumeExists();
          break;
        case ECLI:
          return QueryBuilderUtils.buildWildcardCriteria(filtreDTO.getValeurs(),
            EsField.ECLI.getEsFieldName());
        case NUMERO_DECISION:
          return QueryBuilderUtils.buildWildcardCriteria(filtreDTO.getValeurs(),
            EsField.NUM.getEsFieldName());
        default:
          break;
      }
    }
    return MatchAllQuery.of(ma -> ma)._toQuery();
  }

  private Query buildJuriNatFacQuery(CetatFacet facette) {
    BoolQuery.Builder juridictionQuery = new BoolQuery.Builder();
    for (Entry<String, List<String>> juridiction : filtreDTO.getMultiValeurs().entrySet()) {
      BoolQuery.Builder boolQuery = new BoolQuery.Builder();
      if(Juridictions.COURS_DE_DISCIPLINE.name().equals(juridiction.getKey())) {
        boolQuery.must(TermQuery.of(tq -> tq.field(facette.getField())
            .value(Juridictions.COURS_DE_DISCIPLINE.name()))
          ._toQuery()
        );
      }
      else {
        boolQuery.must(TermQuery.of(tq -> tq.field(facette.getField()).
          value(juridiction.getKey()))._toQuery()
        );
      }
      List<String> value = juridiction.getValue();
      if (CollectionUtils.isNotEmpty(value)) {
        boolQuery.must(QueryBuilderUtils.buildShouldMatchePhraseQuery(
            value.toArray(new String[value.size()]),
            EsField.JURIDICTION_SEARCH.getEsFieldName())
          .build()._toQuery()
        );
      }
      juridictionQuery.should(boolQuery.build()._toQuery());
    }
    juridictionQuery.minimumShouldMatch("1");
    return juridictionQuery.build()._toQuery();
  }

  private Query buildPublRecFacQueri(CetatFacet facette) {
    BoolQuery.Builder publicationQuery = new BoolQuery.Builder();
    for (String value : filtreDTO.getValeurs()) {
      PublicationRecueil publication = PublicationRecueil.valueOf(value);
      switch (publication) {
        case PUBLIE:
          publicationQuery.should(BoolQuery.of(bq -> bq
              .mustNot(TermQuery.of(tq -> tq
                  .field(facette.getField())
                  .value(PUBLICATION_VALEUR_NON_PUBLIE)
                )._toQuery()
              )
            )._toQuery()
          );
          break;
        case NON_PUBLIE:
          publicationQuery.should(TermQuery.of(tq -> tq
              .field(facette.getField())
              .value(PUBLICATION_VALEUR_NON_PUBLIE)
            )._toQuery()
          );
          break;
        default:
          break;
      }
    }
    publicationQuery.minimumShouldMatch("1");
    return publicationQuery.build()._toQuery();
  }

  private Query computeSommaireResume(List<String> values) {
    String value = values.getFirst();
    BoolQuery.Builder filterQueryBuilder = new BoolQuery.Builder();
    BoolQuery.Builder query;
    query = new BoolQuery.Builder().minimumShouldMatch("1");
    query.should(MatchPhraseQuery.of(mpq -> mpq
        .field(EsField.SOMMAIRE_ABSTRATS_SEARCH.getEsFieldName())
        .query(value)
      )._toQuery()
    );
    query.should(MatchPhraseQuery.of(mpq -> mpq
        .field(EsField.SOMMAIRE_ABSTRATS_SEARCH.getEsFieldName())
        .query(value+"<br/>")
      )._toQuery()
    );
    filterQueryBuilder.must(query.build()._toQuery());
    return filterQueryBuilder.build()._toQuery();
  }

  private Query computeSommaireResumeId(List<String> values) {
    String value = values.getFirst();
    BoolQuery.Builder filterQueryBuilder = new BoolQuery.Builder();
    BoolQuery.Builder query;
    query = new BoolQuery.Builder().minimumShouldMatch("1");
    query.should(PrefixQuery.of(pq -> pq.field(EsField.TITRAGES_KEY_ID.getEsFieldName()).value(value))._toQuery());
    filterQueryBuilder.must(query.build()._toQuery());
    return filterQueryBuilder.build()._toQuery();
  }

  private Query computeSommaireResumeExists() {
    BoolQuery.Builder filterQueryBuilder = new BoolQuery.Builder();
    BoolQuery.Builder query;
    query = new BoolQuery.Builder().minimumShouldMatch("1");
    query.should(ExistsQuery.of(eq -> eq
      .field(EsField.SOMMAIRE_RESUME_PRINCIPAL_SEARCH_WITH_STOP_WORDS.getEsFieldName()))._toQuery());
    query.should(ExistsQuery.of(eq -> eq
      .field(EsField.SOMMAIRE_AUTRE_RESUME_SEARCH_WITH_STOP_WORDS.getEsFieldName()))._toQuery());
    query.should(ExistsQuery.of(eq -> eq.
      field(EsField.SOMMAIRE_ABSTRATS_SEARCH.getEsFieldName()))._toQuery());
    filterQueryBuilder.must(query.build()._toQuery());
    return filterQueryBuilder.build()._toQuery();
  }

  protected void assertBuilderComplete() {
    if (filtreDTO == null) {
      throw EngineSearchException.createExceptionForInvalidBuilder(this.getClass().getName(),
        "filtreDTO");
    }
  }

  @Override
  public EnumFacet convertFiltreToFacet() {
    assertBuilderComplete();
    if ("DATE_VERSION".equals(filtreDTO.getFacette()) || "FOND".equals(filtreDTO.getFacette())) {
      return null;
    } else if (!EnumUtils.isValidEnum(CetatFacet.class, filtreDTO.getFacette())) {
      throw new BusinessException("La facette " + filtreDTO.getFacette()
        + " n'existe pas dans la recherche dans les jurisprudences administratives");
    }
    return CetatFacet.valueOf(filtreDTO.getFacette());
  }

  @Override
  public Query buildESFilterRequest(ResultConfiguration config) {
    throw new NotImplementedException("A implémenter avec la recherche unnested");
  }

  @Override
  public Query buildESNestedFilterRequest(NestedConfiguration config) {
    // TODO A implémenter lors du passage aux nouvelles requêtes
    return null;
  }

}
