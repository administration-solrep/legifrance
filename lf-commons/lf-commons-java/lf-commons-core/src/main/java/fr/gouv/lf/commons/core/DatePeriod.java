package fr.gouv.lf.commons.core;

import com.google.common.base.Joiner;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Période de dates contenant une date de début et une date de fin.
 *
 * <p>
 * L'ordre naturel de tri des périodes est :
 * </p>
 * <ul>
 * <li>La période possédant la plus petite date de début est considérée comme antérieure à
 * l'autre</li>
 * <li>Si elles ont la même date de début, la période avec la plus petite date de fin est considérée
 * comme antérieure</li>
 * <li>Si la date de fin est aussi la même, les périodes sont considérées égales</li>
 * </ul>
 */
@Schema(description = "Objet représentant une période de recherche")
public class DatePeriod implements Serializable, Comparable<DatePeriod> {

  private static Logger logger = LoggerFactory.getLogger(DatePeriod.class);
  private static final long serialVersionUID = -556613006150437926L;

  @Schema(description="Date de début",example="2016-01-01")
  private Date start;

  @Schema(description="Date de fin",example="2016-12-31")
  private Date end;

  public DatePeriod() {
      super();
  }

  public DatePeriod(DatePeriod datePeriod) {
      this(datePeriod.getStart(), datePeriod.getEnd());
  }

  public DatePeriod(Date start, Date end) {
      super();
      this.start = start;
      this.end = end;
  }

  public DatePeriod(String dateInterval) {
      super();
      DateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
      if (StringUtils.isNotBlank(dateInterval)) {
        String[] elements = StringUtils.trim(dateInterval)
              .split(LegifranceDateUtils.DATE_RANGE_SEPARATOR_TRIM);
        try {
            start = formatter.parse(StringUtils.trim(elements[0]));
            // Avons-nous une date de fin ?
            if (elements.length == 2) {
              end = formatter.parse(StringUtils.trim(elements[1]));
            }
        } catch (ParseException e) {
            logger.error("Erreur de parsing de la date " + dateInterval, e);
        }
      }
  }

  public Date getStart() {
      return start;
  }

  public void setStart(Date start) {
      this.start = start;
  }

  public Date getEnd() {
      return end;
  }

  public void setEnd(Date end) {
      this.end = end;
  }

  @Override
  public int compareTo(DatePeriod o) {
      if (o == null) {
        return -1;
      }
      if (this.equals(o)) {
        return 0;
      }
      if (start == null) {
        if (o.getStart() != null) {
            return -1;
        }
      } else if (o.getStart() == null) {
        return 1;
      } else {
        int startDateCompare = start.compareTo(o.getStart());
        if (startDateCompare != 0) {
            return startDateCompare;
        }
      }
      if(end == null) {
        if (o.getEnd() != null) {
            return 1;
        } else {
            return 0;
        }
      } else if(o.getEnd() == null) {
        return -1;
      } else {
        return end.compareTo(o.getEnd());
      }
  }

  @Override
  public int hashCode() {
      final int prime = 31;
      int result = 1;
      result = prime * result + ((end == null) ? 0 : end.hashCode());
      result = prime * result + ((start == null) ? 0 : start.hashCode());
      return result;
  }

  @Override
  public boolean equals(Object obj) {
      if (this == obj)
        return true;
      if (obj == null)
        return false;
      if (getClass() != obj.getClass())
        return false;
      DatePeriod other = (DatePeriod) obj;
      return eq(start, other.getStart()) && eq(end, other.getEnd());
  }

  private static boolean eq(Date date1, Date date2) {
      return date1 == null ? date2 == null : date1.equals(date2);
  }

  public String toString() {
      DateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
      Joiner join = Joiner.on(" > ").skipNulls();
      String strStart = null;
      String strEnd = null;

      if (start != null) {
        strStart = formatter.format(start);
      }

      if (end != null) {
        strEnd = formatter.format(end);
      }

      return join.join(strStart, strEnd);
  }

}
