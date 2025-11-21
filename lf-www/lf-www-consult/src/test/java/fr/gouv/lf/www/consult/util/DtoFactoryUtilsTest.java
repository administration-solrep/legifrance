package fr.gouv.lf.www.consult.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import fr.gouv.lf.www.consult.legi.dto.ChronolegiDTO;
import fr.gouv.lf.www.consult.legi.dto.SectionDTO;

/**
 * Classe de tests pour {@link DtoFactoryUtils}
 *
 * @author Sopra-Steria.
 */
public class DtoFactoryUtilsTest {

  @Test
  public void testClearTagsInChain() {
    final String toClear = "<br clear='none'/>Sur les remboursements externes venant en déduction du débet d'un comptable, <I _fckxhtmljob='1'> notamment Recueil 2008, p. 3. Sur la responsabilité du comptable pour faits d'un régisseur, voir une espèce très semblable, Recueil, 1997, p. 147. Il y a lieu d'observer que le régime de responsabilité personnelle et pécuniaire du comptable pour faits du régisseur a été largement changé par le décret 2005-1601 du 19 décembre 2005 qui a modifié les articles R. 1617-1 et suivants du code général des collectivités territoriales et aboutit à ce que le régisseur est désormais, en pratique, une sorte de comptable subordonné du comptable principal. Les faits ici invoqués sont antérieurs à ce texte<br clear='none'/><br clear='none'/>";
    String result = DtoFactoryUtils.clearTagsInChain(toClear);
    assertEquals( "Sur les remboursements externes venant en déduction du débet d'un comptable, notamment Recueil 2008, p. 3. Sur la responsabilité du comptable pour faits d'un régisseur, voir une espèce très semblable, Recueil, 1997, p. 147. Il y a lieu d'observer que le régime de responsabilité personnelle et pécuniaire du comptable pour faits du régisseur a été largement changé par le décret 2005-1601 du 19 décembre 2005 qui a modifié les articles R. 1617-1 et suivants du code général des collectivités territoriales et aboutit à ce que le régisseur est désormais, en pratique, une sorte de comptable subordonné du comptable principal. Les faits ici invoqués sont antérieurs à ce texte", result);
  }

  @Test
  public void testSetUpChronoDto_forNoeudCode() {
    assertsOnChronoDTO("JORFTEXT000020715632", "Arrêté du 8 juin 2009 portant organisation de la direction des ressources humaines en sous-directions et en bureaux", null);
  }

  @Test
  public void testSetUpChronoDto_forLodaText() {
    SectionDTO sectionDTO = new SectionDTO();
    sectionDTO.setTitle("Division 120 : Liste des titres et certificats.");
    sectionDTO.setCid("LEGISCTA000006197881");
    assertsOnChronoDTO("JORFTEXT000000841523", "Arrêté du 23 novembre 1987 relatif à la sécurité des navires", sectionDTO);
  }

  private void assertsOnChronoDTO(String idToLoad, String title, SectionDTO sectionDto) {
    boolean isTestWithSectionDto = sectionDto != null ? true : false;
    ChronolegiDTO dto = DtoFactoryUtils.setUpChronoDto(idToLoad, title, sectionDto);
    assertNotNull("Le ChronolegiDTO généré est nul.", dto);
    assertTrue("Le paramètre isAffichable ne vaut pas true.", dto.getIsAffichable());
    assertTrue("Le paramètre isImpressionEnable ne vaut pas true.", dto.getIsImpressionEnable());
    assertFalse("Le paramètre isCompareEnable ne vaut pas false.", dto.getIsCompareEnable());
    assertEquals(idToLoad, dto.getIdToLoad());
    assertEquals(title, dto.getTitle());
    if(isTestWithSectionDto) {
      assertEquals(sectionDto.getTitle(), dto.getSubTitle());
      assertEquals(sectionDto.getCid(), dto.getIdToLoadSection());
    }
  }


}
