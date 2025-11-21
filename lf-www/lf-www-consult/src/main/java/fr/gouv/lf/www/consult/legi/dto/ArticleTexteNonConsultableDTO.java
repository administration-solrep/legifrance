package fr.gouv.lf.www.consult.legi.dto;

import java.io.Serializable;

import fr.gouv.lf.commons.core.enums.ModificationType;

public class ArticleTexteNonConsultableDTO implements Serializable {

  private static final long serialVersionUID = -8848667996319113696L;

  private ModificationType action;

  private String title;

  public ModificationType getAction() {
      return action;
  }

  public void setAction(ModificationType action) {
      this.action = action;
  }

  public String getTitle() {
      return title;
  }

  public void setTitle(String title) {
      this.title = title;
  }

}
