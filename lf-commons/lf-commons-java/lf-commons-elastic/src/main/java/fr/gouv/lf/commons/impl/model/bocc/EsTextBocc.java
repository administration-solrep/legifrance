package fr.gouv.lf.commons.impl.model.bocc;

import java.util.Date;
import java.util.List;

/**
 * Modele utilise pour decrire le format d'un texte unitaire d'un BOCC dans ElasticSearch.
 *
 * @author Sopra-Steria.
 *
 */
public class EsTextBocc {

  private String fileName;
  private String department;
  private String title;
  private String displaySize;
  private String idMainBocc;
  private String pathFile;
  private Date texteDate;
  private List<String> idccs;
  private String enteteTitle;
  private int numAnn;

  public List<String> getIdccs() {
    return idccs;
  }

  public void setIdccs(List<String> idccs) {
    this.idccs = idccs;
  }

  public String getFileName() {
    return fileName;
  }

  public void setFileName(String fileName) {
    this.fileName = fileName;
  }

  public String getDepartment() {
    return department;
  }

  public void setDepartment(String department) {
    this.department = department;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getDisplaySize() {
    return displaySize;
  }

  public void setDisplaySize(String displaySize) {
    this.displaySize = displaySize;
  }

  public Date getTexteDate() {
    return texteDate;
  }

  public void setTexteDate(Date texteDate) {
    this.texteDate = texteDate;
  }

  public String getIdMainBocc() {
    return idMainBocc;
  }

  public void setIdMainBocc(String idMainBocc) {
    this.idMainBocc = idMainBocc;
  }

  public String getPathFile() {
    return pathFile;
  }

  public void setPathFile(String pathFile) {
    this.pathFile = pathFile;
  }

  public String getEnteteTitle() {
    return enteteTitle;
  }

  public void setEnteteTitle(String enteteTitle) {
    this.enteteTitle = enteteTitle;
  }

  public int getNumAnn() {
    return numAnn;
  }

  public void setNumAnn(int numAnn) {
    this.numAnn = numAnn;
  }

}
