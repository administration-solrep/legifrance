package fr.gouv.lf.www.search.dto;

import com.google.common.collect.Lists;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.Juridictions;
import fr.gouv.lf.commons.core.enums.facet.*;
import fr.gouv.lf.commons.core.enums.nature.JoNature;
import fr.gouv.lf.commons.core.search.dto.*;
import fr.gouv.lf.commons.core.search.enums.FondRecherche;
import fr.gouv.lf.commons.core.search.enums.GroupOperator;
import fr.gouv.lf.commons.core.search.enums.RuleType;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.search.*;
import fr.gouv.lf.www.form.SearchAllForm;
import fr.gouv.lf.www.form.jufi.SearchJufiForm;
import fr.gouv.lf.www.shared.dto.Base;
import fr.gouv.lf.www.shared.dto.FacetDTO;
import org.junit.Test;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

import static org.junit.Assert.*;

public class SearchFactoryTest {

  @Test
  public void buildJurisStateTest() throws ParseException {
      SimpleDateFormat format = new SimpleDateFormat("dd MMMM yyyy", Locale.FRANCE);

      Date nullDate = null;
      Date infiniteDate = LegifranceDateUtils.getNullValue();
      String strDate1 = "25 décembre 2000";
      Date date1 = format.parse(strDate1);
      String strDate2 = "14 juillet 2000";
      Date date2 = format.parse(strDate2);
      Date currentDate = new Date();
      Calendar c = Calendar.getInstance();
      c.setTime(currentDate);
      c.add(Calendar.DATE, 1);
      Date tomorrowDate = c.getTime();

      assertEquals("", SearchFactory.buildJurisState(nullDate, nullDate, EtatJuridique.ABROGE));

      assertEquals("En vigueur ",
            SearchFactory.buildJurisState(infiniteDate, nullDate, EtatJuridique.ABROGE));

      assertEquals("En vigueur ",
            SearchFactory.buildJurisState(infiniteDate, infiniteDate, EtatJuridique.ABROGE));

      assertEquals("En vigueur depuis le " + strDate1,
            SearchFactory.buildJurisState(date1, infiniteDate, EtatJuridique.ABROGE));

      assertEquals("En vigueur depuis le " + strDate1,
            SearchFactory.buildJurisState(date1, infiniteDate, EtatJuridique.VIGUEUR));

      assertEquals("En vigueur à partir du " + format.format(tomorrowDate),
            SearchFactory.buildJurisState(tomorrowDate, infiniteDate, EtatJuridique.VIGUEUR));

      assertEquals("En vigueur du " + strDate1 + " au " + strDate2,
            SearchFactory.buildJurisState(date1, date2, EtatJuridique.VIGUEUR));

      assertEquals(
            "En vigueur du " + strDate1 + " au " + strDate2 + " ("
                  + EtatJuridique.MODIFIE.getActionFinale() + ")",
            SearchFactory.buildJurisState(date1, date2, EtatJuridique.MODIFIE));

      assertEquals(
            "En vigueur du " + strDate1 + " au " + strDate2 + " ("
                  + EtatJuridique.ABROGE.getActionFinale() + ")",
            SearchFactory.buildJurisState(date1, date2, EtatJuridique.ABROGE));

      assertEquals("En vigueur du " + strDate1 + " au " + strDate2,
            SearchFactory.buildJurisState(date1, date2, EtatJuridique.ABROGE_DIFF));

  }

  @Test
  public void testResponseMapping() {
      ResultContainerDTO response = SearchFactory.buildResponseForView(buildFakeResponse(), null, null, (DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT));

      assertNotNull(response);
      assertNotNull(response.getFacets());
      assertNotNull(response.getResults());
      assertEquals(0, response.getFacets().size());
      assertEquals(3, response.getResults().size());
      assertEquals(12, response.getTotalResultNumber());

      // Vérification des titres
      assertEquals("Code de l'artisanat",
            response.getResults().get(0).getTitles().get(0).getTitle());
      assertEquals("Loi 2015-990", response.getResults().get(1).getTitles().get(0).getTitle());
      assertEquals("Rapport CNIL", response.getResults().get(2).getTitles().get(0).getTitle());

      // Vérification des sections
      assertNotNull(response.getResults().get(0).getContent().size());
      assertEquals(0, response.getResults().get(0).getContent().size());

      assertNotNull(response.getResults().get(1).getContent().size());
      assertEquals(1, response.getResults().get(1).getContent().size());

      assertNotNull(response.getResults().get(2).getContent().size());
      assertEquals(1, response.getResults().get(2).getContent().size());

  }

