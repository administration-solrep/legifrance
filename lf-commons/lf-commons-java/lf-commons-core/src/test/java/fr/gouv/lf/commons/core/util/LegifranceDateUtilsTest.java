package fr.gouv.lf.commons.core.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import org.apache.commons.lang3.StringUtils;
import org.junit.Before;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.commons.core.DatePeriod;

/**
 * Classe de tests pour l'utilitaire {@link LegifranceDateUtils}.
 *
 * @author Sopra-Steria.
 */
public class LegifranceDateUtilsTest {
  private static final Logger LOGGER = LoggerFactory.getLogger(LegifranceDateUtilsTest.class);
  private static final String FORMAT_EEEE_DD_MMMM_YYYY = "EEEE dd MMMM yyyy";
  private static final String FORMAT_DD_MMMM_YYYY = "dd MMMM yyyy";
  private static final String FORMAT_DD_MM_YYYY = "dd MM yyyy";

  private Date genericDate;
  private Date startDate1;
  private Date startDate2;
  private Date endDate1;
  private Date endDate2;

  @Before
  public void setUp() {
    this.genericDate = createDateFromString("14/11/2012");
    this.startDate1 = createDateFromString("31/12/2012");
    this.startDate2 = createDateFromString("15/07/2011");
    this.endDate1 = createDateFromString("31/12/2019");
    this.endDate2 = createDateFromString("28/03/2023");
  }

  @Test
  public void testGetNullValue() {
    Date date = LegifranceDateUtils.getNullValue();
    assertNotNull("La date générée est nulle.", date);
    assertEquals(2999, extractElementOfDate(date, Calendar.YEAR));
    assertEquals(0, extractElementOfDate(date, Calendar.MONTH));
    assertEquals(1, extractElementOfDate(date, Calendar.DAY_OF_MONTH));
  }

  @Test
  public void testGetUndefinedValue() {
    Date date = LegifranceDateUtils.getUndefinedValue();
    assertNotNull("La date générée est nulle.", date);
    assertEquals(2222, extractElementOfDate(date, Calendar.YEAR));
    assertEquals(1, extractElementOfDate(date, Calendar.MONTH));
    assertEquals(22, extractElementOfDate(date, Calendar.DAY_OF_MONTH));
  }

  @Test
  public void testGetFirstValue() {
    Date date = LegifranceDateUtils.getFirstValue();
    assertNotNull("La date générée est nulle.", date);
    assertEquals(1, extractElementOfDate(date, Calendar.YEAR));
    assertEquals(0, extractElementOfDate(date, Calendar.MONTH));
    assertEquals(1, extractElementOfDate(date, Calendar.DAY_OF_MONTH));
  }

  @Test
  public void testNullIfNullValue() {
    Date date = LegifranceDateUtils.nullIfNullValue(this.genericDate);
    assertNotNull("La date générée est nulle.", date);
    assertEquals(2012, extractElementOfDate(date, Calendar.YEAR));
    assertEquals(10, extractElementOfDate(date, Calendar.MONTH));
    assertEquals(14, extractElementOfDate(date, Calendar.DAY_OF_MONTH));
    Date dateNull = LegifranceDateUtils.nullIfNullValue(null);
    assertNull(dateNull);
  }

  @Test
  public void testNullIfNullValue_WithSpecificDate() throws ParseException {
    DateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    Date calculatedDate = sdf.parse("2999-01-01");
    Date date = LegifranceDateUtils.nullIfNullValue(calculatedDate);
    assertNull(date);
  }

  @Test
  public void testAsDate() {
    Date date = LegifranceDateUtils.asDate("2012-11-14");
    assertNotNull("La date générée est nulle.", date);
    assertEquals(2012, extractElementOfDate(date, Calendar.YEAR));
    assertEquals(10, extractElementOfDate(date, Calendar.MONTH));
    assertEquals(14, extractElementOfDate(date, Calendar.DAY_OF_MONTH));
  }

  @Test
  public void testAsDateWithFormats() throws ParseException {
    List<String> formats = new ArrayList<>();
    formats.add(FORMAT_DD_MM_YYYY);
    Date date = LegifranceDateUtils.asDate("22 08 2019", formats);
    assertNotNull("La date générée est nulle.", date);
    assertEquals(2019, extractElementOfDate(date, Calendar.YEAR));
    assertEquals(7, extractElementOfDate(date, Calendar.MONTH));
    assertEquals(22, extractElementOfDate(date, Calendar.DAY_OF_MONTH));
  }

