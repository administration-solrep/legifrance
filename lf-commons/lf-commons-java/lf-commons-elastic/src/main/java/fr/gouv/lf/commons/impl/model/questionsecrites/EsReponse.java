package fr.gouv.lf.commons.impl.model.questionsecrites;

import java.util.Date;

public class EsReponse {

  private String numeroPublication;
  private Date datePublication;
  private String texteReponse;

  public String getNumeroPublication() {
    return numeroPublication;
  }

  public void setNumeroPublication(String numeroPublication) {
    this.numeroPublication = numeroPublication;
  }

  public String getTexteReponse() {
    return texteReponse;
  }

  public void setTexteReponse(String texteReponse) {
    this.texteReponse = texteReponse;
  }

  public Date getDatePublication() {
    return datePublication;
  }

  public void setDatePublication(Date datePublication) {
    this.datePublication = datePublication;
  }

}
