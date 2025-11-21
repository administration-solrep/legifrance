package fr.gouv.lf.engine.api.model.response.consult;

import static org.junit.Assert.*;

import org.junit.Test;

public class ConsultSubPartTest {

  @Test
  public void testCompareTo_identical() {
      ConsultSubPart subPArt = new ConsultArticle();
      subPArt.setId("sousPartie");
      subPArt.setIntOrdre(1);

      int identicalComparison = subPArt.compareTo(subPArt);
      assertEquals("Deux sous-parties identiques arrivent en même temps", identicalComparison, 0);
  }

  @Test
  public void testCompareTo_differentOrder() {
      ConsultSubPart before = new ConsultArticle();
      before.setId("sousPartie1");
      before.setIntOrdre(1);

      ConsultSubPart after = new ConsultSection();
      before.setId("sousPartie2");
      after.setIntOrdre(2);

      int normalComparison = before.compareTo(after);
      assertTrue("Les sous parties ayant un ordre inférieur arrivent avant", normalComparison < 0);

      int reverseComparison = after.compareTo(before);
      assertTrue("Les sous parties ayant un ordre supérieur arrivent après", reverseComparison > 0);

      assertEquals("La comparaison est symétrique", normalComparison, reverseComparison * -1);
  }

  @Test
  public void testCompareTo_sameOrder_DifferentType() {
      ConsultSubPart article = new ConsultArticle();
      article.setId("article");
      article.setIntOrdre(1);

      ConsultSubPart section = new ConsultSection();
      section.setId("section");
      section.setIntOrdre(1);

      int comparison = article.compareTo(section);
      int reverseComparison = section.compareTo(article);
      assertTrue("Pour un même ordre, les articles arrivent avant les sections", comparison < 0);
      assertTrue("Pour un même ordre, les sections arrivent après les articles",
            reverseComparison > 0);
      assertEquals("La comparaison est symétrique", comparison, reverseComparison * -1);
  }

  @Test
  public void testCompareTo_sameOrderSameType_DifferentCID() {
      ConsultSubPart sectionBefore = new ConsultSection();
      sectionBefore.setId("section1");
      sectionBefore.setIntOrdre(1);
      sectionBefore.setCid("sectionAAA");

      ConsultSubPart sectionAfter = new ConsultSection();
      sectionAfter.setId("section2");
      sectionAfter.setIntOrdre(1);
      sectionAfter.setCid("sectionBBB");

      int comparison = sectionBefore.compareTo(sectionAfter);
      int reverseComparison = sectionAfter.compareTo(sectionBefore);
      assertTrue("Si même ordre, même type, tri par ordre alpha des CID", comparison < 0);
      assertTrue("Si même ordre, même type, tri par ordre alpha des CID", reverseComparison > 0);
      assertEquals("La comparaison est symétrique", comparison, reverseComparison * -1);
  }

  @Test
  public void testCompareTo_sameOrderSameTypeSameCID_DifferentID() {
      ConsultSubPart articleBefore = new ConsultArticle();
      articleBefore.setId("article1");
      articleBefore.setIntOrdre(1);

      ConsultSubPart articleAfter = new ConsultArticle();
      articleAfter.setId("article2");
      articleAfter.setIntOrdre(1);

      int comparison = articleBefore.compareTo(articleAfter);
      int reverseComparison = articleAfter.compareTo(articleBefore);
      assertTrue("Si même ordre, même type, même CID, tri par ordre alpha des ID", comparison < 0);
      assertTrue("Si même ordre, même type, même CID, tri par ordre alpha des ID",
            reverseComparison > 0);
      assertEquals("La comparaison est symétrique", comparison, reverseComparison * -1);
  }

}
