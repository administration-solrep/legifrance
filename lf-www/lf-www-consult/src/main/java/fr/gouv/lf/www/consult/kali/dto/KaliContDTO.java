package fr.gouv.lf.www.consult.kali.dto;

import java.util.ArrayList;
import java.util.List;

public class KaliContDTO {
  private String id;
  private String titre;
  private String numeroTexte;
  private String num;
  private String nature;
  private List<String> categorisation = new ArrayList<>();
  private List<String> activitePro = new ArrayList<>();
  private List<KaliSectionDTO> sections = new ArrayList<>();
  private String descriptionFusionHtml;

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getTitre() {
      return titre;
  }

  public void setTitre(String titre) {
      this.titre = titre;
  }

  public String getNumeroTexte() {
      return numeroTexte;
  }

  public void setNumeroTexte(String numeroTexte) {
      this.numeroTexte = numeroTexte;
  }

  public List<String> getCategorisation() {
      return categorisation;
  }

  public List<KaliSectionDTO> getSections() {
      return sections;
  }

  public String getNum() {
      return num;
  }

  public void setNum(String num) {
      this.num = num;
  }

  public String getNature() {
      return nature;
  }

  public void setNature(String nature) {
      this.nature = nature;
  }

  public List<String> getActivitePro() {
      return activitePro;
  }

  public String getDescriptionFusionHtml() { return descriptionFusionHtml; }

  public void setDescriptionFusionHtml(String descriptionFusionHtml) { this.descriptionFusionHtml = descriptionFusionHtml; }

}
