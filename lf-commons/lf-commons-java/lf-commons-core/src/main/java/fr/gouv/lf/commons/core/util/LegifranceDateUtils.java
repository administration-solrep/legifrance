package fr.gouv.lf.commons.core.util;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.base.MoreObjects;
import com.google.common.collect.ImmutableList;

import fr.gouv.lf.commons.core.DatePeriod;

/**
 * Classe utilitaire pour la manipulation des dates
 *
 * @author lsettouti, 10/12/2012
 */
public class LegifranceDateUtils extends DateUtils {

  private static final Logger LOGGER = LoggerFactory.getLogger(LegifranceDateUtils.class);

  public static final String DATES_TIMEZONE = "UTC";
  public static final String DEFAULT_FORMAT = "yyyy-MM-dd";
  /* Exemple de date :
  "datePublication": "2999-01-01T00:00:00.000+0000",
  "dateIndexation": "2021-03-25T16:49:47.707+0000"
   */
  public static final String EXTENDED_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";
  public static final String DISPLAY_FORMAT = "dd/MM/yyyy";
  public static final String INDEX_FORMAT = "yyyyMMdd-HHmmss";
  public static final String VERSION_FORMAT = "dd MMMM yyyy";

  public static final String DATE_RANGE_SEPARATOR = " > ";
  public static final String DATE_RANGE_SEPARATOR_TRIM = StringUtils.trim(DATE_RANGE_SEPARATOR);

  private LegifranceDateUtils() {
      super();
  }

  /**
   * Return NULL_VALUE (2999-01-01)
   *
   * @return
   */
  public static Date getNullValue() {
      return LegifranceDateUtils.asDate("2999-01-01");
  }

  public static Date getUndefinedValue() {
      return LegifranceDateUtils.asDate("2222-02-22");
  }

  /**
   * Return FIRST_VALUE (0001-01-01)
   *
   * @return
   */
  public static Date getFirstValue() {
      return LegifranceDateUtils.asDate("0001-01-01");
  }

  public static Date nullIfNullValue(Date date) {
      if (getNullValue().equals(date)) {
        return null;
      }
      return date;
  }

  /**
   * Converts a String to an instance of java.util.Date
   *
   * @param sDate
   * @return
   */
  public static java.util.Date asDate(String sDate) {
      return asDate(sDate, DEFAULT_FORMAT);
  }

  /**
   * Converts a String to an instance of java.util.Date
   *
   * @param sDate
   * @return
   */
  public static java.util.Date asDate(SimpleDateFormat formatter, String sDate) {
      return asDate(sDate, DEFAULT_FORMAT,formatter);
  }

  /**
   *
   * @param sDate
   * @param formats
   * @return
   * @throws ParseException
   */
  public static java.util.Date asDate(String sDate, List<String> formats) throws ParseException {
      Date date = null;
      for (String format : formats) {
        date = asDate(sDate, format);
        if (date != null) {
            return date;
        }
      }

      // Unable to parse
      throw new ParseException(
            "Exception lors de la conversion d'une chaine de caractère en date. Chaine : " + sDate
                  + ". Formats : " + StringUtils.join(formats, ", "),
            0);
  }

  /**
   * Converts a String to an instance of java.util.Date with the specified format
   *
   * @param sDate
   * @param format
   * @return
   */
  public static java.util.Date asDate(String sDate, String format) {
      Date d = null;
      try {
        SimpleDateFormat formatter = new SimpleDateFormat(format);
        ParsePosition pos = new ParsePosition(0);
        d = formatter.parse(sDate, pos);
      } catch (RuntimeException e) {
        throw new IllegalStateException(
              "Exception lors de la conversion d'une chaine de caractère en date. Format utilisé : "
                    + format + " pour une date valant : " + sDate,
              e);
      }
      return d;
  }


  /**
   * Converts a String to an instance of java.util.Date with the specified format
   *
   * @param sDate
   * @param format
   * @return
   */
  public static java.util.Date asDate(String sDate, String format, SimpleDateFormat formatter) {
      Date d = null;
      try {
        ParsePosition pos = new ParsePosition(0);
        d = formatter.parse(sDate, pos);
      } catch (RuntimeException e) {
        throw new IllegalStateException(
              "Exception lors de la conversion d'une chaine de caractère en date. Format utilisé : "
                    + format + " pour une date valant : " + sDate,
              e);
      }
      return d;
  }

