package fr.gouv.lf.commons.impl.model.conteneur;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.es.intf.IMarqueES;
import fr.gouv.lf.commons.impl.model.article.SimpleArticle;
import fr.gouv.lf.commons.impl.model.article.TextTitle;

public class TexteArticle implements IIdentifiable, IMarqueES {

  private String id;
  private List<TextTitle> textTitles = new ArrayList<>();
  private List<SimpleArticle> articles = new ArrayList<>();
  private String refInjection;
  private String idTechInjection;

  public String getRefInjection() {
      return refInjection;
  }

  public void setRefInjection(String refInjection) {
      this.refInjection = refInjection;
  }

  public String getIdTechInjection() {
      return idTechInjection;
  }

  public void setIdTechInjection(String idTechInjection) {
      this.idTechInjection = idTechInjection;
  }

  public List<TextTitle> getTextTitles() {
      return textTitles;
  }

  public void setTextTitles(List<TextTitle> textTitles) {
      this.textTitles = textTitles;
  }

  public List<SimpleArticle> getArticles() {
      return articles;
  }

  public void setArticles(List<SimpleArticle> articles) {
      this.articles = articles;
  }

  @Override
  public String getId() {
      return id;
  }

  @Override
  public void setId(String id) {
      this.id = id;
  }

}
