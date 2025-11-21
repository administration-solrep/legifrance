package fr.gouv.lf.search.builder.cnil;

import org.apache.commons.lang3.NotImplementedException;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.MatchAllQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.facet.CnilFacet;
import fr.gouv.lf.commons.core.search.dto.CritereDTO;
import fr.gouv.lf.commons.core.search.enums.Operateur;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.search.enums.TypeRecherche;
import fr.gouv.lf.search.builder.defaut.DefaultFilterBuilder;
import fr.gouv.lf.search.exception.EngineSearchException;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.ResultConfiguration;
import fr.gouv.lf.search.util.QueryBuilderUtils;

/**
 * Constructeur de filtres de recherche pour le fonds CNIL.
 *
 * @author Sopra-Steria.
 */
public class CnilFilterBuilder extends DefaultFilterBuilder {

  public CnilFilterBuilder(FondConfiguration fondConfiguration) {
    super(fondConfiguration);
  }

  @Override
  public Query buildESFilterRequest() {
    CnilFacet cnilFacet = (CnilFacet) convertFiltreToFacet();
    if (cnilFacet != null) {
      switch (cnilFacet) {
      case DATE_DELIB:
        return QueryBuilderUtils.buildDatePeriodCriteria(filtreDTO.getDates(), cnilFacet.getField());
      case TYPE:
      case NATURE_DELIB:
        return QueryBuilderUtils.buildTermsCriteria(filtreDTO.getValeurs(), cnilFacet.getField());
      case NUMERO_DELIB:
      case NOR:
        BoolQuery.Builder boolQuery = new BoolQuery.Builder();
        filtreDTO.getValeurs().forEach(
            filterValue -> boolQuery.should(
                QueryBuilderUtils.buildQueryString(buildCritereDTO(filterValue),
                  cnilFacet.getField(), 1, TargetType.NOR, Operator.Or, null).build()._toQuery())
                .minimumShouldMatch("1"));
        return boolQuery.build()._toQuery();
      default:
        break;
      }
    }
    return MatchAllQuery.of(ma -> ma)._toQuery();
  }

  private CritereDTO buildCritereDTO(String filterValue) {
    CritereDTO critereDTO = new CritereDTO();
    critereDTO.setTypeRecherche(TypeRecherche.UN_DES_MOTS);
    critereDTO.setValeur(filterValue);
    critereDTO.setOperateur(Operateur.ET);
    critereDTO.setProximite(2);
    return critereDTO;
  }

  protected void assertBuilderComplete() {
    if (filtreDTO == null) {
      throw EngineSearchException.createExceptionForInvalidBuilder(this.getClass().getName(), "filtreDTO");
    }
  }

  @Override
  public EnumFacet convertFiltreToFacet() {
    assertBuilderComplete();
    return CnilFacet.valueOf(filtreDTO.getFacette());
  }

  @Override
  public Query buildESFilterRequest(ResultConfiguration config) {
    throw new NotImplementedException("A implémenter avec la recherche unnested");
  }

}
