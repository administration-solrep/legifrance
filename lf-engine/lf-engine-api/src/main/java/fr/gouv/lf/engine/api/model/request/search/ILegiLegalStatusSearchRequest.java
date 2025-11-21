package fr.gouv.lf.engine.api.model.request.search;

import java.util.List;

public interface ILegiLegalStatusSearchRequest extends ISearchRequest {
  public List<String> getTextLegalStatus();

  public List<String> getArticleLegalStatus();

  public String getNumArticle();
}