  public SearchResponseDTO buildFakeResponse() {
      SearchResponseDTO response = new SearchResponseDTO();
      SearchResult result1 = new SearchResult();
      SearchTitle title1 = new SearchTitle();
      SearchResult result2 = new SearchResult();
      SearchTitle title2 = new SearchTitle();
      SearchTitle title3 = new SearchTitle();
      SearchResult result3 = new SearchResult();
      Date start = new Date();
      Calendar endDate = Calendar.getInstance();
      Set<SearchSection> setSections = new LinkedHashSet<>();
      SearchSection section = new SearchSection();
      SearchExtract article = new SearchExtract();

      section.setDateVersion(start);
      section.setId("LEGITEXT0000");
      section.setTitle("Annexe");
      article.setDateDebut(start);
      article.setDateFin(LegifranceDateUtils.asDate(endDate));
      article.setLegalStatus(EtatJuridique.VIGUEUR);
      article.setTitle("Article 1");
      article.getValues().add("Extrait d'article super pertinent");

      setSections.add(section);
      section.getExtracts().add(article);

      endDate.add(Calendar.MONTH, 2);

      response.setFacets(Lists.newArrayList(buildFakeLegiFacet()));
      response.setExecutionTime(23354L);
      response.setTotalResultNumber(12);
      response.setResults(Lists.newArrayList(result1, result2, result3));

      result1.setDate(start);
      result1.setDatePublication(start);
      result1.setEtat(EtatJuridique.VIGUEUR.toString());
      result1.setJorfText("");
      result1.setOrigin(Base.LEGI.toString());
      result1.setNature("CODE");
      title1.setCid("LEGITEXT000000");
      title1.setId("LEGITEXT000000");

      title1.setStartDate(start);
      title1.setEndDate(LegifranceDateUtils.asDate(endDate));
      title1.setTitle("Code de l'artisanat");

      result1.setTitles(Lists.newArrayList(title1));

      result2.setDate(start);
      result2.setDatePublication(start);
      result2.setEtat(EtatJuridique.VIGUEUR.toString());
      result2.setJorfText("");
      result2.setOrigin(Base.LEGI.toString());
      result2.setNature("LOI");
      title2.setCid("JORFTEXT000000");
      title2.setId("LEGITEXT000000");

      title2.setStartDate(start);

      title2.setEndDate(LegifranceDateUtils.asDate(endDate));
      title2.setTitle("Loi 2015-990");

      result2.setTitles(Lists.newArrayList(title2));

      result2.setSections(setSections);

      result3.setDate(start);
      result3.setDatePublication(start);
      result3.setJorfText("");
      result3.setOrigin(Base.CNIL.toString());
      title3.setCid("CNILTEXT000000");
      title3.setId("CNILTEXT000000");

      title3.setStartDate(start);

      title3.setEndDate(LegifranceDateUtils.asDate(endDate));
      title3.setTitle("Rapport CNIL");

      result3.setTitles(Lists.newArrayList(title3));

      result3.setSections(setSections);

      return response;
  }

  @Test
  public void testFacetteCetatMapping() {
      FacetDTO cetatMappedFacet = SearchFactory.buildFacetForView(buildFakeCetatFacet(), null,
            CetatFacet.JURIDICTION_NATURE);

      checkFacetMappingData(7,
            Lists.newArrayList(Juridictions.TRIBUNAL_CONFLIT.getValue(),
                  Juridictions.CONSEIL_ETAT.getValue(), Juridictions.COURS_APPEL.getValue(),
                  Juridictions.TRIBUNAL_ADMINISTATIF.getValue(),
                  Juridictions.COURS_COMPTES.getValue(), Juridictions.CHAMBRES_COMPTES.getValue(),Juridictions.COURS_DE_DISCIPLINE.getValue()),
            cetatMappedFacet);

      assertNotNull(
            cetatMappedFacet.getValues().get(Juridictions.TRIBUNAL_ADMINISTATIF).getEnfants());
      assertEquals(4, cetatMappedFacet.getValues().get(Juridictions.TRIBUNAL_ADMINISTATIF)
            .getEnfants().size());
  }

