/**
 *
 */
package fr.gouv.lf.pipeline.nifi.injector.processor.model;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Date;

import org.junit.Test;

import fr.gouv.lf.pipeline.injector.model.DatedEtatSection;
import fr.gouv.lf.pipeline.injector.model.EtatCourant;

public class DatedEtatSectionTest {

  @Test
  public void testIsMoreCurrentThan() {
      int oneDay = 24 * 60 * 60 * 1000;
      long tomorrow = System.currentTimeMillis() + oneDay;
      long dayAftyerTomorrow = tomorrow + oneDay;

      DatedEtatSection vigueurDiff1 = new DatedEtatSection(EtatCourant.VIGUEUR_DIFFEREE,
            new Date(tomorrow));
      DatedEtatSection vigueurDiff2 = new DatedEtatSection(EtatCourant.VIGUEUR_DIFFEREE,
            new Date(dayAftyerTomorrow));

      assertTrue(vigueurDiff1.isMoreCurrentThan(vigueurDiff2));
      assertFalse(vigueurDiff2.isMoreCurrentThan(vigueurDiff1));
      assertFalse(vigueurDiff1.isMoreCurrentThan(vigueurDiff1));
  }

}
