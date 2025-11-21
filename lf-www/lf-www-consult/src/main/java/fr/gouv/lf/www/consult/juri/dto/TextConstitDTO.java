package fr.gouv.lf.www.consult.juri.dto;

import java.util.Calendar;
import java.util.Date;

public class TextConstitDTO extends TextDTO{


  private String nor;
  private String titreJo;
  private String numJo;
  private Date dateJo;
  private String jorfText;
  private String nature;
  private String urlConstit;
  private String idConteneur;
  private String citation;
  private String origine;

  public String getIdConteneur() {
      return idConteneur;
  }

  public void setIdConteneur(String idConteneur) {
      this.idConteneur = idConteneur;
  }

  public String getTitreJo() {
      return titreJo;
  }

  public void setTitreJo(String titreJo) {
      this.titreJo = titreJo;
  }

  public String getNor() {
      return nor;
  }

  public void setNor(String nor) {
      this.nor = nor;
  }

  public String getNumJo() {
      return numJo;
  }

  public void setNumJo(String numJo) {
      this.numJo = numJo;
  }

  public Date getDateJo() {
      return dateJo;
  }

  public void setDateJo(Date dateJo) {
      this.dateJo = dateJo;
  }

  public String getJorfText() {
      return jorfText;
  }

  public void setJorfText(String jorfText) {
      this.jorfText = jorfText;
  }

  public String getNature() {
      return nature;
  }

  public void setNature(String nature) {
      this.nature = nature;
  }

  public String getUrlConstit() {
      return urlConstit;
  }

  public void setUrlConstit(String urlConstit) {
      this.urlConstit = urlConstit;
  }

  public String getUrlJo() {
      if(dateJo != null && numJo != null) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(dateJo);
        StringBuilder str = new StringBuilder();
        str.append("/jorf/jo/");
        str.append(cal.get(Calendar.YEAR)+"/");
        str.append((cal.get(Calendar.MONTH)+1)+"/");
        str.append(cal.get(Calendar.DAY_OF_MONTH)+"/");
        str.append(numJo);
        return str.toString();
      }else {
        return null;
      }

  }

  public String getCitation() {
      return citation;
  }

  public void setCitation(String citation) {
      this.citation = citation;
  }

  public String getOrigine() {
    return origine;
  }

  public void setOrigine(String origine) {
    this.origine = origine;
  }

}
