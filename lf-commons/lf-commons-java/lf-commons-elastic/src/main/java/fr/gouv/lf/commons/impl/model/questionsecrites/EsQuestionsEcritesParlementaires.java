package fr.gouv.lf.commons.impl.model.questionsecrites;

import java.util.Date;

import fr.gouv.lf.commons.es.intf.IIdentifiable;
import fr.gouv.lf.commons.es.intf.IMarqueES;

/**
 * Modele utilisee pour le mapping des questions ecrites parlementaires
 * extraites d'ElasticSearch.
 *
 * @author Sopra-Steria.
 *
 */
public class EsQuestionsEcritesParlementaires implements IIdentifiable, IMarqueES {

  private String refInjection;
  private String idTechInjection;
  private String id;
  private String origine;
  private String url;
  private Date dateParution;
  private String pdfName;
  private String emetteur;
  private String numeroParution;
  private String displaySize;
  private String pathToFile;

  public void setRefInjection(String refInjection) {
    this.refInjection = refInjection;
  }

  public String getRefInjection() {
    return this.refInjection;
  }

  public void setIdTechInjection(String idTechInjection) {
    this.idTechInjection = idTechInjection;
  }

  public String getIdTechInjection() {
    return this.idTechInjection;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getOrigine() {
    return origine;
  }

  public void setOrigine(String origine) {
    this.origine = origine;
  }

  public String getUrl() {
    return url;
  }

  public void setUrl(String url) {
    this.url = url;
  }

  public Date getDateParution() {
    return dateParution;
  }

  public void setDateParution(Date dateParution) {
    this.dateParution = dateParution;
  }

  public String getPdfName() {
    return pdfName;
  }

  public void setPdfName(String pdfName) {
    this.pdfName = pdfName;
  }

  public String getEmetteur() {
    return emetteur;
  }

  public void setEmetteur(String emetteur) {
    this.emetteur = emetteur;
  }

  public String getNumeroParution() {
    return numeroParution;
  }

  public void setNumeroParution(String numeroParution) {
    this.numeroParution = numeroParution;
  }

  public String getDisplaySize() {
    return displaySize;
  }

  public void setDisplaySize(String displaySize) {
    this.displaySize = displaySize;
  }

  public String getPathToFile() {
    return pathToFile;
  }

  public void setPathToFile(String pathToFile) {
    this.pathToFile = pathToFile;
  }

}
