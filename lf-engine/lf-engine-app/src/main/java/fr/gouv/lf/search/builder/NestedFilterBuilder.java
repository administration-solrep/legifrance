package fr.gouv.lf.search.builder;

import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.search.dto.FiltreDTO;
import fr.gouv.lf.search.enums.NestedField;

import java.util.List;

public interface NestedFilterBuilder {

  NestedFilterBuilder withFilters(List<FiltreDTO> filtresDTOs);

  NestedFilterBuilder withNestedField(NestedField nestedField);

  Query buildESNestedFilterRequest();

  EnumFacet convertFiltreToFacet(FiltreDTO filtreDTO);

}
