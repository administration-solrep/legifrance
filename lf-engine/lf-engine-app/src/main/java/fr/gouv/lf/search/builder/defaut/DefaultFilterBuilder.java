package fr.gouv.lf.search.builder.defaut;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.commons.collections.CollectionUtils;

import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.search.dto.ChampDTO;
import fr.gouv.lf.commons.core.search.dto.FiltreDTO;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.search.builder.FilterBuilder;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.NestedConfiguration;
import fr.gouv.lf.search.fond.ResultConfiguration;
import fr.gouv.lf.search.util.QueryBuilderUtils;

public class DefaultFilterBuilder implements FilterBuilder {

  protected FondConfiguration fondConfiguration;
  protected FiltreDTO filtreDTO;

  public DefaultFilterBuilder(FondConfiguration fondConfiguration) {
    this.fondConfiguration = fondConfiguration;
  }

  @Override
  public FilterBuilder withFilter(FiltreDTO filtreDTO) {
    this.filtreDTO = filtreDTO;
    return this;
  }

  @Override
  public FilterBuilder withFilter(FiltreDTO filtreDTO, List<ChampDTO> champs) {
    this.filtreDTO = filtreDTO;
    return this;
  }

  @Override
  public Query buildESFilterRequest() {
    // No operation
    return null;
  }

  @Override
  public ChampDTO addPreciseSearchFilters() {
    // No operation
    return null;
  }

  @Override
  public EnumFacet convertFiltreToFacet() {
    // No operation
    return null;
  }

  @Override
  public Query buildESFilterRequest(ResultConfiguration config) {
    // No operation
    return null;
  }

  @Override
  public Query buildESNestedFilterRequest(NestedConfiguration config) {
    // No operation
    return null;
  }

  @Override
  public Set<Query> buildStandardFilters() {
    Set<Query> filters = new HashSet<>();
    if (CollectionUtils.isNotEmpty(fondConfiguration.getNatures())) {
      filters.add(QueryBuilderUtils.shouldMultiTerm(fondConfiguration.getNaturesField(),
          fondConfiguration.getNatures()));
    }
    if (CollectionUtils.isNotEmpty(fondConfiguration.getOrigines())) {
      filters.add(QueryBuilderUtils.shouldMultiTerm(fondConfiguration.getOriginesField(),
          fondConfiguration.getOrigines()));
    }

    if (CollectionUtils.isNotEmpty(fondConfiguration.getEtats())) {

      filters.add(QueryBuilderUtils.buildBoolMustNot(
          QueryBuilderUtils.shouldMultiTerm(fondConfiguration.getEtatsField(),
              fondConfiguration.getEtats())).build()._toQuery());
    }

    return filters;
  }

  @Override
  public FilterBuilder withSpecificSearchDto(RechercheSpecifiqueDTO recherche) {
    return this;
  }

}
