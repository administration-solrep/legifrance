package fr.gouv.lf.www.search.dto;

import fr.gouv.lf.www.search.base.SearchTab;

public class SearchDTO {
  private String query;
  private SearchTab curTab;
  private Integer curPage;
  private Integer pageSize;

  public String getQuery() {
      return query;
  }

  public void setQuery(String query) {
      this.query = query;
  }

  public Integer getCurPage() {
      return curPage;
  }

  public void setCurPage(Integer curPage) {
      this.curPage = curPage;
  }

  public Integer getPageSize() {
      return pageSize;
  }

  public void setPageSize(Integer pageSize) {
      this.pageSize = pageSize;
  }

  public SearchTab getCurTab() {
      return curTab;
  }

  public void setCurTab(SearchTab curTab) {
      this.curTab = curTab;
  }

}
