package fr.gouv.lf.engine.api.model.request.search;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.impl.enums.sort.LawDecreeLegalStatusSort;

public class CodeLegalStatusSearchRequest extends CodeSearchRequest
      implements ILegiLegalStatusSearchRequest {

  private static final long serialVersionUID = -23186191005569327L;

  private List<String> textLegalStatus = new ArrayList<>();
  private List<String> articleLegalStatus = new ArrayList<>();
  private LawDecreeLegalStatusSort sort;

  @Override
  public LawDecreeLegalStatusSort getSort() {
      return sort;
  }

  public void setSort(LawDecreeLegalStatusSort sort) {
      this.sort = sort;
  }

  @Override
  public List<String> getTextLegalStatus() {
      return textLegalStatus;
  }

  @Override
  public List<String> getArticleLegalStatus() {
      return articleLegalStatus;
  }

  public CodeLegalStatusSearchRequest copy() {
      CodeLegalStatusSearchRequest copy = new CodeLegalStatusSearchRequest();

      copy.setDate(getDate());
      copy.setPageNumber(getPageNumber());
      copy.setPageSize(getPageSize());
      copy.setSearchText(getSearchText());

      copy.getArticleLegalStatus().addAll(getArticleLegalStatus());
      copy.getTextLegalStatus().addAll(getTextLegalStatus());
      copy.getNomsCode().addAll(getNomsCode());

      copy.setNumArticle(getNumArticle());
      return copy;
  }
}