  @Test
  public void testFacetteCodeMapping() {
      String[] selectedCode = { "Code de l'artisanat" };

      FacetDTO codeMappedFacet = SearchFactory.buildFacetForView(buildFakeCodeFacet(), selectedCode,
            CodeFacet.NOM_CODE);
      checkFacetMappingData(3, Lists.newArrayList("Code de l'artisanat", "Code rural (nouveau)",
            "Code rural et de la pêche maritime"), codeMappedFacet);

      assertTrue(codeMappedFacet.getHasSelectedValue());
      assertNotNull(codeMappedFacet.getValues().get("Code de l'artisanat"));
      assertTrue(codeMappedFacet.getValues().get("Code de l'artisanat").getCochee());
  }

  @Test
  public void testFacetteLegiMapping() {
      FacetDTO legiMappedFacet = SearchFactory.buildFacetForView(buildFakeLegiFacet(), null,
            LegiFacet.ARTICLE_LEGAL_STATUS);
      assertNotNull(legiMappedFacet.getValues());
      assertEquals(EtatJuridique.values().length, legiMappedFacet.getValues().size());

      assertNotNull(legiMappedFacet.getAllLabels());
      assertEquals(EtatJuridique.values().length, legiMappedFacet.getAllLabels().size());
  }

  @Test
  public void testFacetteJoMapping() {
      String[] selectedJo = { "LOI" };

      FacetDTO joMappedFacet = SearchFactory.buildFacetForView(buildFakeJoFacet(), selectedJo,
            JorfFacet.NATURE);

      checkFacetMappingData(4, Lists.newArrayList(JoNature.ARRETE.toString(),
            JoNature.DECISION.toString(), JoNature.DECRET_LOI.toString(), JoNature.LOI.toString()),
            joMappedFacet);

      assertTrue(joMappedFacet.getHasSelectedValue());

      assertNotNull(joMappedFacet.getValues().get(JoNature.LOI.toString()));
      assertTrue(joMappedFacet.getValues().get(JoNature.LOI.toString()).getCochee());

  }

  @Test
  public void testBuildJufiSearch() {
    SearchJufiForm form = new SearchJufiForm();
    form.setNumeroDecision("57805");
    form.setDateDecision("28/12/2019");
    Map<String, String[]> facettes = new HashMap<>();
    facettes.put(JufiFacet.PUBLICATION_RECUEIL.getField(), new String[] {"PUBLIE:56", "NON_PUBLIE:8"});
    facettes.put(JufiFacet.JURIDICTION_NATURE.getField(), new String[] {"COURS_COMPTES:3"});
    SearchRequestDTO searchRequestDTOJufi = SearchFactory.buildJufiSearch(form, facettes);
    assertNotNull("Le SearchRequestDTOJufi généré est nul.", searchRequestDTOJufi);
    assertEquals(FondRecherche.JUFI, searchRequestDTOJufi.getFond());
    assertNotNull("Le SearchRequestDTOJufi ne contient pas de recherche.", searchRequestDTOJufi.getRecherche());
    assertTrue("La liste de filtres est vide.", !searchRequestDTOJufi.getRecherche().getFiltres().isEmpty());
    assertEquals(4, searchRequestDTOJufi.getRecherche().getFiltres().size());
  }

  @Test
  public void testMantis1375() {
      // arrange
      SearchRulesGroupDTO searchRulesGroupDTOParent = new SearchRulesGroupDTO();
      searchRulesGroupDTOParent.setOperator(GroupOperator.AND);
      searchRulesGroupDTOParent.getRules().add(createSearchRulesDTO(RuleType.ALL, TargetType.ALL, "mariage"));

      SearchRulesGroupDTO searchRulesGroupDTOEnfant1 = new SearchRulesGroupDTO();
      searchRulesGroupDTOEnfant1.setOperator(GroupOperator.AND);
      searchRulesGroupDTOEnfant1.getRules().add(createSearchRulesDTO(RuleType.ALL, TargetType.ALL, "divorce"));

      SearchRulesGroupDTO searchRulesGroupDTOEnfant2 = new SearchRulesGroupDTO();
      searchRulesGroupDTOEnfant2.setOperator(GroupOperator.AND);
      searchRulesGroupDTOEnfant2.getRules().add(createSearchRulesDTO(RuleType.ALL, TargetType.ALL, "enfant"));

      searchRulesGroupDTOEnfant1.getGroups().add(searchRulesGroupDTOEnfant2);

      searchRulesGroupDTOParent.getGroups().add(searchRulesGroupDTOEnfant1);

      AdvancedSearchDTO advancedSearchDTO = new AdvancedSearchDTO();
      advancedSearchDTO.setGroup(searchRulesGroupDTOParent);

      SearchAllForm searchAllForm = new SearchAllForm();
      searchAllForm.setQuery(advancedSearchDTO);

      // act
      RechercheSpecifiqueDTO rechercheSpecifiqueDTO = SearchFactory.buildFondSearch(searchAllForm);

      // assert
      assertNotNull(rechercheSpecifiqueDTO);
      assertEquals("[cp=ALL,ET ([=\"enfant\"ET()], [=\"divorce\"ET])]", rechercheSpecifiqueDTO.getChamps().get(0).toString());
      assertEquals("[cp=ALL,ET ([=\"mariage\"ET])]", rechercheSpecifiqueDTO.getChamps().get(1).toString());
  }

