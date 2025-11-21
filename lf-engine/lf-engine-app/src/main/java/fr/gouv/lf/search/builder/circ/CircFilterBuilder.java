package fr.gouv.lf.search.builder.circ;

import org.apache.commons.lang3.NotImplementedException;
import org.apache.commons.lang3.EnumUtils;

import com.google.common.collect.Lists;

import co.elastic.clients.elasticsearch._types.query_dsl.MatchAllQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.facet.CircFacet;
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

public class CircFilterBuilder extends DefaultFilterBuilder {

  public CircFilterBuilder(FondConfiguration fondConfiguration) {
      super(fondConfiguration);
  }

  @Override
  public Query buildESFilterRequest() {
      CircFacet facette = (CircFacet) convertFiltreToFacet();

      if (facette != null) {
        switch (facette) {
        case DOMAINE:
        case MIN_CONCERNE:
        case MIN_DEPOSANT:
        case MOTS_CLEFS:
        case OPPOSABILITE:
          return QueryBuilderUtils.buildTermsCriteria(filtreDTO.getValeurs(), facette.getField());
        case DATE_SIGNATURE:
        case DATE_MEL:
        case DATE_MEA:
          return QueryBuilderUtils.buildDatePeriodCriteria(filtreDTO.getDates(), facette.getField());
        case NOR:
            return QueryBuilderUtils.buildWildcardCriteria(filtreDTO.getValeurs(), facette.getField());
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
  public EnumFacet convertFiltreToFacet() {
      assertBuilderComplete();
      if ("DATE_VERSION".equals(filtreDTO.getFacette()) || "FOND".equals(filtreDTO.getFacette())) {
        return null;
      } else if (!EnumUtils.isValidEnum(CircFacet.class, filtreDTO.getFacette())) {
        throw new BusinessException("La facette " + filtreDTO.getFacette()
              + " n'existe pas dans la recherche des circulaires");
      }
      return CircFacet.valueOf(filtreDTO.getFacette());
  }

  @Override
  public ChampDTO addPreciseSearchFilters() {
      CircFacet facette = (CircFacet) convertFiltreToFacet();
      ChampDTO preciseSearch = null;
      if (facette != null) {
        CritereDTO critere = new CritereDTO();

        critere.setOperateur(Operateur.ET);
        critere.setTypeRecherche(TypeRecherche.TOUS_LES_MOTS_DANS_UN_CHAMP);
        if (filtreDTO.getValeurs() != null && !filtreDTO.getValeurs().isEmpty()) {
            critere.setValeur(filtreDTO.getValeurs().get(0));
        }

        preciseSearch = new ChampDTO();
        preciseSearch.setOperateur(Operateur.ET);

        switch (facette) {
        case NUMERO_INTERNE:
            critere.setValeur(critere.getValeur().replaceAll("/", "?"));
            preciseSearch.setTypeChamp(TargetType.NUMERO_INTERNE);
            break;
        case REF_PUBLI:
            preciseSearch.setTypeChamp(TargetType.REF_PUBLI);
            break;
        case RESUME:
            preciseSearch.setTypeChamp(TargetType.RESUME_CIRC);
            break;
        case TEXTE_REF:
            preciseSearch.setTypeChamp(TargetType.TEXTE_REF);
            break;

        default:
            preciseSearch = null;
            break;
        }

        if (preciseSearch != null) {
            preciseSearch.setCriteres(Lists.newArrayList(critere));
        }
      }

      return preciseSearch;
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
