package fr.gouv.lf.www.search.dto;

import java.util.Date;

public class QueryDTO {

  private String searchText;
  private int pageSize;
  private int pageNumber;
  private Date date;

  public QueryDTO(String searchText, int pageSize, int pageNumber, Date date) {
      super();
      this.searchText = searchText;
      this.pageSize = pageSize;
      this.pageNumber = pageNumber;
      this.date = date;
  }

  public String getSearchText() {
      return searchText;
  }

  public void setSearchText(String searchText) {
      this.searchText = searchText;
  }

  public int getPageSize() {
      return pageSize;
  }

  public void setPageSize(int pageSize) {
      this.pageSize = pageSize;
  }

  public int getPageNumber() {
      return pageNumber;
  }

  public void setPageNumber(int pageNumber) {
      this.pageNumber = pageNumber;
  }

  public Date getDate() {
      return date;
  }

  public void setDate(Date date) {
      this.date = date;
  }

}
