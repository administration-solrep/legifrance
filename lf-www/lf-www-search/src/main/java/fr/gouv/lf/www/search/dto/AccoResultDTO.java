package fr.gouv.lf.www.search.dto;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class AccoResultDTO extends ResultDTO{


  private Boolean conforme = false;
  private String raisonSociale;
  private String idcc;
  private Date dateSignature;
  private Date datePublication;
  private String reference;
  private List<String> themes;

  public AccoResultDTO(ResultDTO result) {
      this.setTitles(result.getTitles());
      this.setUrl(result.getUrl());
  }

  public AccoResultDTO() {
      super("", "", "", new ArrayList<>(), new ArrayList<>());
  }

  public Boolean getConforme() {
      return conforme;
  }

  public void setConforme(Boolean conforme) {
      this.conforme = conforme;
  }

  public String getRaisonSociale() {
      return raisonSociale;
  }

  public void setRaisonSociale(String raisonSociale) {
      this.raisonSociale = raisonSociale;
  }

  public String getIdcc() {
    return idcc;
  }

  public void setIdcc(String idcc) {
    this.idcc = idcc;
  }

  public Date getDateSignature() {
      return dateSignature;
  }

  public void setDateSignature(Date dateSignature) {
      this.dateSignature = dateSignature;
  }

  public Date getDatePublication() {
      return datePublication;
  }

  public void setDatePublication(Date datePublication) {
      this.datePublication = datePublication;
  }

  public String getReference() {
      return reference;
  }

  public void setReference(String reference) {
      this.reference = reference;
  }

  public List<String> getThemes() {
      return themes;
  }

  public void setThemes(List<String> themes) {
      this.themes = themes;
  }

}