  private SearchRulesDTO createSearchRulesDTO(RuleType type, TargetType ruleTarget, String term) {
      SearchRulesDTO searchRulesDTO = new SearchRulesDTO();
      searchRulesDTO.setType(type);
      searchRulesDTO.setRuleTarget(ruleTarget);
      searchRulesDTO.setTerm(term);
      return searchRulesDTO;
  }

  private void checkFacetMappingData(int expectedNbFacet, List<String> allLabels,
        FacetDTO actualData) {

      assertNotNull(actualData.getValues());
      assertEquals(expectedNbFacet, actualData.getValues().size());

      assertNotNull(actualData.getAllLabels());
      assertEquals(allLabels.size(), actualData.getAllLabels().size());
      assertEquals(allLabels, actualData.getAllLabels());

  }

  /*
   * Facette basée sur une Enum : JoNature Pour tester sur les facettes des jos, on n'a pas
   * toujours l'ensemble des valeurs de l'énum
   */
  private Facet buildFakeJoFacet() {
      Facet joFacet = new Facet();
      Map<String, Integer> mapFacets = new TreeMap<>();

      joFacet.setField(JorfFacet.NATURE.getField());

      mapFacets.put(JoNature.ARRETE.toString(), 27);
      mapFacets.put(JoNature.LOI.toString(), 5);
      mapFacets.put(JoNature.DECISION.toString(), 0);
      mapFacets.put(JoNature.DECRET_LOI.toString(), 2);

      joFacet.getValues().putAll(mapFacets);

      return joFacet;
  }

  /*
   * Facette basée sur une Enum : Juridictions et qui contient des enfants
   */
  private Facet buildFakeCetatFacet() {
      Facet cetatFacet = new Facet();
      Map<String, Integer> mapFacets = new TreeMap<>();
      Map<String, Integer> mapChildrenFacet = new TreeMap<>();
      Map<String, Facet> mapChildrenContainer = new TreeMap<>();
      Facet childrenFacet = new Facet();

      mapChildrenFacet.put("Lyon", 54);
      mapChildrenFacet.put("Paris", 87);
      mapChildrenFacet.put("Marseille", 24);
      mapChildrenFacet.put("Melun", 15);

      childrenFacet.setField(Juridictions.TRIBUNAL_ADMINISTATIF.toString());
      childrenFacet.getValues().putAll(mapChildrenFacet);
      mapChildrenContainer.put(Juridictions.TRIBUNAL_ADMINISTATIF.toString(), childrenFacet);

      cetatFacet.setField(CetatFacet.JURIDICTION_NATURE.getField());

      cetatFacet.getChilds().putAll(mapChildrenContainer);

      for (Juridictions juris : Juridictions.values()) {
        mapFacets.put(juris.toString(), 12);
      }

      cetatFacet.getValues().putAll(mapFacets);

      return cetatFacet;

  }

  /**
   * Facette non basée sur une enum
   */
  private Facet buildFakeCodeFacet() {
      Facet codeFacet = new Facet();
      Map<String, Integer> mapFacets = new TreeMap<>();

      codeFacet.setField(CodeFacet.NOM_CODE.getField());

      mapFacets.put("Code de l'artisanat", 1);
      mapFacets.put("Code rural (nouveau)", 0);
      mapFacets.put("Code rural et de la pêche maritime", 0);

      codeFacet.getValues().putAll(mapFacets);

      return codeFacet;
  }

  /**
   * Facette basée sur une enum et possédant toutes les valeurs d'une enum
   */
  private Facet buildFakeLegiFacet() {
      Facet legiFacet = new Facet();
      Map<String, Integer> mapFacets = new TreeMap<>();

      legiFacet.setField(LegiFacet.ARTICLE_LEGAL_STATUS.getField());

      for (EtatJuridique etat : EtatJuridique.values()) {
        mapFacets.put(etat.toString(), 12);
      }

      legiFacet.getValues().putAll(mapFacets);

      return legiFacet;

  }
}
