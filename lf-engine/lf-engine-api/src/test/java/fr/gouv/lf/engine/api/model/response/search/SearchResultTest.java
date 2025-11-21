package fr.gouv.lf.engine.api.model.response.search;

import fr.gouv.lf.commons.impl.model.dl.DossierLegislatif;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

public class SearchResultTest {

  @Test
  public void testSetDossierLegislatifsOrder() {
      DossierLegislatif firstDateNullDossierLegislatif = new DossierLegislatif();
      DossierLegislatif secondDateNullDossierLegislatif = new DossierLegislatif();
      DossierLegislatif todayDossierLegislatif = new DossierLegislatif();
      todayDossierLegislatif.setDateDerniereModification(new Date());
      DossierLegislatif yesterdayDossierLegislatif = new DossierLegislatif();
      yesterdayDossierLegislatif.setDateDerniereModification(getYesterday());
      DossierLegislatif tomorrowDossierLegislatif = new DossierLegislatif();
      tomorrowDossierLegislatif.setDateDerniereModification(getTomorrow());
      List<DossierLegislatif> unexpextedDossiersLegislatifsList = Arrays.asList(
            todayDossierLegislatif, firstDateNullDossierLegislatif, tomorrowDossierLegislatif,
            secondDateNullDossierLegislatif, yesterdayDossierLegislatif);
      SearchResult searchResult = new SearchResult();
      searchResult.setDossiersLegislatifs(new ArrayList<>(unexpextedDossiersLegislatifsList));
      List<DossierLegislatif> expectedDossiersLegislatifsList = new ArrayList<>() {
        {
            add(tomorrowDossierLegislatif);
            add(todayDossierLegislatif);
            add(yesterdayDossierLegislatif);
            add(firstDateNullDossierLegislatif);
            add(secondDateNullDossierLegislatif);
        }
      };
      assertEquals(
            "La liste des dossiers législatifs devrait être trié par ordre antéchronologique",
            expectedDossiersLegislatifsList, searchResult.getDossiersLegislatifs());
      assertNotEquals(
            "La liste des dossiers législatifs ne devraient plus être dans l'ordre initial",
            unexpextedDossiersLegislatifsList, searchResult.getDossiersLegislatifs());
  }

  private Date getYesterday() {
      Calendar calendar = Calendar.getInstance();
      calendar.add(Calendar.DATE, -1);
      return calendar.getTime();
  }

  private Date getTomorrow() {
      Calendar calendar = Calendar.getInstance();
      calendar.add(Calendar.DATE, 1);
      return calendar.getTime();
  }
}
