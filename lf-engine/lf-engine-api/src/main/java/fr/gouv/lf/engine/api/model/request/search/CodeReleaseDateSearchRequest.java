package fr.gouv.lf.engine.api.model.request.search;

import java.util.Date;

import fr.gouv.lf.commons.impl.enums.sort.LawDecreeReleaseDateSort;

public class CodeReleaseDateSearchRequest extends CodeSearchRequest {

  private static final long serialVersionUID = 5558186100127414896L;

  private Date releaseDate;
  private LawDecreeReleaseDateSort sort;

  public Date getReleaseDate() {
      return releaseDate;
  }

  public void setReleaseDate(Date releaseDate) {
      this.releaseDate = releaseDate;
  }

  @Override
  public LawDecreeReleaseDateSort getSort() {
      return sort;
  }

  public void setSort(LawDecreeReleaseDateSort sort) {
      this.sort = sort;
  }

  public CodeReleaseDateSearchRequest copy() {
      CodeReleaseDateSearchRequest copy = new CodeReleaseDateSearchRequest();

      copy.setDate(getDate());
      copy.setPageNumber(getPageNumber());
      copy.setPageSize(getPageSize());
      copy.setSearchText(getSearchText());
      copy.getNomsCode().addAll(getNomsCode());
      copy.setReleaseDate(getReleaseDate());

      copy.setNumArticle(getNumArticle());

      return copy;
  }
}
