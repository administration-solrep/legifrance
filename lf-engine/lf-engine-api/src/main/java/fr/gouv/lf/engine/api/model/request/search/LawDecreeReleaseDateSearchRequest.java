package fr.gouv.lf.engine.api.model.request.search;

import java.util.Date;

import fr.gouv.lf.commons.impl.enums.sort.LawDecreeReleaseDateSort;

public class LawDecreeReleaseDateSearchRequest extends LawDecreeSearchRequest {

  private static final long serialVersionUID = 4240484039163461684L;

  // Spécifique RELEASE_DATE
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

  public LawDecreeReleaseDateSearchRequest copy() {
      LawDecreeReleaseDateSearchRequest copy = new LawDecreeReleaseDateSearchRequest();

      copy.setReleaseDate(releaseDate);

      copy.setSignatureDate(getSignatureDate());
      copy.setPublicationDate(getPublicationDate());
      copy.getNatures().addAll(getNatures());

      copy.setPageNumber(getPageNumber());
      copy.setPageSize(getPageSize());

      copy.setSearchText(getSearchText());
      copy.setDate(getDate());

      copy.setNor(getNor());
      copy.setNumArticle(getNumArticle());
      copy.setNumTexte(getNumTexte());

      return copy;
  }

}
