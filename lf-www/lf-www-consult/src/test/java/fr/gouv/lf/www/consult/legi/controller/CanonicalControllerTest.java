package fr.gouv.lf.www.consult.legi.controller;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.www.consult.legi.dto.ArticleDTO;
import fr.gouv.lf.www.consult.legi.dto.SectionDTO;
import fr.gouv.lf.www.consult.legi.dto.SubPartDTO;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Classe de tests unitaires de la classe CanonicalControllerTest
 */
public class CanonicalControllerTest {

  @Mock(answer = Answers.CALLS_REAL_METHODS)
  private CanonicalController canonicalController;

  @Captor
  private ArgumentCaptor<List<SubPartDTO>> captor;

  static List<SubPartDTO> subParts = new ArrayList<>();

  static {
    SectionDTO sectionDTO1 = new SectionDTO();
    sectionDTO1.setTitle("section_1");
    sectionDTO1.setDateDebut(Date.from(LocalDateTime.of(2024, 5, 1, 12, 22, 42)
      .atZone(ZoneId.systemDefault()).toInstant()));
    sectionDTO1.setDateFin(Date.from(LocalDateTime.of(2025, 2, 25, 12, 22, 42)
      .atZone(ZoneId.systemDefault()).toInstant()));
    sectionDTO1.setJurisState(EtatJuridique.VIGUEUR.name());
    subParts.add(sectionDTO1);

    SectionDTO sectionDTO2 = new SectionDTO();
    sectionDTO2.setTitle("section_2");
    sectionDTO2.setDateDebut(Date.from(LocalDateTime.of(2023, 4, 1, 12, 22, 42)
      .atZone(ZoneId.systemDefault()).toInstant()));
    sectionDTO2.setDateFin(Date.from(LocalDateTime.of(2023, 9, 25, 12, 22, 42)
      .atZone(ZoneId.systemDefault()).toInstant()));
    sectionDTO2.setJurisState(EtatJuridique.MODIFIE.name());

    ArticleDTO articleDTO1 = new ArticleDTO();
    articleDTO1.setCid("article_1");
    articleDTO1.setDateDebut(Date.from(LocalDateTime.of(2022, 4, 1, 13, 22, 42)
      .atZone(ZoneId.systemDefault()).toInstant()));
    articleDTO1.setDateFin(Date.from(LocalDateTime.of(2022, 4, 20, 12, 22, 42)
      .atZone(ZoneId.systemDefault()).toInstant()));
    articleDTO1.setJurisState(EtatJuridique.VIGUEUR_DIFF.name());
    sectionDTO2.getLstSubParts().add(articleDTO1);

    ArticleDTO articleDTO2 = new ArticleDTO();
    articleDTO2.setCid("article_2");
    articleDTO2.setDateDebut(Date.from(LocalDateTime.of(2023, 3, 1, 13, 22, 42)
      .atZone(ZoneId.systemDefault()).toInstant()));
    articleDTO2.setDateFin(Date.from(LocalDateTime.of(2023, 10, 20, 12, 22, 42)
      .atZone(ZoneId.systemDefault()).toInstant()));
    articleDTO2.setJurisState(EtatJuridique.VIGUEUR.name());
    sectionDTO2.getLstSubParts().add(articleDTO2);
    subParts.add(sectionDTO2);
  }

  @Before
  public void before(){
    MockitoAnnotations.openMocks(this);
  }

  @Test
  public void calculateSubPartsStatesOnDateTest() {

    // Cas d'une date antérieure à la date de validité des articles et sections = pas de changement d'état
    // When
    canonicalController.calculateSubPartsStatesOnDate(subParts,
      Date.from(LocalDate.of(2022, 3, 1).atStartOfDay(ZoneId.systemDefault()).toInstant()));

    verify(canonicalController, times(3)).calculateSubPartsStatesOnDate(captor.capture(), any(Date.class));
    List<List<SubPartDTO>> result = captor.getAllValues();

    // Then
    assertEquals(2, result.get(0).size());
    assertEquals(EtatJuridique.VIGUEUR.name(), result.get(0).get(0).getJurisState());
    assertEquals(EtatJuridique.MODIFIE.name(), result.get(0).get(1).getJurisState());
    assertFalse(result.get(2).get(0).isAbrogated());
    assertFalse(result.get(2).get(1).isAbrogated());
    assertEquals(EtatJuridique.VIGUEUR_DIFF.name(), result.get(2).get(0).getJurisState());
    assertEquals(EtatJuridique.VIGUEUR.name(), result.get(2).get(1).getJurisState());

    // Cas d'un article dont l'état doit être maj à 'abrogé'
    // When
    canonicalController.calculateSubPartsStatesOnDate(subParts,
      Date.from(LocalDate.of(2023, 5, 1).atStartOfDay(ZoneId.systemDefault()).toInstant()));

    result = captor.getAllValues();

    // Then
    assertFalse(result.get(0).get(0).isAbrogated());
    assertFalse(result.get(0).get(1).isAbrogated());
    assertEquals(EtatJuridique.VIGUEUR.name(), result.get(0).get(0).getJurisState());
    assertEquals(EtatJuridique.MODIFIE.name(), result.get(0).get(1).getJurisState());
    assertTrue(result.get(2).get(0).isAbrogated());
    assertFalse(result.get(2).get(1).isAbrogated());
    assertEquals(EtatJuridique.ABROGE.name(), result.get(2).get(0).getJurisState());
    assertEquals(EtatJuridique.VIGUEUR.name(), result.get(2).get(1).getJurisState());

    // Cas d'une date postérieur aux dates de validités des articles et sections.
    // Maj de l'état juridique des articles et sections à 'abrogé'
    // When
    canonicalController.calculateSubPartsStatesOnDate(subParts,
      Date.from(LocalDate.of(2025, 4, 1).atStartOfDay(ZoneId.systemDefault()).toInstant()));

    result = captor.getAllValues();

    // Then
    assertTrue(result.get(0).get(0).isAbrogated());
    assertTrue(result.get(0).get(1).isAbrogated());
    assertEquals(EtatJuridique.ABROGE.name(), result.get(0).get(0).getJurisState());
    assertEquals(EtatJuridique.ABROGE.name(), result.get(0).get(1).getJurisState());
    assertTrue(result.get(2).get(0).isAbrogated());
    assertTrue(result.get(2).get(1).isAbrogated());
    assertEquals(EtatJuridique.ABROGE.name(), result.get(2).get(0).getJurisState());
    assertEquals(EtatJuridique.ABROGE.name(), result.get(2).get(1).getJurisState());

  }
}
