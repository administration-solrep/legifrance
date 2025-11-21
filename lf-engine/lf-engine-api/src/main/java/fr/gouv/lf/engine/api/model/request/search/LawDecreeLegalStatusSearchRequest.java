package fr.gouv.lf.engine.api.model.request.search;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.impl.enums.sort.LawDecreeLegalStatusSort;

public class LawDecreeLegalStatusSearchRequest extends LawDecreeSearchRequest
      implements ILegiLegalStatusSearchRequest {

  private static final long serialVersionUID = -3159945446546509366L;

  // Spécifique LEGAL_STATUS
  private List<String> textLegalStatus = new ArrayList<>();
  private List<String> articleLegalStatus = new ArrayList<>();
  private LawDecreeLegalStatusSort sort;

  @Override
  public List<String> getTextLegalStatus() {
      return textLegalStatus;
  }

  public void setTextLegalStatus(List<String> textLegalStatus) {
      this.textLegalStatus = textLegalStatus;
  }

  @Override
  public List<String> getArticleLegalStatus() {
      return articleLegalStatus;
  }

  public void setArticleLegalStatus(List<String> articleLegalStatus) {
      this.articleLegalStatus = articleLegalStatus;
  }

  @Override
  public LawDecreeLegalStatusSort getSort() {
      return sort;
  }

  public void setSort(LawDecreeLegalStatusSort sort) {
      this.sort = sort;
  }

  public LawDecreeLegalStatusSearchRequest copy() {
      LawDecreeLegalStatusSearchRequest copy = new LawDecreeLegalStatusSearchRequest();

      copy.getTextLegalStatus().addAll(getTextLegalStatus());
      copy.getArticleLegalStatus().addAll(getArticleLegalStatus());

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