  /**
   * Return la valeur année
   *
   * @param date
   *           une date
   * @return année_date
   */
  public static final int getYear(java.util.Date date) {
      Calendar myCalendar = Calendar.getInstance();
      myCalendar.setTime(date);
      return myCalendar.get(Calendar.YEAR);
  }

  /**
   * Converts a java.util.Date into an instance of Calendar
   *
   * @param date
   *           Instance of java.util.Date or a null reference
   * @return Calendar instance whose value is based upon the value in the date parameter. If the
   *         date parameter is null then this method will simply return null.
   */
  public static Calendar asCalendar(java.util.Date date) {
      if (date == null) {
        return null;
      } else {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(date.getTime());
        return c;
      }
  }

  /**
   * Converts a String into an instance of Calendar
   *
   * @param sDate
   *           Instance of java.util.Date or a null reference
   * @return Calendar instance whose value is based upon the value in the date parameter. If the
   *         date parameter is null then this method will simply return null.
   */
  public static Calendar asCalendar(String sDate) {

      Date d = asDate(sDate);

      return asCalendar(d);
  }

  /**
   * Converts a String into an instance of Calendar with the specified formats
   *
   * @param sDate
   *           Instance of java.util.Date or a null reference
   * @param formats
   *           Formats for date parsing
   * @return Calendar instance whose value is based upon the value in the date parameter. If the
   *         date parameter is null then this method will simply return null.
   * @throws ParseException
   */
  public static Calendar asCalendar(String sDate, List<String> formats) throws ParseException {

      Date d = asDate(sDate, formats);

      return asCalendar(d);
  }

  /**
   * Converts a long into an instance of Calendar
   *
   * @param lDate
   *           Instance of long
   * @return Calendar instance whose value is based upon the value in the date parameter. If the
   *         date parameter is null then this method will simply return null.
   */
  public static Calendar asCalendar(long lDate) {

      Date d = new Date(lDate);
      return asCalendar(d);
  }

  /**
   * Converts an Calendar to an instance of java.util.Date
   *
   * @param c
   *           Instance of Calendar or a null reference
   * @return java.util.Date instance whose value is based upon the value in the c parameter. If the
   *         c parameter is null then this method will simply return null.
   */
  public static java.util.Date asDate(Calendar c) {
      if (c == null) {
        return null;
      } else {
        return c.getTime();
      }
  }

  /**
   * Converts an Calendar to an instance of java.util.Date
   *
   * @param c
   *           Instance of Calendar or a null reference
   * @return java.util.Date instance whose value is based upon the value in the c parameter. If the
   *         c parameter is null then this method will simply return null.
   */
  public static java.sql.Date asSQLDate(Calendar c) {
      Date date = asDate(c);
      if (date == null) {
        return null;
      } else {
        return new java.sql.Date(date.getTime());
      }
  }

  /**
   * Formatte une date en jj/mm/aaaa.
   *
   * @param c
   *           Instance of Calendar or a null reference
   * @return la chaine correspondant à la date
   */
  public static String getDate(Calendar c) {
      Date date = asDate(c);
      return getDate(date);
  }

  /**
   * Formatte une date avec le format fourni
   *
   * @param c
   *           Instance of Calendar or a null reference
   * @return la chaine correspondant à la date
   */
  public static String getDate(Calendar c, String format) {
      Date date = asDate(c);
      return getDate(date, format);
  }

  /**
   * Formatte une date en jj/mm/aaaa.
   *
   * @return la chaine correspondant à la date
   */
  public static String getDate(Date date) {
      return date != null ? new SimpleDateFormat(DISPLAY_FORMAT).format(date) : "";
  }

  /**
   * Formatte une date en jj/mm/aaaa.
   *
   * @return la chaine correspondant à la date
   */
  public static String getDate(Date date, String format) {
      return date != null ? new SimpleDateFormat(format).format(date) : "";
  }

  public static String getLongFrenchDate(Date date) {
      return date != null ? new SimpleDateFormat("dd MMMM yyyy", Locale.FRENCH).format(date) : "";
  }

