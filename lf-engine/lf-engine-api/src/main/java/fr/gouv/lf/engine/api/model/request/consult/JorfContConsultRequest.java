package fr.gouv.lf.engine.api.model.request.consult;

import fr.gouv.lf.commons.core.exceptions.BusinessException;
import fr.gouv.lf.engine.api.model.request.search.PaginatedSearchRequest;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.time.Month;

@Schema(description = "requête de consultation d'un conteneur JORF")
public class JorfContConsultRequest extends PaginatedSearchRequest {

  private static final long serialVersionUID = -237613930851614397L;

  @Schema(description="Date de début de recherche du conteneur")
  private ConsultDateRequest start;

  @Schema(description="Date de fin de recherche du conteneur")
  private ConsultDateRequest end;

  @Schema(example="0022",description="numéro de JORF recherché")
  private String num;

  @Schema(example="JORFCONT000022470431",description="identifiant du conteneur JORF recherché")
  private String id;

  public String getNum() {
      return num;
  }

  public void setNum(String num) {
      this.num = num;
  }

  public ConsultDateRequest getStart() {
      return start;
  }

  public void setStart(ConsultDateRequest start) {
      this.start = start;
  }

  public ConsultDateRequest getEnd() {
      return end;
  }

  public void setEnd(ConsultDateRequest end) {
      this.end = end;
  }

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public boolean hasAtrtibuteNonNull() {
      return (this.start != null && this.start.hasAtrtibuteNonNull()) || this.num != null
            || this.id != null;
  }

  public LocalDateTime computeEndDate() {
      LocalDateTime endDate = LocalDateTime.now();
      if (end != null && end.hasAtrtibuteNonNull()) {

        endDate = endDate.withYear(computeYear(end.getYear()));
        endDate = endDate.withMonth(computeEndMonth(end.getMonth()));
        endDate = endDate.withDayOfMonth(computeEndDayOfMonth(end.getDayOfMonth(), endDate));
      } else if (start != null) {
        endDate = endDate.withYear(computeYear(start.getYear()));
        endDate = endDate.withMonth(computeEndMonth(start.getMonth()));
        endDate = endDate.withDayOfMonth(computeEndDayOfMonth(start.getDayOfMonth(), endDate));

      }
      endDate = endDate.withHour(23);
      endDate = endDate.withMinute(59);
      endDate = endDate.withSecond(59);
      endDate = endDate.withNano(999999999);
      return endDate;
  }

  public LocalDateTime computeStartDate() {
      LocalDateTime startDate = LocalDateTime.now();
      if (start != null) {
        startDate = startDate.withYear(computeYear(start.getYear()));
        startDate = startDate.withMonth(computeStartMonth(start.getMonth()));
        startDate = startDate.withDayOfMonth(computeStartDayOfMonth(start.getDayOfMonth()));
        startDate = startDate.withHour(0);
        startDate = startDate.withMinute(0);
        startDate = startDate.withSecond(0);
        startDate = startDate.withNano(0);
      }
      return startDate;
  }

  private int computeYear(Integer year) {
      if (year == null) {
        throw new BusinessException("Il faut au moins préciser une année");
      }
      return year;
  }

  private int computeStartMonth(Integer month) {
      if (month == null) {
        return Month.JANUARY.getValue();
      }
      return month;
  }

  private int computeEndMonth(Integer month) {
      if (month == null) {
        return Month.DECEMBER.getValue();
      }
      return month;
  }

  private int computeStartDayOfMonth(Integer dayOfMonth) {
      if (dayOfMonth == null) {
        return 1;
      }
      return dayOfMonth;
  }

  private int computeEndDayOfMonth(Integer dayOfMonth, LocalDateTime yearMonth) {
      if (dayOfMonth == null) {
        return yearMonth.toLocalDate().lengthOfMonth();
      }
      return dayOfMonth;
  }

}
