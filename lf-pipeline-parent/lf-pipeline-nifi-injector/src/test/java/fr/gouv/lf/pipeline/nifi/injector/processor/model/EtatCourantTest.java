package fr.gouv.lf.pipeline.nifi.injector.processor.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import fr.gouv.lf.pipeline.injector.model.EtatCourant;

public class EtatCourantTest {

  @Test
  public void testIsMoreCurrentThan() {
      assertTrue(EtatCourant.VIGUEUR.isMoreCurrentThan(EtatCourant.VIGUEUR_DIFFEREE));
      assertTrue(EtatCourant.VIGUEUR_DIFFEREE.isMoreCurrentThan(EtatCourant.FIN));
      assertTrue(EtatCourant.FIN.isMoreCurrentThan(EtatCourant.INITIALE));

      assertFalse(EtatCourant.FIN.isMoreCurrentThan(EtatCourant.FIN));
  }

  @Test
  public void toEtatEtatSection_NullOrBlank() {
      EtatCourant etatSection = EtatCourant.toEtatSection("");
      assertEquals(etatSection, EtatCourant.INITIALE);
      etatSection = EtatCourant.toEtatSection(null);
      assertEquals(etatSection, EtatCourant.INITIALE);
  }

  @Test
  public void toEtatEtatSection_NormalWorkflow() {
      EtatCourant etatSection = EtatCourant.toEtatSection("initiale");
      assertEquals(etatSection, EtatCourant.INITIALE);
      etatSection = EtatCourant.toEtatSection("INITIALE");
      assertEquals(etatSection, EtatCourant.INITIALE);

      etatSection = EtatCourant.toEtatSection("DISJOINT");
      assertEquals(etatSection, EtatCourant.FIN);
      etatSection = EtatCourant.toEtatSection("PERIME");
      assertEquals(etatSection, EtatCourant.FIN);
      etatSection = EtatCourant.toEtatSection("ANNULE");
      assertEquals(etatSection, EtatCourant.FIN);
      etatSection = EtatCourant.toEtatSection("ABROGE");
      assertEquals(etatSection, EtatCourant.FIN);

      etatSection = EtatCourant.toEtatSection("VIGUEUR_DIFF");
      assertEquals(etatSection, EtatCourant.VIGUEUR_DIFFEREE);

      etatSection = EtatCourant.toEtatSection("VIGUEUR");
      assertEquals(etatSection, EtatCourant.VIGUEUR);
  }

  @Test(expected = IllegalArgumentException.class)
  public void toEtatEtatSection_Unexpected() {
      EtatCourant.toEtatSection("azerty");
  }

}
