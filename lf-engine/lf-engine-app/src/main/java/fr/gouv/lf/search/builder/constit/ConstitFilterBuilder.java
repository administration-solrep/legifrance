package fr.gouv.lf.search.builder.constit;

import org.apache.commons.lang3.NotImplementedException;
import org.apache.commons.lang3.EnumUtils;

import com.google.common.collect.Lists;

import co.elastic.clients.elasticsearch._types.query_dsl.MatchAllQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.facet.ConstitFacet;
import fr.gouv.lf.commons.core.exceptions.BusinessException;
import fr.gouv.lf.commons.core.search.dto.ChampDTO;
import fr.gouv.lf.commons.core.search.dto.CritereDTO;
import fr.gouv.lf.commons.core.search.enums.Operateur;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.search.enums.TypeRecherche;
import fr.gouv.lf.search.builder.defaut.DefaultFilterBuilder;
import fr.gouv.lf.search.exception.EngineSearchException;
import fr.gouv.lf.search.fond.NestedConfiguration;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.ResultConfiguration;
import fr.gouv.lf.search.util.QueryBuilderUtils;

public class ConstitFilterBuilder extends DefaultFilterBuilder {

  public ConstitFilterBuilder(FondConfiguration fondConfiguration) {
      super(fondConfiguration);
  }

  @Override
  public Query buildESFilterRequest() {
      ConstitFacet facette = (ConstitFacet) convertFiltreToFacet();
      if (facette != null) {
        switch (facette) {
        case TYPE_DECISION:
        case NATURE_CONSTIT:
        case NATURE_NORME_AUTRE:
        case NATURE_ELCT:
        case NATURE_AUTRE:
        case SOLUTION_CONSTIT:
        case SOLUTION_ELECT:
        case TITRE:
        case SOLUTION_AUTRE:

            return QueryBuilderUtils.buildTermsCriteria(filtreDTO.getValeurs(), facette.getField());

        case DATE_DECISION:
        case DATE_LOI:
            return QueryBuilderUtils.buildDatePeriodCriteria(filtreDTO.getDates(), facette.getField());

        case TITRE_DEFEREE:
        case NOR:
        case NUMERO_DECISION:
            return QueryBuilderUtils.buildWildcardCriteria(filtreDTO.getValeurs(), facette.getField());

        case NUM_LOI:
            return QueryBuilderUtils.buildSimpleQueryStringQueryWithNoFlag(facette.getField(), filtreDTO.getValeurs(), Operator.And);
        default:
            break;
        }
      }
      return MatchAllQuery.of(ma -> ma)._toQuery();
  }

  protected void assertBuilderComplete() {
      if (filtreDTO == null) {
        throw EngineSearchException.createExceptionForInvalidBuilder(this.getClass().getName(),
              "filtreDTO");
      }
  }

  @Override
  public ChampDTO addPreciseSearchFilters() {
      ConstitFacet facette = (ConstitFacet) convertFiltreToFacet();
      ChampDTO preciseSearch = null;

      if (facette != null && filtreDTO.getValeurs() != null && !filtreDTO.getValeurs().isEmpty()) {

        CritereDTO critere = new CritereDTO();

        critere.setOperateur(Operateur.ET);
        critere.setTypeRecherche(TypeRecherche.TOUS_LES_MOTS_DANS_UN_CHAMP);
        critere.setValeur(filtreDTO.getValeurs().get(0));
        switch (facette) {
        case NUM_LOI:
            preciseSearch = new ChampDTO();
            preciseSearch.setOperateur(Operateur.ET);
            preciseSearch.setTypeChamp(TargetType.NUM_LOI_DEF);

            preciseSearch.setCriteres(Lists.newArrayList(critere));
            break;
        case TITRE:
            preciseSearch = new ChampDTO();
            preciseSearch.setOperateur(Operateur.ET);
            preciseSearch.setTypeChamp(TargetType.TITLE);

            preciseSearch.setCriteres(Lists.newArrayList(critere));
            break;
        default:
            break;
        }
      }
      return preciseSearch;
  }

  @Override
  public EnumFacet convertFiltreToFacet() {
      assertBuilderComplete();
      if ("DATE_VERSION".equals(filtreDTO.getFacette()) || "FOND".equals(filtreDTO.getFacette())) {
        return null;
      } else if (!EnumUtils.isValidEnum(ConstitFacet.class, filtreDTO.getFacette())) {
        throw new BusinessException("La facette " + filtreDTO.getFacette()
              + " n'existe pas dans la recherche des jurisprudences constitutionnelles");
      }
      return ConstitFacet.valueOf(filtreDTO.getFacette());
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
