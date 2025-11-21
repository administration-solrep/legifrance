package fr.gouv.lf.www.consult.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import fr.gouv.lf.commons.core.search.enums.FondRecherche;
import fr.gouv.lf.www.consult.kali.dto.KaliContDTO;
import fr.gouv.lf.www.consult.kali.dto.KaliSectionDTO;
import fr.gouv.lf.www.consult.legi.dto.ArticleDTO;
import fr.gouv.lf.www.consult.legi.dto.SectionDTO;
import fr.gouv.lf.www.consult.legi.dto.TextDTO;

/**
 * Classe de tests pour {@link SummaryUtils}.
 *
 * @author Sopra-Steria.
 */
public class SummaryUtilsTest {

  @Test
  public void testComputeSummaryNode_ForCode() throws IllegalAccessException, InvocationTargetException {
    String title = "Code pénal";
    TextDTO summaryNode = SummaryUtils.computeSummaryNode(buildTextDTO(title), FondRecherche.CODE_ETAT);
    assertNotNull("Le DTO généré est nul.", summaryNode);
    assertEquals(title, summaryNode.getTitle());
    assertEquals("M94xeQ==", summaryNode.getTitleHash());
    assertEquals(1, summaryNode.getLstSubParts().size());
    SectionDTO firstElement = (SectionDTO) summaryNode.getLstSubParts().get(0);
    assertEquals("LEGISCTA000002", firstElement.getId());
  }

  @Test
  public void testComputeSummaryNode_ForLoda() throws IllegalAccessException, InvocationTargetException {
    String title = "Décret n° 2020-1098 du 29 août 2020 pris pour l'application de l'article 20 de la loi "
        + "n° 2020-473 du 25 avril 2020 de finances rectificative pour 2020";
    TextDTO summaryNode = SummaryUtils.computeSummaryNode(buildTextDTO(title), FondRecherche.LODA_ETAT);
    assertNotNull("Le DTO généré est nul.", summaryNode);
    assertEquals(10, summaryNode.getLstSubParts().size());
  }

  @Test
  public void testComputeSummaryNode_ForJorf() throws IllegalAccessException, InvocationTargetException {
    String title = "Arrêté du 31 août 2020 portant nomination (administration centrale)";
    TextDTO summaryNode = SummaryUtils.computeSummaryNode(buildTextDTO(title), FondRecherche.JORF);
    assertNotNull("Le DTO généré est nul.", summaryNode);
    assertEquals(10, summaryNode.getLstSubParts().size());
  }

  @Test
  public void testComputeSummaryNode_ForKali() {
    KaliContDTO summaryNode = SummaryUtils.computeSummaryNode(buildKaliContDTO());
    assertNotNull("Le DTO généré est nul.", summaryNode);
    assertTrue("Il y a plus d'une section parente dans le noeud du sommaire", summaryNode.getSections().size() == 1);
    KaliSectionDTO parentSection = summaryNode.getSections().get(0);
    assertEquals("LEGISCT000002", parentSection.getId());
    // TODO : compléter
  }

  private KaliContDTO buildKaliContDTO() {
    KaliContDTO dto = new KaliContDTO();
    for(int i = 0; i < 5; i ++) {
      dto.getSections().add(buildKaliSectionDTO(i));
    }
    return dto;
  }

  private KaliSectionDTO buildKaliSectionDTO(int count) {
    KaliSectionDTO kaliSectionDto = new KaliSectionDTO();
    kaliSectionDto.setId("LEGISCT00000"+count);
    kaliSectionDto.setNoeudCheminSommaire(count == 2);
    List<SectionDTO> subSections = new ArrayList<>();
    for (int i = 0; i < 5; i++) {
      subSections.add(buildSection(i, Boolean.TRUE));
    }
    kaliSectionDto.getLstSubParts().addAll(subSections);
    return kaliSectionDto;
  }

  private TextDTO buildTextDTO(String title) {
    TextDTO dto = new TextDTO();
    dto.setTitle(title);
    for (int i = 0; i < 10; i++) {
      dto.getLstSubParts().add(buildSection(i, Boolean.FALSE));
    }
    return dto;
  }

  private SectionDTO buildSection(int number, boolean isLastSection) {
    SectionDTO dto = new SectionDTO();
    dto.setId("LEGISCTA00000" + number);
    dto.setTitle("Titre de la section "+dto.getId());
    if (!isLastSection) {
      for (int i = 0; i < 5; i++) {
        dto.getLstSubParts().add(buildSection(i, Boolean.TRUE));
      }
    }
    if(number == 2) {
      dto.setNoeudCheminSommaire(Boolean.TRUE);
      dto.getLstSubParts().add(buildArticle());
    }
    return dto;
  }

  private ArticleDTO buildArticle() {
    ArticleDTO dto = new ArticleDTO();
    dto.setId("LEGIARTI000024884847");
    dto.setNum("R2122-11");
    return dto;
  }
}
