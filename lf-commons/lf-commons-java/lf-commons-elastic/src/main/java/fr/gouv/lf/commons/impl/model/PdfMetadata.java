package fr.gouv.lf.commons.impl.model;

import java.util.Date;

public class PdfMetadata {
  private String complementNumber;
  private Date datePubli;
  private String displaySize;
  private String fileName;
  private String id;
  private String num;
  private String origine;
  private String pathToFile;
  private long size;
  private String type;

  public String getComplementNumber() {
    return complementNumber;
  }

  public void setComplementNumber(String complementNumber) {
    this.complementNumber = complementNumber;
  }

  public Date getDatePubli() {
    return datePubli;
  }

  public void setDatePubli(Date datePubli) {
    this.datePubli = datePubli;
  }

  public String getDisplaySize() {
    return displaySize;
  }

  public void setDisplaySize(String displaySize) {
    this.displaySize = displaySize;
  }

  public String getFileName() {
    return fileName;
  }

  public void setFileName(String fileName) {
    this.fileName = fileName;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getNum() {
    return num;
  }

  public void setNum(String num) {
    this.num = num;
  }

  public String getOrigine() {
    return origine;
  }

  public void setOrigine(String origine) {
    this.origine = origine;
  }

  public String getPathToFile() {
    return pathToFile;
  }

  public void setPathToFile(String pathToFile) {
    this.pathToFile = pathToFile;
  }

  public long getSize() {
    return size;
  }

  public void setSize(long size) {
    this.size = size;
  }

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }

}
