package fr.gouv.lf.pipeline.injector.model.texte;

import java.util.Date;

public class TexteDecisionAttaqueeXml {

  private String formation;
  private Date date;

  public String getFormation() {
      return formation;
  }

  public void setFormation(String formation) {
      this.formation = formation;
  }

  public Date getDate() {
      return date;
  }

  public void setDate(Date date) {
      this.date = date;
  }

}
