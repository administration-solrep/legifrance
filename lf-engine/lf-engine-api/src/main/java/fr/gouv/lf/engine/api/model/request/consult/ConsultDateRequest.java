package fr.gouv.lf.engine.api.model.request.consult;

import fr.gouv.lf.commons.core.util.EngineValidate;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

@Schema(description = "Objet date permettant la recherche")
public class ConsultDateRequest implements Serializable {

  private static final long serialVersionUID = -8052358180210890198L;

  @Schema(example="2019",description="Année")
  private Integer year;

  @Schema(example="01",description="Mois")
  private Integer month;

  @Schema(example="01",description="Jour")
  private Integer dayOfMonth;

  public boolean hasAtrtibuteNonNull() {
      return this.year != null || this.month != null || this.dayOfMonth != null;
  }

  public void checkValidity() {
      if (year != null) {
        EngineValidate.inclusiveBetween(0, 2999, year.longValue());
      }
      if (month != null) {
        EngineValidate.inclusiveBetween(1, 12, month.longValue());
      }
      if (dayOfMonth != null) {
        EngineValidate.inclusiveBetween(1, 31, dayOfMonth.longValue());
      }
  }

  public Integer getYear() {
      return year;
  }

  public void setYear(Integer year) {
      this.year = year;
  }

  public Integer getMonth() {
      return month;
  }

  public void setMonth(Integer month) {
      this.month = month;
  }

  public Integer getDayOfMonth() {
      return dayOfMonth;
  }

  public void setDayOfMonth(Integer dayOfMonth) {
      this.dayOfMonth = dayOfMonth;
  }

  @Override
  public String toString() {
      return "ConsultDateRequest [year=" + year + ", month=" + month + ", dayOfMonth=" + dayOfMonth
            + "]";
  }

}