  @Test(expected = IllegalStateException.class)
  public void testAsDateWithFormats_withParseException() throws ParseException {
    List<String> formats = new ArrayList<>();
    formats.add("fakeFormat");
    Date date = LegifranceDateUtils.asDate("22 08 2019", formats);
    assertNull("La date générée n'est pas nulle.", date);
  }

  @Test
  public void testAsDateWithFormatsSdf() throws ParseException {
    List<String> formats = new ArrayList<>();
    formats.add(FORMAT_DD_MM_YYYY);
    Date date = LegifranceDateUtils.asDate("22 08 2019", formats);
    assertNotNull("La date générée est nulle.", date);
    assertEquals(2019, extractElementOfDate(date, Calendar.YEAR));
    assertEquals(7, extractElementOfDate(date, Calendar.MONTH));
    assertEquals(22, extractElementOfDate(date, Calendar.DAY_OF_MONTH));
  }

  @Test
  public void testAsDateWithFormats_withIllegalStateException() throws ParseException {
    Date date = LegifranceDateUtils.asDate("22 08 2019", FORMAT_DD_MMMM_YYYY);
    assertNull("La date générée est nulle.", date);
  }

  @Test
  public void testGetYear() {
    int year = LegifranceDateUtils.getYear(this.genericDate);
    assertNotNull("L'année calculée est nulle.", year);
    assertEquals(2012, year);
  }

  @Test
  public void testAsCalendar() {
    Calendar calendar = LegifranceDateUtils.asCalendar(this.genericDate);
    assertNotNull("Le calendar généré est nul.", calendar);
  }

  @Test
  public void testAsCalendar_WithNullDate() {
    Date date = null;
    Calendar calendar = LegifranceDateUtils.asCalendar(date);
    assertNull("Le calendar généré n'est pas nul.", calendar);
  }

  @Test
  public void testAsCalendar_withStrDate() {
    Calendar calendar = LegifranceDateUtils.asCalendar("2019-08-21");
    assertNotNull("Le calendar généré est nul.", calendar);
  }

  @Test
  public void testAsCalendar_WithFormats() throws ParseException {
    List<String> formats = new ArrayList<>();
    formats.add(FORMAT_DD_MM_YYYY);
    Calendar calendar = LegifranceDateUtils.asCalendar("2019 08 21", formats);
    assertNotNull("Le calendar généré est nul.", calendar);
  }

  @Test
  public void testCalendarWithDateAsLong() throws ParseException {
    SimpleDateFormat sdf1 = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    SimpleDateFormat sdf2 = new SimpleDateFormat("ddMMyyyyHHmm");
    Date date = sdf1.parse("02/11/2012 23:11");
    String dateStr = sdf2.format(date);
    long dateAsLong = Long.parseLong(dateStr);
    Calendar calendar = LegifranceDateUtils.asCalendar(dateAsLong);
    assertNotNull("Le calendar généré est nul.", calendar);
  }

  @Test
  public void testAsDateWithCalendar() {
    Calendar calendar = Calendar.getInstance();
    calendar.setTime(this.genericDate);
    Date date = LegifranceDateUtils.asDate(calendar);
    assertEquals(2012, extractElementOfDate(date, Calendar.YEAR));
    assertEquals(10, extractElementOfDate(date, Calendar.MONTH));
    assertEquals(14, extractElementOfDate(date, Calendar.DAY_OF_MONTH));
  }

  @Test
  public void testAsDateWithCalendar_WithNullCalendar() {
    Calendar calendar = null;
    Date date = LegifranceDateUtils.asDate(calendar);
    assertNull("La date générée n'est pas nulle.", date);
  }

  @Test
  public void testAsSQLDate() {
    Calendar calendar = Calendar.getInstance();
    calendar.setTime(this.genericDate);
    Date date = LegifranceDateUtils.asSQLDate(calendar);
    assertEquals(2012, extractElementOfDate(date, Calendar.YEAR));
    assertEquals(10, extractElementOfDate(date, Calendar.MONTH));
    assertEquals(14, extractElementOfDate(date, Calendar.DAY_OF_MONTH));
  }

