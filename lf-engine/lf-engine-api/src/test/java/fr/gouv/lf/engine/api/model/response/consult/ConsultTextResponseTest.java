package fr.gouv.lf.engine.api.model.response.consult;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.impl.model.article.FlatArticle;
import fr.gouv.lf.commons.impl.model.texte.FlatTexteVersion;
import org.junit.Test;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.SortedSet;

import static org.junit.Assert.*;

public class ConsultTextResponseTest {

  @Test
  public void testFromES_noSubPart() {
    FlatTexteVersion esText = buildFakeEsText_withNoSubPart();
    ConsultTextResponse response = new ConsultTextResponse(0, esText);
    assertEquals("nor", response.getNor());
    assertEquals("idEli", response.getEli());
    assertEquals("idEliAlias", response.getAlias());
    assertEquals("originePubli", response.getJorfText());
    assertEquals("visasHtml", response.getVisa());
    assertNull(response.getModifDate());
    assertEquals(EtatJuridique.VIGUEUR.getValue(), response.getJurisState());
    assertNull(response.getJurisDate());
  }

  private FlatTexteVersion buildFakeEsText_withNoSubPart() {
    FlatTexteVersion esText = new FlatTexteVersion();
    esText.setNor("nor");
    esText.setIdEli("idEli");
    esText.setIdEliAlias("idEliAlias");
    esText.setOriginePubli("originePubli");
    esText.setVisasHtml("visasHtml");
    esText.setDateDerniereModif(null);
    esText.setEtat("VIGUEUR");
    esText.setDateDebut(null);
    esText.setDateFin(null);
    return esText;
  }

  @Test
  public void testFromES_JurisDate_By_JurisState() {
    expectStartDateForState(EtatJuridique.VIGUEUR);
    expectStartDateForState(EtatJuridique.VIGUEUR_DIFF);
    expectStartDateForState(EtatJuridique.ABROGE_DIFF);
    expectStartDateForState(EtatJuridique.MODIFIE);

    expectEndDateForState(EtatJuridique.PERIME);
    expectEndDateForState(EtatJuridique.ANNULE);
    expectEndDateForState(EtatJuridique.ABROGE);
    expectEndDateForState(EtatJuridique.MODIFIE_MORT_NE);
  }

  private void expectStartDateForState(EtatJuridique etat) {
    expectDateForState(true, etat);
  }

  private void expectEndDateForState(EtatJuridique etat) {
    expectDateForState(false, etat);
  }

  private void expectDateForState(boolean expectStart, EtatJuridique etat) {
    Date startDate = null;
    Date endDate = null;

    FlatTexteVersion texte = new FlatTexteVersion();
    texte.setDateDebut(startDate);
    texte.setDateFin(endDate);
    texte.setEtat(etat.name());

    ConsultTextResponse response = new ConsultTextResponse(0, texte);
    if (expectStart) {
      assertEquals(startDate, response.getJurisDate());
    } else {
      assertEquals(endDate, response.getJurisDate());
    }
  }

  @Test
  public void testFromES_oneArticle() {
    FlatTexteVersion esText = buildFakeEsText_withNoSubPart();
    esText.setArticles(List.of(buildFakeEsArticle_simple()));

    ConsultTextResponse response = new ConsultTextResponse(0, esText);
    SortedSet<ConsultSubPart> subParts = response.getSubParts();
    assertNotNull(subParts);
    assertEquals(1, subParts.size());

    ConsultArticle article = (ConsultArticle) subParts.first();
    checkBaseArticle(article);
  }

  private FlatArticle buildFakeEsArticle_simple() {
    FlatArticle article = buildFakeEsArticle_base();
    article.setPath("/JORFARTI000019566280");
    article.setPathTitle(List.of());
    article.setPathOrder(List.of());
    article.setPathCid(List.of());
    article.setPathState(List.of());
    article.setLastModificatorTitle("");
    article.setLastModificatorCid("");
    article.setLastModificatorDate(null);
    return article;
  }

  private FlatArticle buildFakeEsArticle_base() {
    FlatArticle article = new FlatArticle();
    article.setId("JORFARTI000019566280");
    article.setNum("numArticleSimple");
    article.setOrdre(12);
    article.setContenuHtml("du texte simple, et <span>du texte entre span</span>");
    return article;
  }

