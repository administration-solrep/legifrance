package fr.gouv.lf.commons.impl.model.bodmr;

import java.util.Date;

public class EsBodmrText {


  private String pdfName;
  private String typeOfBodmr;
  private String number;
  private Date dateBodmr;


  public String getPdfName() {
    return pdfName;
  }
  public void setPdfName(String pdfName) {
    this.pdfName = pdfName;
  }
  public String getTypeOfBodmr() {
    return typeOfBodmr;
  }
  public void setTypeOfBodmr(String typeOfBodmr) {
    this.typeOfBodmr = typeOfBodmr;
  }
  public String getNumber() {
    return number;
  }
  public void setNumber(String number) {
    this.number = number;
  }
  public Date getDateBodmr() {
    return dateBodmr;
  }
  public void setDateBodmr(Date dateBodmr) {
    this.dateBodmr = dateBodmr;
  }

}