  @Test
  public void testAsSQLDate_WithNullCalendar() {
    Calendar calendar = null;
    Date date = LegifranceDateUtils.asSQLDate(calendar);
    assertNull("La date générée n'est pas nulle.", date);
  }

  @Test
  public void testGetDateWithCalendar() {
    Calendar calendar = Calendar.getInstance();
    calendar.setTime(this.genericDate);
    String dateStr = LegifranceDateUtils.getDate(calendar);
    assertTrue("La date générée est nulle ou vide.", StringUtils.isNotBlank(dateStr));
    assertEquals("14/11/2012", dateStr);
  }

  @Test
  public void testGetDateWithCalendarAndFormat() {
    Calendar calendar = Calendar.getInstance();
    calendar.setTime(this.genericDate);
    String dateStr = LegifranceDateUtils.getDate(calendar, FORMAT_DD_MM_YYYY);
    assertTrue("La date générée est nulle ou vide.", StringUtils.isNotBlank(dateStr));
    assertEquals("14 11 2012", dateStr);
  }

  @Test
  public void testGetDate_WithDate() {
    Date calculatedDate = this.genericDate;
    String dateStr = LegifranceDateUtils.getDate(calculatedDate);
    assertTrue("La date générée est nulle ou vide.", StringUtils.isNotBlank(dateStr));
  }

  @Test
  public void testGetDate_WithNullDate() {
    Date calculatedDate = null;
    String dateStr = LegifranceDateUtils.getDate(calculatedDate);
    assertTrue("La date générée n'est pas nulle ou vide.", StringUtils.isBlank(dateStr));
  }

  @Test
  public void testGetDate_WithDateAndFormat() {
    Date calculatedDate = this.genericDate;
    String dateStr = LegifranceDateUtils.getDate(calculatedDate, FORMAT_DD_MM_YYYY);
    assertTrue("La date générée est nulle ou vide.", StringUtils.isNotBlank(dateStr));
    assertEquals("14 11 2012", dateStr);
  }

  @Test
  public void testGetDate_WithNullDateAndFormat() {
    Date calculatedDate = null;
    String dateStr = LegifranceDateUtils.getDate(calculatedDate, FORMAT_DD_MM_YYYY);
    assertTrue("La date générée n'est pas vide.", StringUtils.isBlank(dateStr));
  }

  @Test
  public void testGetLongFrenchDate_WithDate() {
    Date calculatedDate = this.genericDate;
    String dateStr = LegifranceDateUtils.getLongFrenchDate(calculatedDate);
    assertTrue("La date générée est nulle ou vide.", StringUtils.isNotBlank(dateStr));
    assertEquals("14 novembre 2012", dateStr);
  }

  @Test
  public void testGetLongFrenchDate_WithNullDate() {
    Date calculatedDate = null;
    String dateStr = LegifranceDateUtils.getLongFrenchDate(calculatedDate);
    assertTrue("La date générée en'est pas vide.", StringUtils.isBlank(dateStr));
  }

