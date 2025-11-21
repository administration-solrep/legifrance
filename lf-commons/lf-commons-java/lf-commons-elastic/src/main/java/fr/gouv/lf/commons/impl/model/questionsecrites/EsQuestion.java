package fr.gouv.lf.commons.impl.model.questionsecrites;

import java.util.Date;

/**
 * Modele utilisee pour le mapping des questions extraites d'ElasticSearch pour les questions écrites parlementaires.
 *
 * @author Sopra-Steria.
 *
 */
public class EsQuestion {

  private String numero;
  private Date datePublication;
  private String objet;
  private String attachmentUrl;
  private String ministere;
  private String type;
  private String texte;

  public String getNumero() {
    return numero;
  }

  public void setNumero(String numero) {
    this.numero = numero;
  }

  public String getObjet() {
    return objet;
  }

  public void setObjet(String objet) {
    this.objet = objet;
  }

  public String getAttachmentUrl() {
    return attachmentUrl;
  }

  public void setAttachmentUrl(String attachmentUrl) {
    this.attachmentUrl = attachmentUrl;
  }

  public String getMinistere() {
    return ministere;
  }

  public void setMinistere(String ministere) {
    this.ministere = ministere;
  }

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }

  public String getTexte() {
    return texte;
  }

  public void setTexte(String texte) {
    this.texte = texte;
  }

  public Date getDatePublication() {
    return datePublication;
  }

  public void setDatePublication(Date datePublication) {
    this.datePublication = datePublication;
  }

}
