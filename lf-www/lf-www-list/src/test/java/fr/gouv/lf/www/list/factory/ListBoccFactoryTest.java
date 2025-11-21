package fr.gouv.lf.www.list.factory;

import fr.gouv.lf.commons.core.enums.TypeDepartmentBocc;
import fr.gouv.lf.commons.impl.model.bocc.EsGlobalBocc;
import fr.gouv.lf.commons.impl.model.bocc.EsParutionBocc;
import fr.gouv.lf.commons.impl.model.bocc.EsTextBocc;
import fr.gouv.lf.engine.api.model.response.list.bocc.BoccGlobalListResponse;
import fr.gouv.lf.engine.api.model.response.list.bocc.BoccTextsListResponse;
import fr.gouv.lf.www.form.bocc.SearchBoccTextsForm;
import fr.gouv.lf.www.form.bocc.SearchMainBoccForm;
import fr.gouv.lf.www.list.dto.ListResultDTO;
import fr.gouv.lf.www.list.dto.ResultContainerDTO;
import fr.gouv.lf.www.list.dto.bocc.BoccDTO;
import fr.gouv.lf.www.list.factory.bocc.ListBoccFactory;
import org.apache.commons.lang3.StringUtils;
import org.junit.Test;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

import static org.junit.Assert.*;

/**
 * Classe de tests pour {@link ListBoccFactory}.
 *
 * @author Sopra-Steria.
 */
public class ListBoccFactoryTest {

  @Test
  public void testConstructListBoccResultsForGlobalBocc() throws ParseException {
    Map<String, String[]> facets = new HashMap<>();
    ResultContainerDTO result = ListBoccFactory.constructListBoccResults(buildGlobalListResponse(), new SearchMainBoccForm(), facets, null);
    assertNotNull("Le ResultContainerDTO généré est nul.", result);
    List<ListResultDTO> boccDTOs = result.getResults();
    assertFalse("La liste de BoccDTO est vide.", boccDTOs.isEmpty());
    assertEquals(10, boccDTOs.size());
    for(ListResultDTO dto : boccDTOs) {
      BoccDTO boccdto = (BoccDTO) dto;
      assertEquals("Télécharger le BOCC", boccdto.getDownloadFileOption());
      assertTrue("L'id du boccDTO est vide ou nul.", StringUtils.isNotEmpty(boccdto.getId()));
      assertTrue("Le nom du pdf associé au boccDTO est vide ou nul.", StringUtils.isNotEmpty(boccdto.getFileName()));
      assertTrue("Le titre du boccDTO est vide ou nul.", boccdto.getTitle().startsWith("Bulletin officiel des conventions collectives n°"));
      assertTrue("La taille d'affichage du PDF est vide ou nulle.", StringUtils.isNotEmpty(boccdto.getDisplaySize()));
      assertEquals("Il ne s'agit pas exclusivement pas de BOCC principaux(globaux).", "globalText", boccdto.getType());
    }
    assertEquals(10, result.getTotalResultNumber());
  }

  @Test
  public void testConstructListBoccResultsForTextsBocc() {
    Map<String, String[]> facets = new HashMap<>();
    SearchBoccTextsForm form = new SearchBoccTextsForm();
    ResultContainerDTO result = ListBoccFactory.constructListTextsBoccResults(buildTextsBoccListResponse(), form, facets, null);
    assertNotNull("Le ResultContainerDTO généré est nul.", result);
    List<ListResultDTO> boccDTOs = result.getResults();
    assertFalse("La liste de BoccDTO est vide.", boccDTOs.isEmpty());
    assertEquals(10, boccDTOs.size());
    for (ListResultDTO dto : boccDTOs) {
      BoccDTO boccdto = (BoccDTO) dto;
      assertTrue("Le titre du texte unitaire boccDTO est vide ou nul.", StringUtils.isNotEmpty(boccdto.getTitle()));
      assertTrue("La taille d'affichage du PDF est vide ou nulle.", StringUtils.isNotEmpty(boccdto.getDisplaySize()));
      assertEquals(TypeDepartmentBocc.TRA.getLabel(), boccdto.getDepartment());
      assertEquals("unitText", boccdto.getType());
      assertTrue("Le nom du PDF du texte unitaire n'est pas renseigné.", StringUtils.isNotEmpty(boccdto.getFileName()));
    }
    assertNotNull("FacetDTO nul pour les emetteurs de BOCC.", form.getFacetteDepartment());
    assertNotNull("FacetDTO nul pour les idccs de BOCC.", form.getFacetteIdcc());
  }

  private BoccGlobalListResponse buildGlobalListResponse() throws ParseException {
    BoccGlobalListResponse response = new BoccGlobalListResponse();
    List<EsParutionBocc> esParutionsBocc = new ArrayList<>();
    for(int i = 0; i <= 9; i++) {
      EsParutionBocc epb = new EsParutionBocc();
      epb.setIdTechInjection("CCO20120005");
      EsGlobalBocc egb = new EsGlobalBocc();
      egb.setFileName("bocc_2020_000"+i+".pdf");
      egb.setDisplaySize("2 Mo");
      SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
      egb.setDateParution(sdf.parse("2020-03-03"));
      egb.setNumParution("20200303");
      epb.setGlobalBocc(egb);
      epb.setTexts(new ArrayList<>());
      esParutionsBocc.add(epb);
    }
    response.getResults().addAll(esParutionsBocc);
    response.setTotalResultNumber(response.getResults().size());
    return response;
  }

  private BoccTextsListResponse buildTextsBoccListResponse() {
    BoccTextsListResponse transformedEsResponse = new BoccTextsListResponse();
    List<EsTextBocc> esTExtsBocc = new ArrayList<>();
    for (int i = 0; i <= 9; i++) {
      EsTextBocc etb = new EsTextBocc();
      etb.setDepartment(TypeDepartmentBocc.TRA.getLabel());
      etb.setDisplaySize("7 Mo");
      etb.setIdccs(List.of("2332"));
      etb.setFileName("bocc_2020_000" + i + ".pdf");
      etb.setIdMainBocc("CCO20120005");
      etb.setTitle("Accord du 9 novembre 2011 relatif à la répartition des thèmes de négociations");
      esTExtsBocc.add(etb);
    }
    transformedEsResponse.getTexts().addAll(esTExtsBocc);
    transformedEsResponse.setTotalResultNumber(esTExtsBocc.size());
    return transformedEsResponse;
  }
}