  /**
   * Converts a String date to another a string date with new format
   *
   * @param sDate
   * @return
   */
  public static String asDate(String sDate, SimpleDateFormat formatter) {
      Date d = asDate(sDate);
      return (d != null ? formatter.format(d) : "");
  }

  public static String getCurrentDate() {
      return getCurrentDate("yyyy/MM/dd HH:mm:ss");
  }

  /**
   * Retourne la date courante formatée
   *
   * @param format
   * @return
   */
  public static String getCurrentDate(String format) {
      DateFormat dateFormat = new SimpleDateFormat(format);
      Date date = new Date();
      return dateFormat.format(date);
  }

  public static String getDateOfBirth(Integer age) {
      Calendar today = Calendar.getInstance();
      int day = today.get(Calendar.DAY_OF_MONTH);
      int month = today.get(Calendar.MONTH);
      int year = today.get(Calendar.YEAR);
      int y = year - age;

      Calendar dateOfBirth = Calendar.getInstance();
      dateOfBirth.set(y, month, day);

      DateFormat dateFormat = new SimpleDateFormat(DISPLAY_FORMAT);
      return dateFormat.format(dateOfBirth.getTime());
  }

  public static String getDateOfBirth(String age) {
      Integer a = Integer.valueOf(age);
      return getDateOfBirth(a);
  }

  public static String getLastDayOfAge(Integer age) {
      Calendar today = Calendar.getInstance();
      int day = today.get(Calendar.DAY_OF_MONTH);
      int month = today.get(Calendar.MONTH);
      int year = today.get(Calendar.YEAR);
      int y = year - age + 1;

      Calendar dateOfBirth = Calendar.getInstance();
      dateOfBirth.set(y, month, day);
      dateOfBirth.add(Calendar.YEAR, 1);
      dateOfBirth.add(Calendar.DATE, -1);

      DateFormat dateFormat = new SimpleDateFormat(DISPLAY_FORMAT);
      return dateFormat.format(dateOfBirth.getTime());
  }

  public static String getLastDayOfAge(String age) {
      Integer a = Integer.valueOf(age);
      return getLastDayOfAge(a);
  }

  /**
   * Renvoie âge courante patient
   *
   * @param dateNaissance
   * @return
   */
  public static String getAge(Date dateNaissance, Date dateDeces) {
      if (dateNaissance == null) {
        return "?";
      }

      return String
            .valueOf(getAgeAtDate(dateNaissance, dateDeces != null ? dateDeces : new Date()));
  }

  public static int getAgeAtDate(Date dateNaissance, Date aDate) {
      Calendar dob = Calendar.getInstance();
      dob.setTime(dateNaissance);

      Calendar dateCalculAge = Calendar.getInstance();
      dateCalculAge.setTime(aDate);

      int age = dateCalculAge.get(Calendar.YEAR) - dob.get(Calendar.YEAR);
      if ((dateCalculAge.get(Calendar.MONTH) < dob.get(Calendar.MONTH))
            || (dateCalculAge.get(Calendar.MONTH) == dob.get(Calendar.MONTH)
                  && dateCalculAge.get(Calendar.DAY_OF_MONTH) < dob.get(Calendar.DAY_OF_MONTH))) {
        age--;
      }

      return age;

  }

  public static String getJsCurrentDate() {
      DateFormat dateFormat = new SimpleDateFormat(DEFAULT_FORMAT);
      Date date = new Date();
      return dateFormat.format(date);
  }

  public static String getFirstDate(String timeline) {
      Date firstDate = null;
      DateFormat dateFormat = new SimpleDateFormat(DEFAULT_FORMAT);
      Matcher m = Pattern.compile("\\d\\d\\d\\d\\-\\d\\d\\-\\d\\d").matcher(timeline);
      while (m.find()) {
        String dateStr = m.group();
        try {
            Date date = dateFormat.parse(dateStr);
            if (firstDate == null || firstDate.after(date)) {
              firstDate = date;
            }
        } catch (ParseException e) {
            throw new RuntimeException("Error parsing date : " + dateStr);
        }
      }
      if (firstDate != null) {
        return dateFormat.format(firstDate);
      }
      return null;
  }