  @Test
  public void testAsDateWithDateAndSimpleDateFormat() {
    String dateStr = "2012-11-14";
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.FRANCE);
    String dateStrComputed = LegifranceDateUtils.asDate(dateStr, sdf);
    assertTrue("La date générée est nulle ou vide.", StringUtils.isNotBlank(dateStrComputed));
  }

  @Test
  public void testAsDateWithDateAndSimpleDateFormat_WthNullDate() {
    String dateStr = "";
    SimpleDateFormat sdf = new SimpleDateFormat(FORMAT_DD_MM_YYYY, Locale.FRANCE);
    String dateStrComputed = LegifranceDateUtils.asDate(dateStr, sdf);
    assertTrue("La date générée n'est pas nulle.", StringUtils.isBlank(dateStrComputed));
  }

  @Test
  public void testGetCurrentDate() {
    String dateStr = LegifranceDateUtils.getCurrentDate();
    assertTrue("La date générée est nulle ou vide.", StringUtils.isNotBlank(dateStr));
  }

  @Test
  public void testGetCurrentDateWithFormat() {
    String dateStr = LegifranceDateUtils.getCurrentDate(FORMAT_DD_MM_YYYY);
    assertTrue("La date générée est nulle ou vide.", StringUtils.isNotBlank(dateStr));
  }

  @Test
  public void testGetDateOfBirth() {
    String dateStr = LegifranceDateUtils.getDateOfBirth(2);
    assertTrue("La date générée est nulle ou vide.", StringUtils.isNotBlank(dateStr));
  }

  @Test
  public void testGetDateOfBirthWithStrAge() {
    String dateStr = LegifranceDateUtils.getDateOfBirth("2");
    assertTrue("La date générée est nulle ou vide.", StringUtils.isNotBlank(dateStr));
  }

  @Test
  public void testGetLastDayOfAge() {
    String dateStr = LegifranceDateUtils.getLastDayOfAge(6);
    assertTrue("La date générée est nulle ou vide.", StringUtils.isNotBlank(dateStr));
  }

  @Test
  public void testGetLastDayOfAgeWithStrAge() {
    String dateStr = LegifranceDateUtils.getLastDayOfAge("6");
    assertTrue("La date générée est nulle ou vide.", StringUtils.isNotBlank(dateStr));
  }

  @Test
  public void testGetAge() throws ParseException {
    Date startDate = createDateFromString("14/11/2012");
    Date endDate = createDateFromString("30/09/2019");
    String ageStr = LegifranceDateUtils.getAge(startDate, endDate);
    assertTrue("L'âge généré est nul ou vide.", StringUtils.isNotBlank(ageStr));
    assertFalse("L'âge généré vaut 0.", Integer.valueOf(ageStr).equals(0));
  }

  @Test
  public void testGetAge_WithNullEndDate() throws ParseException {
    Date startDate = createDateFromString("14/11/2012");
    Date endDate = null;
    String ageStr = LegifranceDateUtils.getAge(startDate, endDate);
    assertTrue("L'âge généré est nul ou vide.", StringUtils.isNotBlank(ageStr));
    assertFalse("L'âge généré vaut 0.", Integer.valueOf(ageStr).equals(0));
  }

  @Test
  public void testGetAgeWithNullStartDate() throws ParseException {
    Date startDate = null;
    Date endDate = createDateFromString("30/09/2019");
    String ageStr = LegifranceDateUtils.getAge(startDate, endDate);
    assertEquals("?", ageStr);
  }

  @Test
  public void testGetAgeAtDate() throws ParseException {
    Date otherDate = new Date();
    Date startDate = createDateFromString("10/08/2016");
    int age = LegifranceDateUtils.getAgeAtDate(startDate, otherDate);
    assertTrue("L'âge généré vaut 0.", age != 0);
  }

  @Test
  public void testGetJsCurrentDate() {
    String dateStr = LegifranceDateUtils.getJsCurrentDate();
    assertTrue("La date générée est nulle ou vide.", StringUtils.isNotBlank(dateStr));
  }

  @Test
  public void testGetFirstDate() {
    String dateStr = LegifranceDateUtils.getFirstDate("2017-06-05");
    assertTrue("La date générée est nulle ou vide.", StringUtils.isNotBlank(dateStr));
  }

  @Test
  public void testGetFirstDateWithWrongTimeline() {
    String dateStr = LegifranceDateUtils.getFirstDate("2017/06/05");
    assertNull("La date générée est nulle ou vide.", dateStr);
  }

  @Test
  public void testGetLastDate() {
    String dateStr = LegifranceDateUtils.getLastDate("2019-09-30");
    assertTrue("La date générée est nulle ou vide.", StringUtils.isNotBlank(dateStr));
  }

  @Test
  public void testGetLastDateWithWrongTimeline() {
    String dateStr = LegifranceDateUtils.getLastDate("test");
    assertNull("La date générée est nulle ou vide.", dateStr);
  }

  @Test
  public void testDaysBetween() throws ParseException {
    Calendar calendarStartDate = Calendar.getInstance();
    calendarStartDate.setTime(this.genericDate);
    Date endDate = createDateFromString("30/09/2019");
    Calendar calendarEndDate = Calendar.getInstance();
    calendarEndDate.setTime(endDate);
    long numberOfDays = LegifranceDateUtils.daysBetween(calendarStartDate, calendarEndDate);
    assertTrue("Le nombre de jours vaut 0.", numberOfDays != 0L);
    assertEquals(2510, numberOfDays);
  }

  @Test
  public void testDaysBetween_WithWrongDates() throws ParseException {
    Calendar calendarStartDate = Calendar.getInstance();
    Date startDate = createDateFromString("30/10/2019");
    calendarStartDate.setTime(startDate);
    Date endDate = createDateFromString("30/09/2019");
    Calendar calendarEndDate = Calendar.getInstance();
    calendarEndDate.setTime(endDate);
    long numberOfDays = LegifranceDateUtils.daysBetween(calendarStartDate, calendarEndDate);
    assertEquals(30, numberOfDays);
  }

  @Test
  public void testFormatWithFrLocale_FORMAT_EEEE_DD_MMMM_YYYY() {
    String dateStr = LegifranceDateUtils.formatWithFrLocale(this.genericDate, FORMAT_EEEE_DD_MMMM_YYYY);
    assertTrue("La date générée est nulle ou vide.", StringUtils.isNotBlank(dateStr));
    assertEquals("mercredi 14 novembre 2012", dateStr);
  }

  @Test
  public void testHasIntersection() throws ParseException {
    Calendar cstart1 = Calendar.getInstance();
    cstart1.setTime(this.startDate1);
    Calendar cstart2 = Calendar.getInstance();
    cstart2.setTime(this.startDate2);
    Calendar cend1 = Calendar.getInstance();
    cend1.setTime(this.endDate1);
    Calendar cend2 = Calendar.getInstance();
    cend2.setTime(this.endDate2);

    boolean hasIntersection = LegifranceDateUtils.hasIntersection(cstart1, cend1, cstart2, cend2);
    assertTrue("Aucune(s) intersection(s) trouvée(s).", hasIntersection);
  }

  @Test
  public void testHasIntersection_WithWrongDate1() throws ParseException {
    Calendar cstart1 = Calendar.getInstance();
    cstart1.setTime(this.startDate1);
    Calendar cstart2 = Calendar.getInstance();
    cstart2.setTime(this.startDate2);
    Calendar cend1 = Calendar.getInstance();
    cend1.setTime(this.endDate1);
    Calendar cend2 = Calendar.getInstance();
    cend2.setTime(this.endDate2);

    boolean hasIntersection = LegifranceDateUtils.hasIntersection(cstart1, null, cstart2, cend2);
    assertTrue("Aucune(s) intersection(s) trouvée(s).", hasIntersection);
  }

  @Test
  public void testHasIntersection_WithWrongDate3() throws ParseException {
    Calendar cstart1 = Calendar.getInstance();
    cstart1.setTime(this.startDate1);
    Calendar cstart2 = Calendar.getInstance();
    cstart2.setTime(this.startDate2);
    Calendar cend1 = Calendar.getInstance();
    cend1.setTime(this.endDate1);
    Calendar cend2 = Calendar.getInstance();
    cend2.setTime(this.endDate2);

    boolean hasIntersection = LegifranceDateUtils.hasIntersection(cstart1, cend1, cstart2, null);
    assertTrue("Aucune(s) intersection(s) trouvée(s).", hasIntersection);
  }

  @Test
  public void testHasIntersectionWithEndCalendarNulls() throws ParseException {
    Date date1 = createDateFromString("31/12/2001");
    Calendar calendarStartDate1 = Calendar.getInstance();
    calendarStartDate1.setTime(date1);
    Date date2 = createDateFromString("15/07/2011");
    Calendar calendarStartDate2 = Calendar.getInstance();
    calendarStartDate2.setTime(date2);
    Calendar calendarEndDate1 = null;
    Calendar calendarEndDate2 = null;

    boolean hasIntersection = LegifranceDateUtils.hasIntersection(calendarStartDate1, calendarEndDate1,
        calendarStartDate2, calendarEndDate2);
    assertTrue("Aucune(s) intersection(s) trouvée(s).", hasIntersection);
  }

  @Test
  public void testHasIntersectionWithDate() throws ParseException {
    DatePeriod dp1 = new DatePeriod();
    DatePeriod dp2 = new DatePeriod();
    Date date1 = createDateFromString("31/12/2001");
    Date date2 = createDateFromString("31/12/2019");
    Date date3 = createDateFromString("15/07/2011");
    Date date4 = createDateFromString("28/03/2023");
    dp1.setStart(date1);
    dp1.setEnd(date2);
    dp2.setStart(date3);
    dp2.setEnd(date4);

    boolean hasIntersection = LegifranceDateUtils.hasIntersection(dp1, dp2);
    assertTrue("Aucune(s) intersection(s) trouvée(s).", hasIntersection);
  }

  @Test
  public void testIsDateBetween() throws ParseException {
    Date date1 = createDateFromString("31/12/2001");
    Date date2 = createDateFromString("31/12/2019");
    Date date3 = createDateFromString("15/07/2011");

    boolean isDateBetween = LegifranceDateUtils.isDateBeetween(date3, date1, date2);
    assertTrue("La troisième date n'est pas comprise dans l'intervalle définie.", isDateBetween);
  }

  @Test
  public void testIsDateBetween_WithDatesNull() throws ParseException {
    Date date2 = createDateFromString("31/12/2019");
    Date date3 = createDateFromString("15/07/2011");

    boolean isDateBetweenDateDebutNull = LegifranceDateUtils.isDateBeetween(date3, null, date2);
    assertFalse("La date de début n'est pas nulle.", isDateBetweenDateDebutNull);
    boolean isDateBetweenDateFinNull = LegifranceDateUtils.isDateBeetween(date3, date2, null);
    assertFalse("La date de fin n'est pas nulle.", isDateBetweenDateFinNull);
  }

  @Test
  public void testIsDateBetweenWithSameDays() throws ParseException {
    Date date1 = createDateFromString("31/12/2001");
    Date date2 = createDateFromString("31/12/2019");
    Date date3 = createDateFromString("2999/01/01");

    boolean isDateBetweenDateDebutSameAsOther = LegifranceDateUtils.isDateBeetween(date1, date1, date2);
    assertTrue(isDateBetweenDateDebutSameAsOther);
    boolean isDateBetweenDateFinSameAsOther = LegifranceDateUtils.isDateBeetween(date2, date1, date2);
    assertTrue(isDateBetweenDateFinSameAsOther);
    boolean isDateBetweenWithBigDate = LegifranceDateUtils.isDateBeetween(date2, date1, date3);
    assertFalse(isDateBetweenWithBigDate);
  }

  @Test
  public void testIsDateBetweenExcludedEnd() throws ParseException {
    Date date1 = createDateFromString("31/12/2001");
    Date date2 = createDateFromString("31/12/2019");
    Date date3 = createDateFromString("15/07/2011");
    Date date4 = createDateFromString("2999/01/01");

    boolean isDateBeetweenExcludeEnd = LegifranceDateUtils.isDateBeetweenExcludeEnd(date3, date1, date2);
    assertTrue(isDateBeetweenExcludeEnd);
    boolean isDateBeetweenExcludeEndWithBigDate = LegifranceDateUtils.isDateBeetweenExcludeEnd(date3, date1, date4);
    assertFalse(isDateBeetweenExcludeEndWithBigDate);
  }

  @Test
  public void testIsDateBetweenExcludedEnd_WithNullDates() throws ParseException {
    Date date = createDateFromString("31/12/2001");
    boolean isDateBeetweenExcludeEnd = LegifranceDateUtils.isDateBeetweenExcludeEnd(date, null, null);
    assertFalse(isDateBeetweenExcludeEnd);
  }

  @Test
  public void testIsDateBetweenExcludedEnd_withSameDates() throws ParseException {
    Date date1 = createDateFromString("31/12/2001");
    Date date2 = createDateFromString("31/12/2019");

    boolean resultWithDateDebutSameAsOtherDate = LegifranceDateUtils.isDateBeetweenExcludeEnd(date1, date1, date2);
    assertTrue(resultWithDateDebutSameAsOtherDate);
    boolean resultWithDateFinSameAsOtherDate = LegifranceDateUtils.isDateBeetweenExcludeEnd(date2, date1, date2);
    assertFalse(resultWithDateFinSameAsOtherDate);
  }

  @Test
  public void testFormatDate() {
    String dateStr = LegifranceDateUtils.formatDate(this.genericDate);
    assertTrue("La date générée est nulle ou vide.", StringUtils.isNotBlank(dateStr));
    assertEquals("2012-11-14", dateStr);
  }

  @Test
  public void testFormatDateWithLocale() {
    String dateStr = LegifranceDateUtils.formatDate(this.genericDate, FORMAT_DD_MM_YYYY);
    assertTrue("La date générée est nulle ou vide.", StringUtils.isNotBlank(dateStr));
    assertEquals("14 11 2012", dateStr);
  }

  @Test
  public void testFormatWithFrLocale_FORMAT_DD_MMMM_YYYY() {
    String dateStr = LegifranceDateUtils.formatWithFrLocale(this.genericDate, FORMAT_DD_MMMM_YYYY);
    assertTrue("La date générée est nulle ou vide.", StringUtils.isNotBlank(dateStr));
    assertEquals("14 novembre 2012", dateStr);
  }

  @Test
  public void testListYearsBetween() throws ParseException {
    Date date1 = createDateFromString("31/12/2001");
    Date date2 = createDateFromString("31/12/2019");
    List<Integer> years = LegifranceDateUtils.listYearsBetween(date1, date2);
    assertTrue("La liste d'années est vide.", !years.isEmpty());
    assertEquals(19, years.size());
  }

  @Test
  public void testListYearsBetween_WithReversedDates() throws ParseException {
    Date date1 = createDateFromString("31/12/2001");
    Date date2 = createDateFromString("31/12/2019");
    List<Integer> years = LegifranceDateUtils.listYearsBetween(date2, date1);
    assertTrue("La liste d'années est vide.", years.isEmpty());
  }

  @Test
  public void testManageNullDate() {
    Date date = LegifranceDateUtils.manageNullDate(this.genericDate);
    assertNotNull("La date générée est nulle ou vide.", date);
    assertEquals(2012, extractElementOfDate(date, Calendar.YEAR));
    assertEquals(10, extractElementOfDate(date, Calendar.MONTH));
    assertEquals(14, extractElementOfDate(date, Calendar.DAY_OF_MONTH));
  }

  @Test
  public void testManageNullDate_WithFutureDate() {
    Date computedDate = LegifranceDateUtils.asDate("2300-01-01");
    Date date = LegifranceDateUtils.manageNullDate(computedDate);
    assertNull("La date générée n'est pas nulle.", date);
  }

  @Test
  public void testManageNullDate_WithNullDate() {
    Date date = LegifranceDateUtils.manageNullDate(null);
    assertNull("La date générée n'est pas nulle.", date);
  }

  @Test
  public void testFormatWithFrLocale_DateNull() {
    String dateStr = LegifranceDateUtils.formatWithFrLocale(null, FORMAT_EEEE_DD_MMMM_YYYY);
    assertTrue("La date générée n'est pas nulle ou vide.", StringUtils.isBlank(dateStr));
  }

  @Test
  public void testFormatWithFrLocale_DateFormatNull() {
    String dateStr = LegifranceDateUtils.formatWithFrLocale(this.genericDate, null);
    assertTrue("La date générée n'est pas nulle ou vide.", StringUtils.isBlank(dateStr));
  }

  @Test
  public void testIsDateOfTheDay() {
    assertTrue("La date proposée ne correspond pas à la date du jour.",
        LegifranceDateUtils.isDateOfTheDay(createDateFromString(new SimpleDateFormat("dd/MM/yyyy").format(new Date()))));
    assertFalse("La date proposée correspond à la date du jour.",
        LegifranceDateUtils.isDateOfTheDay(createDateFromString("11/08/2020")));
  }

  /**
   * Méthode permettant de créer un objet Date.
   *
   * @param dateAsString
   * @return
   */
  private Date createDateFromString(String dateAsString) {
    DateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
    Date date = new Date();
    if (!StringUtils.isEmpty(dateAsString)) {
      try {
        date = sdf.parse(dateAsString);
      } catch (ParseException e) {
        LOGGER.error("Une erreur est survenue lors de la création de la date : " + e);
      }
    }
    return date;
  }

  /**
   * Méthode permettant d'extraire un élément d'une date (année, mois ou jour).
   *
   * @param date Date cible.
   * @param type Indice de l'instance {@code Calendar}.
   * @return Element d'une date cible.
   */
  private int extractElementOfDate(Date date, int type) {
    int indice = 0;
    if (date != null && type != 0) {
      Calendar calendar = Calendar.getInstance();
      calendar.setTime(date);
      indice = calendar.get(type);
    }
    return indice;
  }

}
