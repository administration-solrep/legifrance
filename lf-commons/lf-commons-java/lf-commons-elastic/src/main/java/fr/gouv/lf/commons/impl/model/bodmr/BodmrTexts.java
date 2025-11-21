package fr.gouv.lf.commons.impl.model.bodmr;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;

public class BodmrTexts {

  @Schema(description="Numéro du bodmr")
  private String number;

  @Schema(description="Nom du pdf")
  private String pdfName;

  @Schema(description="Date de publication du bodmr")
  private Date dateBodmr;

  @Schema(description="Type du document")
  private String typeOfBodmr;

  private String displaySize;

  private String pathToFile;

  public String getNumber() {
    return number;
  }

  public void setNumber(String number) {
    this.number = number;
  }

  public String getPdfName() {
    return pdfName;
  }

  public void setPdfName(String pdfName) {
    this.pdfName = pdfName;
  }

  public Date getDateBodmr() {
    return dateBodmr;
  }

  public void setDateBodmr(Date dateBodmr) {
    this.dateBodmr = dateBodmr;
  }

  public String getTypeOfBodmr() {
    return typeOfBodmr;
  }

  public void setTypeOfBodmr(String typeOfBodmr) {
    this.typeOfBodmr = typeOfBodmr;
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