  public static String getLastDate(String timeline) {
      Date lastDate = null;
      DateFormat dateFormat = new SimpleDateFormat(DEFAULT_FORMAT);
      Matcher m = Pattern.compile("\\d\\d\\d\\d\\-\\d\\d\\-\\d\\d").matcher(timeline);
      while (m.find()) {
        String dateStr = m.group();
        try {
            Date date = dateFormat.parse(dateStr);
            if (lastDate == null || lastDate.before(date)) {
              lastDate = date;
            }
        } catch (ParseException e) {
            throw new RuntimeException("Error parsing date : " + dateStr);
        }
      }
      if (lastDate != null) {
        return dateFormat.format(lastDate);
      }
      return null;
  }

  /**
   * Nombre de jours entre 2 dates (pas de valeur négative, l'ordre des dates n'est pas important)
   *
   * @param startDate
   * @param endDate
   * @return
   */
  public static long daysBetween(Calendar startDate, Calendar endDate) {
      long end = endDate.getTimeInMillis();
      long start = startDate.getTimeInMillis();
      long diffMillis = end - start;
      if (diffMillis < 0) {
        // Pour ne pas retourner une valeur négative
        diffMillis *= -1;
      }
      return TimeUnit.DAYS.convert(diffMillis, TimeUnit.MILLISECONDS);
  }

  /**
   * Retourne true si deux éléments ayant des dates de début et de fin se chevauchent Possibilité
   * d'une date null sur les dates de fin
   *
   * @param start1
   * @param end1
   * @param start2
   * @param end2
   * @return
   */
  public static boolean hasIntersection(Calendar start1, Calendar end1, Calendar start2,
        Calendar end2) {
      if ((end1 == null) && (end2 == null)) {
        // Il y a forcément intersection
        return true;
      } else if (end1 == null) {
        return !start1.after(end2) && start1.after(start2);
      } else if (end2 == null) {
        return !start2.after(end1);
      } else {
        return !start1.after(end2) && !start2.after(end1);
      }
  }

  /**
   * <p>
   * Retourne true si les deux périodes se chevauchent.
   * </p>
   * <p>
   * Voir {@link #hasIntersection(Calendar, Calendar, Calendar, Calendar) hasIntersection}
   * </p>
   *
   * @param periode1
   * @param periode2
   * @return
   */
  public static boolean hasIntersection(DatePeriod periode1, DatePeriod periode2) {
      return hasIntersection(toCalendar(periode1.getStart()), toCalendar(periode1.getEnd()),
            toCalendar(periode2.getStart()), toCalendar(periode2.getEnd()));
  }

  public static boolean isDateBeetween(Date date, Date dateDebut, Date dateFin) {
      if (dateDebut == null || dateFin == null) {
        return false;
      }
      boolean currentDateIsAfterBegin = date.after(dateDebut)
            || LegifranceDateUtils.isSameDay(date, dateDebut)
            || LegifranceDateUtils.isSameDay(getNullValue(), dateDebut);

      boolean currentDateIsBeforeEnd = date.before(dateFin)
            || LegifranceDateUtils.isSameDay(date, dateFin)
            || LegifranceDateUtils.isSameDay(getNullValue(), dateFin);

      return currentDateIsAfterBegin && currentDateIsBeforeEnd;
  }

  public static boolean isDateBeetweenExcludeEnd(Date date, Date dateDebut, Date dateFin) {
      if (dateDebut == null || dateFin == null) {
        return false;
      }
      boolean currentDateIsAfterBegin = date.after(dateDebut)
            || LegifranceDateUtils.isSameDay(date, dateDebut)
            || LegifranceDateUtils.isSameDay(getNullValue(), dateDebut);

      boolean currentDateIsBeforeEnd = date.before(dateFin)
            || LegifranceDateUtils.isSameDay(getNullValue(), dateFin);

      return currentDateIsAfterBegin && currentDateIsBeforeEnd;
  }

  /**
   * Retourne la date en paramètre au format "yyyy-MM-dd"
   *
   *
   * @param date
   *           (Date)
   * @return formattedDate (String)
   */
  public static String formatDate(Date date) {
      return formatDate(date, DEFAULT_FORMAT);
  }

