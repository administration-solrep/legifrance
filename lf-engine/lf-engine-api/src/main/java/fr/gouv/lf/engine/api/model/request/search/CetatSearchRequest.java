package fr.gouv.lf.engine.api.model.request.search;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import fr.gouv.lf.commons.core.DatePeriod;
import fr.gouv.lf.commons.impl.enums.sort.JurisprudenceSort;

public class CetatSearchRequest extends PaginatedSearchRequest {

  private static final long serialVersionUID = 4240484039163461684L;

  // Commun
  private DatePeriod decisionDate;
  private DatePeriod versementDate;
  private JurisprudenceSort sort;
  private List<String> publications = new ArrayList<>();
  private List<Map<String, List<String>>> juridictions = new ArrayList<>();

  public DatePeriod getDecisionDate() {
      return decisionDate;
  }

  public void setDecisionDate(DatePeriod decisionDate) {
      this.decisionDate = decisionDate;
  }

  public DatePeriod getVersementDate() {
      return versementDate;
  }

  public void setVersementDate(DatePeriod versementDate) {
      this.versementDate = versementDate;
  }

  @Override
  public JurisprudenceSort getSort() {
      return sort;
  }

  public void setSort(JurisprudenceSort sort) {
      this.sort = sort;
  }

  public List<String> getPublications() {
      return publications;
  }

  public void setPublications(List<String> publications) {
      this.publications = publications;
  }

  public List<Map<String, List<String>>> getJuridictions() {
      return juridictions;
  }

  public CetatSearchRequest copy() {
      CetatSearchRequest copy = new CetatSearchRequest();

      copy.setDecisionDate(getDecisionDate());
      copy.setVersementDate(getVersementDate());

      copy.getJuridictions().addAll(getJuridictions());
      copy.getPublications().addAll(getPublications());

      copy.setPageNumber(getPageNumber());
      copy.setPageSize(getPageSize());

      copy.setSearchText(getSearchText());
      copy.setDate(getDate());

      return copy;
  }

}
