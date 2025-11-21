package fr.gouv.lf.commons.impl.model.questionsecrites;

import java.util.Date;

public class EsReferencePublication {

  private Date datePublication;
  private String emetteur;
  private String numero;
  private String associatedPdf;

  public Date getDatePublication() {
    return datePublication;
  }
  public void setDatePublication(Date datePublication) {
    this.datePublication = datePublication;
  }
  public String getEmetteur() {
    return emetteur;
  }
  public void setEmetteur(String emetteur) {
    this.emetteur = emetteur;
  }
  public String getNumero() {
    return numero;
  }
  public void setNumero(String numero) {
    this.numero = numero;
  }
  public String getAssociatedPdf() {
    return associatedPdf;
  }
  public void setAssociatedPdf(String associatedPdf) {
    this.associatedPdf = associatedPdf;
  }


}