  /**
   * Retourne la date en paramètre au format fournu
   *
   *
   * @param date
   *           (Date)
   * @param format
   * @return formattedDate (String)
   */
  public static String formatDate(Date date, String format) {
      SimpleDateFormat formatter = new SimpleDateFormat(format, Locale.FRANCE);
      return formatter.format(date);
  }

  public static List<Integer> listYearsBetween(Date startDate, Date endDate) {
      Date effectiveStartDate = MoreObjects.firstNonNull(startDate, Date.from(Instant.now()));
      Date effectiveEndDate = MoreObjects.firstNonNull(endDate, Date.from(Instant.now()));

      if (effectiveStartDate.after(effectiveEndDate)) {
        return ImmutableList.of();
      }

      return IntStream
            .rangeClosed(
                  effectiveStartDate.toInstant().atZone(ZoneId.of("UTC")).toLocalDate().getYear(),
                  effectiveEndDate.toInstant().atZone(ZoneId.of("UTC")).toLocalDate().getYear())
            .boxed().collect(ImmutableList.toImmutableList());
  }

  public static Date manageNullDate(Date date) {
      if (date != null && date.before(LegifranceDateUtils.asDate("2222-01-01"))) {
        return date;
      }

      return null;
  }

  public static boolean is2222(Date date) {
    if(date==null) {
      return false;
    }
    DateFormat dfAnnee = new SimpleDateFormat("yyyy");
    return dfAnnee.format(date).equals("2222");
  }

  /**
   * Méthode permettant de formater les dates selon la locale "fr".
   *
   * @param date Date cible.
   * @param format Format cible de date.
   * @return Date formatee avec la locale "fr".
   */
  public static String formatWithFrLocale(Date date, String format) {
    StringBuilder sb = new StringBuilder();
    if(date != null && StringUtils.isNotEmpty(format)) {
      SimpleDateFormat sdf = new SimpleDateFormat(format, new Locale("fr"));
      sb.append(sdf.format(date));
    }
    return sb.toString();
  }

  /**
   *
   * @param inputDateStr
   * @return
   */
  public static String convertDate(String inputDateStr) {
    String computedDate = null;
    if (StringUtils.isNotEmpty(inputDateStr)) {
      String chosenDate = inputDateStr.replaceAll("\\s+", "");
      DateFormat sdf = new SimpleDateFormat(DISPLAY_FORMAT);
      Date date;
      try {
        date = sdf.parse(chosenDate);
        computedDate = new SimpleDateFormat(EXTENDED_FORMAT).format(date).replaceAll("([+]{1})([0])([0-9]{3})", "+0000");
      } catch (ParseException e) {
        LOGGER.error("Une erreur est survenue lors de la conversion de la date {} : {}.", inputDateStr, e);
      }
    }
    return computedDate;
  }

  public static boolean isDateOfTheDay(Date date) {
    boolean dateofTheDay = false;
    if (date == null) {
      return true;
    }
    SimpleDateFormat sdf = new SimpleDateFormat(DEFAULT_FORMAT);
    Date entryDate;
    Date todayDate;
    try {
      todayDate = sdf.parse(sdf.format(new Date()));
      entryDate = sdf.parse(sdf.format(date));
      if (todayDate.compareTo(entryDate) == 0) {
        dateofTheDay = true;
      }
    } catch (ParseException e) {
      LOGGER.error("Une erreur est survenue lors de la comparaison de la date {} avec la date courante : {}.", date, e);
    }
    return dateofTheDay;
  }

  public static boolean isValidDate(String dateStr) {
      DateFormat sdf = new SimpleDateFormat("yyyyMMdd");
      sdf.setLenient(false);
      try {
          sdf.parse(dateStr);
      } catch (ParseException e) {
          return false;
      }
      return true;
  }

  public static boolean isStarted(Date startDate){
      return startDate.compareTo(new Date()) <= 0;
  }

  public static boolean isEndDateInfinite(Date endDate, SimpleDateFormat sdf) {
      try {
        return endDate.compareTo(sdf.parse("2200-01-01")) > 0;
      } catch (ParseException parseException) {
        LOGGER.error("Une erreur est survenue lors de la comparaison de la date {} avec la date 01/01/2200 : {}.", endDate, parseException);
        return true;
      }
  }
}
