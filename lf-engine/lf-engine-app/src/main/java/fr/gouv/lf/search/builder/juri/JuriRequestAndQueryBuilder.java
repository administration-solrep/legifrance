package fr.gouv.lf.search.builder.juri;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.facet.JuriFacet;
import fr.gouv.lf.commons.core.enums.juri.NiveauJuridiction;
import fr.gouv.lf.commons.core.search.dto.FiltreDTO;
import fr.gouv.lf.search.builder.defaut.DefaultRequestAndQueryBuilder;
import fr.gouv.lf.search.exception.EngineSearchException;
import fr.gouv.lf.search.fond.FondConfiguration;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.EnumUtils;

import java.util.*;

public class JuriRequestAndQueryBuilder extends DefaultRequestAndQueryBuilder {

  public JuriRequestAndQueryBuilder(FondConfiguration fondConfiguration) {
    super(fondConfiguration);
  }

  @Override
  protected void addFacetFilters(BoolQuery.Builder boolQuery, EnumFacet facet) {
    BoolQuery.Builder filterQueryBuilder = new BoolQuery.Builder();
    BoolQuery.Builder filterQueryBuilderPDC = new BoolQuery.Builder();
    List<FiltreDTO> filtres = new ArrayList<>(recherche.getFiltres());
    Map<NiveauJuridiction, List<FiltreDTO>> regroupedFilters = regroupFilters(filtres);
    if (CollectionUtils.isNotEmpty(filtres)) {
      if (facet != null) {
        filtres.stream()
          .filter(currentFilter -> !currentFilter.getFacette().equals(facet.toString()))
          .forEach(facette -> filterQueryBuilder.must(fondConfiguration.getFilterBuilder()
            .withFilter((FiltreDTO) facette).buildESFilterRequest()));
      } else {
        filtres.forEach(facette -> filterQueryBuilder.must(fondConfiguration.getFilterBuilder()
          .withFilter((FiltreDTO) facette).buildESFilterRequest()));
      }
    }
    if(MapUtils.isNotEmpty(regroupedFilters)) {
      BoolQuery.Builder regroupedFiltersQuery = new BoolQuery.Builder();
      regroupedFiltersQuery.minimumShouldMatch("1");
      regroupedFilters.forEach((niveauJuridiction, filtreDTOList) ->{
        if(!niveauJuridiction.name().equals("PDC_CHECKBOX_RESTREINDRE_ARRET_FACETTE")){
          regroupedFiltersQuery.should(
            createRegroupedFilterQuery(niveauJuridiction, filtreDTOList).build()._toQuery());
        }
      });
      filterQueryBuilder.must(regroupedFiltersQuery.build()._toQuery());
    }
    boolQuery.filter(filterQueryBuilder.build()._toQuery());

    // Add checkbox PDC
    if(MapUtils.isNotEmpty(regroupedFilters) && regroupedFilters.containsKey(NiveauJuridiction.PDC_CHECKBOX_RESTREINDRE_ARRET_FACETTE)) {
      BoolQuery.Builder regroupedFiltersQuery = new BoolQuery.Builder();
      regroupedFiltersQuery.minimumShouldMatch("1");
      List<FiltreDTO> filterDTOList = regroupedFilters.get(NiveauJuridiction.PDC_CHECKBOX_RESTREINDRE_ARRET_FACETTE);
      filterDTOList.forEach(v -> {
        regroupedFiltersQuery.should(
          createRegroupedFilterQuery(
            NiveauJuridiction.PDC_CHECKBOX_RESTREINDRE_ARRET_FACETTE,
            filterDTOList).build()._toQuery()
        );
      });
      filterQueryBuilderPDC.must(regroupedFiltersQuery.build()._toQuery());
      boolQuery.filter(filterQueryBuilderPDC.build()._toQuery());
    }
  }

  private Map<NiveauJuridiction, List<FiltreDTO>> regroupFilters(List<FiltreDTO> filtreDTOList) {
    Map<NiveauJuridiction, List<FiltreDTO>> map = new EnumMap<>(NiveauJuridiction.class);
    List<FiltreDTO> filtreDTOListToRemove = new ArrayList<>();
    for(FiltreDTO filtreDTO : filtreDTOList) {
      if(!EnumUtils.isValidEnum(JuriFacet.class, filtreDTO.getFacette())) {
        throw EngineSearchException.createExceptionForFacetNotExists(
          filtreDTO.getFacette(), "juri");
      }
      JuriFacet facette = JuriFacet.valueOf(filtreDTO.getFacette());
      switch(facette) {
        case APPEL_SIEGE_APPEL:
          if(CollectionUtils.isNotEmpty(filtreDTO.getValeurs())) {
            patchMap(map, NiveauJuridiction.COUR_APPEL, filtreDTO);
          }
          filtreDTOListToRemove.add(filtreDTO);
          break;
        case PREMIER_DEGRE_TYPE_JURIDICTION:
          if(CollectionUtils.isNotEmpty(filtreDTO.getValeurs())) {
            patchMap(map, NiveauJuridiction.JURIDICTION_PREMIER_DEGRE, filtreDTO);
          }
          filtreDTOListToRemove.add(filtreDTO);
          break;
        case CASSATION_ANNEE_PUBLICATION_BULLETIN:
        case CASSATION_DECISION_ATTAQUEE:
        case CASSATION_FORMATION:
        case CASSATION_NATURE_DECISION:
        case CASSATION_NUMERO_PUBLICATION_BULLETIN:
        case CASSATION_TYPE_PUBLICATION_BULLETIN:
          if(CollectionUtils.isNotEmpty(filtreDTO.getValeurs())) {
            patchMap(map, NiveauJuridiction.COUR_CASSATION, filtreDTO);
          }
          filtreDTOListToRemove.add(filtreDTO);
          break;
        case PDC_CHECKBOX_RESTREINDRE_ARRET:
          if(CollectionUtils.isNotEmpty(filtreDTO.getValeurs())) {
            patchMap(map, NiveauJuridiction.PDC_CHECKBOX_RESTREINDRE_ARRET_FACETTE, filtreDTO);
          }
          filtreDTOListToRemove.add(filtreDTO);
          break;
        default:
          break;
      }
    }
    filtreDTOList.removeAll(filtreDTOListToRemove);
    return map;
  }

  private void patchMap(Map<NiveauJuridiction, List<FiltreDTO>> map, NiveauJuridiction key,
                        FiltreDTO value) {
    if(!map.containsKey(key)) {
      map.put(key, new ArrayList<>());
    }
    map.get(key).add(value);
  }

  private BoolQuery.Builder createRegroupedFilterQuery(NiveauJuridiction niveauJuridiction,
                                                       List<FiltreDTO> filtreDTOList) {
    BoolQuery.Builder query = new BoolQuery.Builder();
    FiltreDTO filtreDTO = new FiltreDTO();
    filtreDTO.setFacette(JuriFacet.NIVEAU_JURIDICTION.toString());
    filtreDTO.setValeurs(Arrays.asList(niveauJuridiction.toString()));
    query.must(fondConfiguration.getFilterBuilder().withFilter(filtreDTO).buildESFilterRequest());
    if(CollectionUtils.isNotEmpty(filtreDTOList)) {
      filtreDTOList.forEach(filtre -> query.must(fondConfiguration.getFilterBuilder()
        .withFilter(filtre).buildESFilterRequest()));
    }
    return query;
  }
}