  private void checkBaseArticle(ConsultArticle baseArticle) {
    assertEquals("JORFARTI000019566280", baseArticle.getId());
    assertEquals("numArticleSimple", baseArticle.getNum());
    assertEquals(12, baseArticle.getIntOrdre());
    assertEquals("du texte simple, et <span>du texte entre span</span>",
      baseArticle.getContent());
  }

  @Test
  public void testFromES_oneArticleInASection() {
    FlatTexteVersion esText = buildFakeEsText_withNoSubPart();
    esText.setArticles(List.of(buildFakeEsArticle_inASection()));

    ConsultTextResponse response = new ConsultTextResponse(0, esText);
    SortedSet<ConsultSubPart> subParts = response.getSubParts();
    assertNotNull(subParts);
    assertEquals(1, subParts.size());

    ConsultSection section = (ConsultSection) subParts.first();
    assertEquals("JORFSCTA000011111111", section.getId());
    assertEquals(7777777, section.getIntOrdre());
    assertEquals("Un titre de section", section.getTitle());

    SortedSet<ConsultSubPart> sectionSubParts = section.getSubParts();
    assertNotNull(sectionSubParts);
    assertEquals(1, sectionSubParts.size());

    ConsultArticle articleInASection = (ConsultArticle) sectionSubParts.first();
    checkBaseArticle(articleInASection);
  }

  private FlatArticle buildFakeEsArticle_inASection() {
    FlatArticle article = buildFakeEsArticle_base();
    article.setPath("/JORFSCTA000011111111/JORFARTI000019566280");
    article.setPathTitle(List.of("Un titre de section"));
    article.setPathOrder(List.of(7777777L));
    article.setPathCid(List.of("JORFSCTA000011111111"));
    article.setPathState(List.of("VIGUEUR"));
    article.setLastModificatorTitle("");
    article.setLastModificatorCid("");
    article.setLastModificatorDate(null);
    return article;
  }


  @Test
  public void testFromES_oneArticleInASectionInASection() {
    FlatTexteVersion esText = buildFakeEsText_withNoSubPart();
    esText.setArticles(List.of(buildFakeEsArticle_inASection_inASection()));

    ConsultTextResponse response = new ConsultTextResponse(0, esText);
    SortedSet<ConsultSubPart> subParts = response.getSubParts();
    assertNotNull(subParts);
    assertEquals(1, subParts.size());

    ConsultSection section = (ConsultSection) subParts.first();
    assertEquals("JORFSCTA000011111111", section.getId());
    assertEquals(9999999, section.getIntOrdre());

    SortedSet<ConsultSubPart> sectionSubParts = section.getSubParts();
    assertNotNull(sectionSubParts);
    assertEquals(1, sectionSubParts.size());

    ConsultSection sectionInASection = (ConsultSection) sectionSubParts.first();
    assertEquals("JORFSCTA000022222222", sectionInASection.getId());
    assertEquals(7777777, sectionInASection.getIntOrdre());

    SortedSet<ConsultSubPart> sectionInASectionSubParts = sectionInASection.getSubParts();
    assertNotNull(sectionInASectionSubParts);
    assertEquals(1, sectionInASectionSubParts.size());

    ConsultArticle articleInASectionInASection = (ConsultArticle) sectionInASectionSubParts.first();
    checkBaseArticle(articleInASectionInASection);
  }

  private FlatArticle buildFakeEsArticle_inASection_inASection() {
    FlatArticle article = buildFakeEsArticle_base();
    article.setPath("JORFSCTA000011111111/JORFSCTA000022222222/JORFARTI000019566280");
    article.setPathTitle(Arrays.asList("Section A", "Sous-section 1"));
    article.setPathOrder(Arrays.asList(9999999L, 7777777L));
    article.setPathCid(Arrays.asList("JORFSCTA000011111111", "JORFSCTA000022222222"));
    article.setPathState(Arrays.asList("VIGUEUR", "VIGUEUR"));
    article.setLastModificatorTitle("");
    article.setLastModificatorCid("");
    article.setLastModificatorDate(null);
    return article;
  }
}
