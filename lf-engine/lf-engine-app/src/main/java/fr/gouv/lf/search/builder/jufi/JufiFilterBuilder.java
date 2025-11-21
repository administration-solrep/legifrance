package fr.gouv.lf.search.builder.jufi;

import co.elastic.clients.elasticsearch._types.query_dsl.*;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.Juridictions;
import fr.gouv.lf.commons.core.enums.PublicationRecueil;
import fr.gouv.lf.commons.core.enums.facet.JufiFacet;
import fr.gouv.lf.commons.core.search.dto.CritereDTO;
import fr.gouv.lf.commons.core.search.enums.Operateur;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.search.enums.TypeRecherche;
import fr.gouv.lf.search.builder.defaut.DefaultFilterBuilder;
import fr.gouv.lf.search.enums.EsField;
import fr.gouv.lf.search.exception.EngineSearchException;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import org.apache.commons.collections.CollectionUtils;

import java.util.List;
import java.util.Map.Entry;

/**
 * Constructeur de filtres pour le fonds "Jurisprudence financiere".
 *
 * @author Sopra-Steria.
 */
public class JufiFilterBuilder extends DefaultFilterBuilder {

  private static final String PUBLICATION_VALEUR_NON_PUBLIE = "C";

  // Constructeur public.
  public JufiFilterBuilder(FondConfiguration fondConfiguration) {
    super(fondConfiguration);
  }

  @Override
  public Query buildESFilterRequest() {
    JufiFacet jufiFacet = (JufiFacet) convertFiltreToFacet();
    if (jufiFacet != null) {
      switch (jufiFacet) {
        case DATE_DECISION:
          // Selection sur la date de decision.
          return QueryBuilderUtils.buildDatePeriodCriteria(this.filtreDTO.getDates(), jufiFacet.getField());
        case JURIDICTION_NATURE:
          // Selection sur les juridictions.
          return computeQueryForJuridiction(jufiFacet);
        case PUBLICATION_RECUEIL:
          // Selection sur les publications.
          return computeQueryForPublication(jufiFacet);
        case NUMERO_DECISION:
          // Selection sur les numeros.
          return computeQueryForNums(jufiFacet);
        default:
          break;
      }
    }
    // Requete sur tous les resultats par defaut.
    return MatchAllQuery.of(ma -> ma)._toQuery();
  }

  /**
   * Methode permettant de construire une requete de filtrage sur les juridictions.
   *
   * @param jufiFacet Facette de type {@link JufiFacet}.
   * @return Une requete de filtrage sur les juridictions.
   */
  private Query computeQueryForJuridiction(JufiFacet jufiFacet) {
    BoolQuery.Builder juridictionQuery = new BoolQuery.Builder();
    for (Entry<String, List<String>> juridiction : this.filtreDTO.getMultiValeurs().entrySet()) {
      BoolQuery.Builder boolQuery = new BoolQuery.Builder();
      if (Juridictions.COURS_DE_DISCIPLINE.name().equals(juridiction.getKey())) {
        boolQuery.must(TermQuery.of(tq -> tq
          .field(jufiFacet.getField()).value(Juridictions.COURS_DE_DISCIPLINE.name()))._toQuery());
      } else {
        boolQuery.must(TermQuery.of(tq -> tq.field(jufiFacet.getField()).value(juridiction.getKey()))._toQuery());
      }
      List<String> value = juridiction.getValue();
      if (CollectionUtils.isNotEmpty(value)) {
        boolQuery.must(QueryBuilderUtils.buildShouldMatchesQuery(
          value.toArray(new String[value.size()]), EsField.JURIDICTION_SEARCH.getEsFieldName()));
      }
      juridictionQuery.should(boolQuery.build()._toQuery());
    }
    juridictionQuery.minimumShouldMatch("1");
    return juridictionQuery.build()._toQuery();
  }

  /**
   * Methode permettant de construire une requete de filtrage sur les publications.
   *
   * @param jufiFacet Facette de type {@link JufiFacet}.
   * @return Une requete de filtrage sur les publications.
   */
  private Query computeQueryForPublication(JufiFacet jufiFacet) {
    BoolQuery.Builder publicationQuery = new BoolQuery.Builder();
    for (String value : filtreDTO.getValeurs()) {
      PublicationRecueil publication = PublicationRecueil.valueOf(value);
      switch (publication) {
        case PUBLIE:
          publicationQuery.should(BoolQuery.of(bq -> bq
              .mustNot(TermQuery.of(tq -> tq.field(jufiFacet.getField()).value(PUBLICATION_VALEUR_NON_PUBLIE)
                )._toQuery()
              )
            )._toQuery()
          );
          break;
        case NON_PUBLIE:
          publicationQuery.should(TermQuery.of(tq -> tq.field(jufiFacet.getField()).value(PUBLICATION_VALEUR_NON_PUBLIE))._toQuery());
          break;
        default:
          break;
      }
    }
    publicationQuery.minimumShouldMatch("1");
    return publicationQuery.build()._toQuery();
  }

  /**
   * Methode permettant de construire une requete de filtrage sur les numeros.
   *
   * @param jufiFacet Facette de type {@link JufiFacet}.
   * @return Une requete de filtrage sur les numeros.
   */
  private Query computeQueryForNums(JufiFacet jufiFacet) {
    BoolQuery.Builder boolQuery = new BoolQuery.Builder();
    this.filtreDTO.getValeurs().forEach(
      filterValue -> boolQuery.should(
          QueryBuilderUtils.buildQueryString(buildCritereDTO(filterValue), jufiFacet
            .getField(), 1, TargetType.NUM, Operator.Or, null).build()._toQuery())
        .minimumShouldMatch("1"));
    return boolQuery.build()._toQuery();
  }

  private CritereDTO buildCritereDTO(String filterValue) {
    CritereDTO critereDTO = new CritereDTO();
    critereDTO.setTypeRecherche(TypeRecherche.UN_DES_MOTS);
    critereDTO.setValeur(filterValue);
    critereDTO.setOperateur(Operateur.ET);
    critereDTO.setProximite(2);
    return critereDTO;
  }

  @Override public EnumFacet convertFiltreToFacet() {
    if (filtreDTO == null) {
      throw EngineSearchException.createExceptionForInvalidBuilder(this.getClass().getName(), "filtreDTO");
    }
    return JufiFacet.valueOf(filtreDTO.getFacette());
  }

}
