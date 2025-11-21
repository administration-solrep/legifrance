package fr.gouv.lf.search.builder;

import java.util.List;
import java.util.Set;

import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.search.dto.ChampDTO;
import fr.gouv.lf.commons.core.search.dto.FiltreDTO;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.search.fond.NestedConfiguration;
import fr.gouv.lf.search.fond.ResultConfiguration;

public interface FilterBuilder {
  EnumFacet convertFiltreToFacet();

  FilterBuilder withFilter(FiltreDTO filtreDTO);

  FilterBuilder withFilter(FiltreDTO filtreDTO, List<ChampDTO> champs);

  Query buildESFilterRequest();

  Query buildESFilterRequest(ResultConfiguration config);

  ChampDTO addPreciseSearchFilters();

  Query buildESNestedFilterRequest(NestedConfiguration config);

  Set<Query> buildStandardFilters();

  FilterBuilder withSpecificSearchDto(RechercheSpecifiqueDTO recherche);

}
