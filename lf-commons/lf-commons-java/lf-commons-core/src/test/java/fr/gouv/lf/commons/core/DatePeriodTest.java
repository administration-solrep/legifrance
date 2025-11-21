package fr.gouv.lf.commons.core;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Calendar;
import java.util.Date;

import org.junit.Test;

public class DatePeriodTest {

  @Test
  public void testDatePeriodEgalites() {
      Date startDate = new Calendar.Builder().setDate(2019, 1, 1).build().getTime();
      Date endDate = new Calendar.Builder().setDate(2019, 2, 1).build().getTime();
      DatePeriod datePeriodReference = new DatePeriod(startDate, endDate);
      DatePeriod datePeriodDifferente = new DatePeriod(endDate, startDate);
      DatePeriod datePeriodIdentique = new DatePeriod(startDate, endDate);
      assertFalse("Les deux hashcode de périodes ne devraient pas être identiques",
            datePeriodReference.hashCode() == datePeriodDifferente.hashCode());
      assertTrue("Les deux hashcode de périodes devraient être identiques",
            datePeriodReference.hashCode() == datePeriodIdentique.hashCode());
      assertFalse("Les deux de périodes ne devraient pas être identiques",
            datePeriodReference.equals(datePeriodDifferente));
      assertTrue("Les deux de périodes devraient être identiques",
            datePeriodReference.equals(datePeriodIdentique));
      assertTrue("Deux périodes null sont égales", new DatePeriod().equals(new DatePeriod()));
      assertFalse("Une période comparée à null est différente", datePeriodReference.equals(null));
      assertTrue("Deux mémes instances de périodes sont identiques",
            datePeriodReference.equals(datePeriodReference));
  }

  @Test
  public void should_comparaison_retourne_0_avec_deux_periodes_egales() {
      DatePeriod datePeriode1 = new DatePeriod(
            new Calendar.Builder().setDate(2019, 1, 1).build().getTime(),
            new Calendar.Builder().setDate(2019, 2, 1).build().getTime());
      DatePeriod datePeriode2 = new DatePeriod(
            new Calendar.Builder().setDate(2019, 1, 1).build().getTime(),
            new Calendar.Builder().setDate(2019, 2, 1).build().getTime());
      assertTrue("La comparaison devrait retourner une égalité",
            datePeriode1.compareTo(datePeriode2) == 0);
      assertTrue("La comparaison de deux périodes sans date devrait retourner une égalité",
            new DatePeriod().compareTo(new DatePeriod()) == 0);
  }

  @Test
  public void should_comparaison_retourne_positif_quand_period1_apres_period2() {
      // Définition des périodes nécessaires pour les tests
      DatePeriod datePeriodeReference = new DatePeriod(
            new Calendar.Builder().setDate(2019, 1, 1).build().getTime(),
            new Calendar.Builder().setDate(2019, 2, 1).build().getTime());
      DatePeriod datePeriodeAvantSansChevauchement = new DatePeriod(
            new Calendar.Builder().setDate(2018, 12, 20).build().getTime(),
            new Calendar.Builder().setDate(2018, 12, 30).build().getTime());
      DatePeriod datePeriodeAvantAvecChevauchement = new DatePeriod(
            new Calendar.Builder().setDate(2018, 12, 20).build().getTime(),
            new Calendar.Builder().setDate(2019, 1, 15).build().getTime());
      DatePeriod datePeriodeAvecDateDebutIdentiqueEtDateFinAvant = new DatePeriod(
            new Calendar.Builder().setDate(2019, 1, 1).build().getTime(),
            new Calendar.Builder().setDate(2019, 1, 10).build().getTime());
      DatePeriod endDateNull = new DatePeriod();
      endDateNull.setStart(new Calendar.Builder().setDate(2019, 1, 1).build().getTime());
      DatePeriod startDateNull = new DatePeriod();
      startDateNull.setEnd(new Calendar.Builder().setDate(2019, 2, 1).build().getTime());
      // Phase de tests
      assertTrue("datePeriodeReference devrait se trouver après datePeriodeAvantSansChevauchement",
            datePeriodeReference.compareTo(datePeriodeAvantSansChevauchement) == 1);
      assertTrue("datePeriodeReference devrait se trouver après datePeriodeAvantAvecChevauchement ",
            datePeriodeReference.compareTo(datePeriodeAvantAvecChevauchement) == 1);
      assertTrue(
            "datePeriodeReference devrait se trouver après datePeriodeAvecDateDebutIdentiqueEtDateFinAvant ",
            datePeriodeReference.compareTo(datePeriodeAvecDateDebutIdentiqueEtDateFinAvant) == 1);
      assertTrue("datePeriodeReference devrait se trouver après startDateNull",
            datePeriodeReference.compareTo(startDateNull) == 1);
      assertTrue("endDateNull devrait se trouver après datePeriodeReference",
            endDateNull.compareTo(datePeriodeReference) == 1);
  }

  @Test
  public void should_comparaison_retourne_negatif_quand_period1_avant_period2() {
      // Définition des périodes nécessaires pour les tests
      DatePeriod datePeriodeReference = new DatePeriod(
            new Calendar.Builder().setDate(2019, 1, 1).build().getTime(),
            new Calendar.Builder().setDate(2019, 2, 1).build().getTime());
      DatePeriod datePeriodeCompriseDansDateRef = new DatePeriod(
            new Calendar.Builder().setDate(2019, 1, 5).build().getTime(),
            new Calendar.Builder().setDate(2019, 1, 10).build().getTime());
      DatePeriod datePeriodeApresSansChevauchement = new DatePeriod(
            new Calendar.Builder().setDate(2019, 2, 5).build().getTime(),
            new Calendar.Builder().setDate(2019, 2, 20).build().getTime());
      DatePeriod datePeriodeApresAvecChevauchement = new DatePeriod(
            new Calendar.Builder().setDate(2019, 1, 20).build().getTime(),
            new Calendar.Builder().setDate(2019, 2, 20).build().getTime());
      DatePeriod endDateNull = new DatePeriod();
      endDateNull.setStart(new Calendar.Builder().setDate(2019, 1, 1).build().getTime());
      DatePeriod startDateNull = new DatePeriod();
      startDateNull.setEnd(new Calendar.Builder().setDate(2019, 2, 1).build().getTime());
      // Phase de tests
      assertTrue("datePeriodeReference devrait se trouver avant datePeriodeCompriseDansDateRef ",
            datePeriodeReference.compareTo(datePeriodeCompriseDansDateRef) == -1);
      assertTrue("datePeriodeReference devrait se trouver avant datePeriodeApresSansChevauchement ",
            datePeriodeReference.compareTo(datePeriodeApresSansChevauchement) == -1);
      assertTrue("datePeriodeReference devrait se trouver avant datePeriodeApresAvecChevauchement ",
            datePeriodeReference.compareTo(datePeriodeApresAvecChevauchement) == -1);
      assertTrue("datePeriodeReference devrait se trouver après endDateNull ",
            datePeriodeReference.compareTo(endDateNull) == -1);
      assertTrue("startDateNull devrait se trouver après datePeriodeReference",
            startDateNull.compareTo(datePeriodeReference) == -1);
  }

  @Test
  public void should_comparaison_retourne_negatif_quand_period2_null() {
      DatePeriod datePeriodeReference = new DatePeriod(
            new Calendar.Builder().setDate(2019, 1, 1).build().getTime(),
            new Calendar.Builder().setDate(2019, 2, 1).build().getTime());
      assertTrue("datePeriodeReference devrait se trouver après une période null",
            datePeriodeReference.compareTo(null) == -1);
  }

}
