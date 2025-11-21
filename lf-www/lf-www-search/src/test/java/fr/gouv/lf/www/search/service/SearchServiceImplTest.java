package fr.gouv.lf.www.search.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.collections.MapUtils;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import fr.gouv.lf.commons.core.enums.facet.JufiFacet;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.engine.api.model.response.search.SearchResult;
import fr.gouv.lf.www.form.jufi.SearchJufiForm;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;
import fr.gouv.lf.www.search.dto.ResultDTO;
import fr.gouv.lf.www.search.repository.SearchRepository;
import fr.gouv.lf.www.shared.dto.FacetDTO;

/**
 * Classe de tests pour {@link SearchServiceImpl}.
 *
 * @author Sopra-Steria.
 */
@RunWith(MockitoJUnitRunner.class)
public class SearchServiceImplTest {

  @InjectMocks
  private SearchServiceImpl searchService;
  @Mock
  private SearchRepository searchRepository;

  @Before
  public void setUp() {
    when(this.searchRepository.searchJufi(any())).thenReturn(buildSearchResponseForJufi());
  }

  @Test
  public void testSearchJufi() {
    SearchJufiForm form = new SearchJufiForm();
    form.setNumeroDecision("57805");
    form.setDateDecision("28/12/2019");
    Map<String, String[]> facettes = new HashMap<>();
    facettes.put(JufiFacet.PUBLICATION_RECUEIL.getField(), new String[] { "PUBLIE:56", "NON_PUBLIE:8" });
    facettes.put(JufiFacet.JURIDICTION_NATURE.getField(), new String[] { "COURS_COMPTES:3" });
    ResultContainerDTO resultContainerDto = this.searchService.searchJufi(form, facettes);
    assertNotNull("Le DTO généré est nul.", resultContainerDto);
    assertEquals(1, resultContainerDto.getResults().size());
    ResultDTO resultDto = resultContainerDto.getResults().get(0);
    assertEquals("57113", resultDto.getNum());
    assertEquals("Arrêt", resultDto.getNature());
    assertEquals(2, resultContainerDto.getFacets().size());
    for(Entry<String, FacetDTO> entry : resultContainerDto.getFacets().entrySet()) {
      FacetDTO computedFacetDTO = entry.getValue();
      assertTrue("La facette généré ne comporte pas de valeur(s) cochée(s).", computedFacetDTO.getHasSelectedValue());
      assertTrue("La facette généré ne comporte pas de valeur(s)", !MapUtils.isEmpty(computedFacetDTO.getValues()));
    }
  }

  private SearchResponseDTO buildSearchResponseForJufi() {
    SearchResponseDTO srJufiDto = new SearchResponseDTO();
    srJufiDto.getResults().addAll(buildSearchResultsForJufi());
    srJufiDto.getFacets().addAll(buildFacetsForJufi());
    return srJufiDto;
  }

  private List<SearchResult> buildSearchResultsForJufi() {
    List<SearchResult> results = new ArrayList<>();
    SearchResult sr = new SearchResult();
    sr.setNum("57113");
    sr.setNature("Arrêt");
    sr.setOrigin("JUFI");
    results.add(sr);
    return results;
  }

  private List<Facet> buildFacetsForJufi(){
    List<Facet> facets = new ArrayList<>();
    Facet facetPublication = new Facet();
    facetPublication.setField("publicationRecueil");
    facetPublication.setFacetElem("publiRecueil");
    Map<String, Integer> valuesP = new LinkedHashMap<>();
    valuesP.put("PUBLIE", 56);
    valuesP.put("NON_PUBLIE", 8);
    facetPublication.setValues(valuesP);
    facets.add(facetPublication);
    Facet facetJuridiction = new Facet();
    facetJuridiction.setField("natureJuridiction");
    facetJuridiction.setFacetElem("juridiction");
    Map<String, Integer> valuesJ = new LinkedHashMap<>();
    valuesJ.put("COURS_COMPTES", 3);
    facetJuridiction.setValues(valuesJ);
    facets.add(facetJuridiction);
    return facets;
  }
}
