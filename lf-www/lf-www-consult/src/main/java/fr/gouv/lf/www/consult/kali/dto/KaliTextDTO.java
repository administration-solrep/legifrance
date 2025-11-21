package fr.gouv.lf.www.consult.kali.dto;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.core.enums.ConteneurTypeTexte;
import fr.gouv.lf.www.consult.legi.dto.TextDTO;

public class KaliTextDTO extends TextDTO {

  private String idConteneur;
  private String numeroBo;
  private SignataireDTO signataires;
  private String typeTexte;
  private String nota;
  private String conditionDiffere;
  private List<String> codeNaf = new ArrayList<>();
  private List<String> motsCles = new ArrayList<>();
  private List<KaliSectionDTO> sections = new ArrayList<>();
  private List<KaliContLightDTO> conteneurs = new ArrayList<>();
  private String libelles;

  private String renvoi;
  private String visas;
  private String visasHtml;
  private String versionLabel;
  private String infosRestructurationBrancheHtml;
  private String infosComplementairesHtml;
  private String descriptionFusionHtml;

  public KaliTextDTO() {
      super();
  }

  public String getIdConteneur() {
      return idConteneur;
  }

  public void setIdConteneur(String idConteneur) {
      this.idConteneur = idConteneur;
  }

  public String getNumeroBo() {
      return numeroBo;
  }

  public void setNumeroBo(String numeroBo) {
      this.numeroBo = numeroBo;
  }

  public SignataireDTO getSignataires() {
      return signataires;
  }

  public void setSignataires(SignataireDTO signataires) {
      this.signataires = signataires;
  }

  public String getTypeTexte() {
      return typeTexte;
  }

  public void setTypeTexte(String typeTexte) {
      this.typeTexte = typeTexte;
  }

  @Override
  public String getNota() {
      return nota;
  }

  @Override
  public void setNota(String nota) {
      this.nota = nota;
  }

  public String getConditionDiffere() {
      return conditionDiffere;
  }

  public void setConditionDiffere(String conditionDiffere) {
      this.conditionDiffere = conditionDiffere;
  }

  public List<String> getCodeNaf() {
      return codeNaf;
  }

  public List<String> getMotsCles() {
      return motsCles;
  }

  public boolean isTextBase() {
      return ConteneurTypeTexte.TEXTE_BASE.toString().equals(typeTexte);
  }

  public List<KaliSectionDTO> getSections() {
      return sections;
  }

  public List<KaliContLightDTO> getConteneurs() {
      return conteneurs;
  }

  public String getLibelles() {
    return libelles;
  }

  public void setLibelles(String libelles) {
    this.libelles = libelles;
  }

  public String getRenvoi() {
    return renvoi;
  }

  public void setRenvoi(String renvoi) {
    this.renvoi = renvoi;
  }

  public String getVisas() {
    return visas;
  }

  public void setVisas(String visas) {
    this.visas = visas;
  }

  public String getVisasHtml() {
    return visasHtml;
  }

  public void setVisasHtml(String visasHtml) {
    this.visasHtml = visasHtml;
  }

  public String getVersionLabel() { return versionLabel; }

  public void setVersionLabel(String versionLabel) { this.versionLabel = versionLabel; }

  public String getInfosRestructurationBrancheHtml() { return infosRestructurationBrancheHtml; }

  public void setInfosRestructurationBrancheHtml(String infosRestructurationBrancheHtml) { this.infosRestructurationBrancheHtml = infosRestructurationBrancheHtml; }

  public String getInfosComplementairesHtml() { return infosComplementairesHtml; }

  public void setInfosComplementairesHtml(String infosComplementairesHtml) { this.infosComplementairesHtml = infosComplementairesHtml; }

  public String getDescriptionFusionHtml() { return descriptionFusionHtml; }

  public void setDescriptionFusionHtml(String descriptionFusionHtml) { this.descriptionFusionHtml = descriptionFusionHtml; }
}
