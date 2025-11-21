package fr.gouv.lf.search.builder.loda;

import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import fr.gouv.lf.commons.core.DatePeriod;
import fr.gouv.lf.commons.core.enums.facet.LawDecreeFacet;
import fr.gouv.lf.commons.core.search.dto.ChampDTO;
import fr.gouv.lf.commons.core.search.dto.CritereDTO;
import fr.gouv.lf.commons.core.search.dto.FiltreDTO;
import fr.gouv.lf.commons.core.search.enums.Operateur;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.search.enums.TypeRecherche;
import fr.gouv.lf.search.enums.NestedField;
import fr.gouv.lf.search.fond.FondConfiguration;
import fr.gouv.lf.search.fond.NestedConfiguration;
import fr.gouv.lf.search.fond.loda.LodaStateConfiguration;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * Classe de tests pour {@link LodaStateFilterBuilder}.
 */
class LodaStateFilterBuilderTest {

  LodaStateFilterBuilder lodaStateFilterBuilder;
  FondConfiguration lodaStateConfiguration;

  @BeforeEach
  public void init() {
    this.lodaStateConfiguration = new LodaStateConfiguration();
    this.lodaStateFilterBuilder = new LodaStateFilterBuilder(lodaStateConfiguration);
  }

  @Test
  void buildESNestedFilterRequestNullChamps() {
    Query result = lodaStateFilterBuilder
      .withFilter(buildFiltreDTO("ARTICLE_LEGAL_STATUS", List.of("MODIFIE")), null)
      .buildESNestedFilterRequest(new NestedConfiguration(NestedField.ARTICLES));

    Assertions.assertNull(result);
  }

  @Test
  void buildESNestedFilterRequestWithChampsArticleAndFilterEtat() {
    Query result = lodaStateFilterBuilder
      .withFilter(buildFiltreDTO("ARTICLE_LEGAL_STATUS", List.of("MODIFIE")),
        buildChampDTOArticle())
      .buildESNestedFilterRequest(new NestedConfiguration(NestedField.ARTICLES));

    Assertions.assertTrue(result.isBool());
  }

  @Test
  void buildESNestedFilterRequestWithChampsArticleAndFilterOtherThanArticle() {
    Query result = lodaStateFilterBuilder
      .withFilter(buildFiltreDTO("TEXT_LEGAL_STATUS",
        List.of("MODIFIE")), buildChampDTOAll())
      .buildESNestedFilterRequest(new NestedConfiguration(NestedField.ARTICLES));

    Assertions.assertNull(result);
  }

  private FiltreDTO buildFiltreDTO(String facetName, List<String> values) {
    FiltreDTO filtreDTO = new FiltreDTO();
    filtreDTO.setFacette(facetName);

    if (LawDecreeFacet.NATURE.name().equals(facetName) || LawDecreeFacet.ARTICLE_LEGAL_STATUS.name().equals(facetName)) {
      filtreDTO.setValeurs(values);
    } else if (LawDecreeFacet.DATE_VERSION.name().equals(facetName)) {
      String interval = values.getFirst();
      DatePeriod dp = new DatePeriod(interval);
      filtreDTO.setDates(dp);
    }
    return filtreDTO;
  }

  private List<ChampDTO> buildChampDTOAll() {
    List<ChampDTO> champDTOList = new ArrayList<>();
    ChampDTO champDTO = new ChampDTO();
    champDTO.setTypeChamp(TargetType.ALL);
    champDTO.setOperateur(Operateur.ET);
    champDTO.setCriteres(buildCriteres());
    champDTOList.add(champDTO);

    return champDTOList;
  }

  private List<ChampDTO> buildChampDTOArticle() {
    List<ChampDTO> champDTOList = new ArrayList<>();
    ChampDTO champDTO = new ChampDTO();
    champDTO.setTypeChamp(TargetType.ARTICLE);
    champDTO.setOperateur(Operateur.ET);
    champDTO.setCriteres(buildCriteres());
    champDTOList.add(champDTO);

    return champDTOList;
  }

  private List<CritereDTO> buildCriteres() {
    List<CritereDTO> critereDTOList = new ArrayList<>();
    CritereDTO critereDTO = new CritereDTO();
    critereDTO.setValeur("Test");
    critereDTO.setTypeRecherche(TypeRecherche.UN_DES_MOTS);
    critereDTO.setOperateur(Operateur.ET);
    critereDTOList.add(critereDTO);

    return critereDTOList;
  }
}
