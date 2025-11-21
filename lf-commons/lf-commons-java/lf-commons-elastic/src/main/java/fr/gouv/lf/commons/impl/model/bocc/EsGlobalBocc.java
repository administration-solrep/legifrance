package fr.gouv.lf.commons.impl.model.bocc;

import java.util.Date;

/**
 * Modele utilise pour decrire le format d'un texte global d'un BOCC dans ElasticSearch.
 *
 * @author Sopra-Steria.
 *
 */
public class EsGlobalBocc {

  private String fileName;
  private String numParution;
  private Date dateParution;
  private String displaySize;
  private String pathFile;

  public String getFileName() {
    return fileName;
  }

  public void setFileName(String fileName) {
    this.fileName = fileName;
  }

  public String getDisplaySize() {
    return displaySize;
  }

  public void setDisplaySize(String displaySize) {
    this.displaySize = displaySize;
  }

  public String getNumParution() {
    return numParution;
  }

  public void setNumParution(String numParution) {
    this.numParution = numParution;
  }

  public Date getDateParution() {
    return dateParution;
  }

  public void setDateParution(Date dateParution) {
    this.dateParution = dateParution;
  }

  public String getPathFile() {
    return pathFile;
  }

  public void setPathFile(String pathFile) {
    this.pathFile = pathFile;
  }

}
